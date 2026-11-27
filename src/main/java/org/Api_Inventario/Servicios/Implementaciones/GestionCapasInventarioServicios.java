
package org.Api_Inventario.Servicios.Implementaciones;

import org.Api_Inventario.Modelos.CapaInventario;
import org.Api_Inventario.Modelos.MovimientoCapaInventario;
import org.Api_Inventario.Modelos.MovimientoInventario;
import org.Api_Inventario.Repositorios.ICapaInventarioRepositorios;
import org.Api_Inventario.Repositorios.IMovimientoCapaInventarioRepositorios;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
public class GestionCapasInventarioServicios {

    private static final int ENTRADA = 1;
    private static final int SALIDA = 2;

    private static final BigDecimal COSTO_MAXIMO =
            new BigDecimal("99999999.99");

    private final ICapaInventarioRepositorios capaRepositorio;
    private final IMovimientoCapaInventarioRepositorios
            movimientoCapaRepositorio;

    public GestionCapasInventarioServicios(
            ICapaInventarioRepositorios capaRepositorio,
            IMovimientoCapaInventarioRepositorios movimientoCapaRepositorio) {

        this.capaRepositorio = capaRepositorio;
        this.movimientoCapaRepositorio = movimientoCapaRepositorio;
    }

    /*
     * Crea una capa PEPS y registra su asociación
     * con el movimiento de entrada que genera las existencias.
     */
    @Transactional
    public CapaInventario crearCapa(
            MovimientoInventario movimiento,
            Integer cantidad,
            BigDecimal costoUnitario,
            Integer idDetalleDocumento) {

        validarMovimiento(movimiento);
        validarCantidadPositiva(cantidad);

        if (!Objects.equals(movimiento.getIdTipoMovimiento(), ENTRADA)) {
            throw new IllegalArgumentException(
                    "Solo se pueden crear capas mediante movimientos de entrada."
            );
        }

        if (movimiento.getIdMovimientoOriginalRevertido() != null) {
            throw new IllegalArgumentException(
                    "Una reversión no puede generar una nueva capa de entrada."
            );
        }

        BigDecimal costo = validarCosto(costoUnitario);

        if (!Objects.equals(movimiento.getCantidad(), cantidad)) {
            throw new IllegalArgumentException(
                    "La cantidad de la capa no coincide con "
                            + "la cantidad del movimiento."
            );
        }

        if (validarCosto(movimiento.getCostoUnitario())
                .compareTo(costo) != 0) {
            throw new IllegalArgumentException(
                    "El costo de la capa no coincide con "
                            + "el costo del movimiento."
            );
        }

        if (!Objects.equals(
                movimiento.getIdDetalleDocumento(),
                idDetalleDocumento
        )) {
            throw new IllegalArgumentException(
                    "El detalle documental de la capa no coincide "
                            + "con el movimiento."
            );
        }

        CapaInventario capa = new CapaInventario();
        capa.setIdInventario(movimiento.getIdInventario());
        capa.setCantidadInicial(cantidad);
        capa.setCantidadRestante(cantidad);
        capa.setCostoUnitario(costo);
        capa.setIdDetalleDocumento(idDetalleDocumento);

        CapaInventario capaGuardada = capaRepositorio.save(capa);

        guardarAsociacion(
                movimiento,
                capaGuardada,
                cantidad,
                costo
        );

        return capaGuardada;
    }

    /*
     * Consume las capas disponibles siguiendo FIFO.
     */
    @Transactional
    public ResultadoConsumo consumirCapas(
            Integer idInventario,
            Integer cantidad) {

        if (idInventario == null || idInventario <= 0) {
            throw new IllegalArgumentException(
                    "El inventario indicado no es válido."
            );
        }

        validarCantidadPositiva(cantidad);

        List<CapaInventario> capas =
                capaRepositorio.buscarCapasDisponiblesConBloqueo(
                        idInventario
                );

        int disponible = 0;

        try {
            for (CapaInventario capa : capas) {
                validarCapa(capa, idInventario);

                disponible = Math.addExact(
                        disponible,
                        capa.getCantidadRestante()
                );
            }
        } catch (ArithmeticException ex) {
            throw new IllegalArgumentException(
                    "La cantidad disponible supera el límite permitido."
            );
        }

        if (disponible < cantidad) {
            throw new IllegalArgumentException(
                    "No existen suficientes unidades disponibles en las "
                            + "capas PEPS para realizar el movimiento."
            );
        }

        int pendiente = cantidad;
        BigDecimal costoTotal = BigDecimal.ZERO;

        List<AsignacionCapa> asignaciones = new ArrayList<>();

        for (CapaInventario capa : capas) {

            if (pendiente == 0) {
                break;
            }

            int consumido = Math.min(
                    pendiente,
                    capa.getCantidadRestante()
            );

            capa.setCantidadRestante(
                    capa.getCantidadRestante() - consumido
            );

            costoTotal = costoTotal.add(
                    capa.getCostoUnitario().multiply(
                            BigDecimal.valueOf(consumido)
                    )
            );

            asignaciones.add(
                    new AsignacionCapa(
                            capa.getIdCapaInventario(),
                            consumido,
                            capa.getCostoUnitario()
                    )
            );

            pendiente -= consumido;
        }

        if (pendiente != 0) {
            throw new IllegalStateException(
                    "No fue posible completar el consumo PEPS."
            );
        }

        capaRepositorio.saveAll(capas);

        BigDecimal costoPromedio = costoTotal.divide(
                BigDecimal.valueOf(cantidad),
                2,
                RoundingMode.HALF_UP
        );

        return new ResultadoConsumo(
                cantidad,
                costoTotal,
                costoPromedio,
                List.copyOf(asignaciones)
        );
    }

    /*
     * Registra las asociaciones de las capas consumidas.
     */
    @Transactional
    public void registrarConsumo(
            MovimientoInventario movimiento,
            ResultadoConsumo resultado) {

        validarMovimiento(movimiento);

        if (!Objects.equals(movimiento.getIdTipoMovimiento(), SALIDA)) {
            throw new IllegalArgumentException(
                    "Solo se pueden registrar consumos PEPS "
                            + "en movimientos de salida."
            );
        }

        if (resultado == null
                || resultado.asignaciones() == null
                || resultado.asignaciones().isEmpty()) {
            throw new IllegalArgumentException(
                    "El resultado del consumo es obligatorio."
            );
        }

        if (resultado.cantidad() == null
                || resultado.cantidad() <= 0
                || resultado.costoTotal() == null
                || resultado.costoTotal().signum() < 0
                || resultado.costoPromedio() == null) {
            throw new IllegalArgumentException(
                    "El resultado del consumo contiene datos inválidos."
            );
        }

        validarCosto(resultado.costoPromedio());

        if (!Objects.equals(
                resultado.cantidad(),
                movimiento.getCantidad()
        )) {
            throw new IllegalArgumentException(
                    "La cantidad consumida no coincide con el movimiento."
            );
        }

        List<MovimientoCapaInventario> asociacionesExistentes =
                movimientoCapaRepositorio.findByIdMovimientoInventario(
                        movimiento.getIdMovimientoInventario()
                );

        if (asociacionesExistentes != null
                && !asociacionesExistentes.isEmpty()) {
            throw new IllegalArgumentException(
                    "El movimiento ya tiene asociaciones de capas."
            );
        }

        int cantidadTotal = 0;
        BigDecimal costoTotal = BigDecimal.ZERO;

        Set<Integer> capasRegistradas = new HashSet<>();

        List<MovimientoCapaInventario> asociaciones =
                new ArrayList<>();

        for (AsignacionCapa asignacion : resultado.asignaciones()) {

            if (asignacion == null
                    || asignacion.idCapaInventario() == null
                    || asignacion.idCapaInventario() <= 0) {
                throw new IllegalArgumentException(
                        "Existe una asignación de capa inválida."
                );
            }

            validarCantidadPositiva(asignacion.cantidad());

            BigDecimal costo = validarCosto(
                    asignacion.costoUnitario()
            );

            if (!capasRegistradas.add(
                    asignacion.idCapaInventario())) {
                throw new IllegalArgumentException(
                        "Una capa está repetida en las asignaciones."
                );
            }

            CapaInventario capa = capaRepositorio
                    .buscarPorIdConBloqueo(
                            asignacion.idCapaInventario()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "No se encontró una capa asignada."
                            )
                    );

            validarCapa(capa, movimiento.getIdInventario());

            if (asignacion.cantidad() > capa.getCantidadInicial()) {
                throw new IllegalArgumentException(
                        "La cantidad asignada supera la cantidad inicial "
                                + "de la capa."
                );
            }

            if (costo.compareTo(capa.getCostoUnitario()) != 0) {
                throw new IllegalArgumentException(
                        "El costo de la asignación no coincide "
                                + "con el costo de la capa."
                );
            }

            try {
                cantidadTotal = Math.addExact(
                        cantidadTotal,
                        asignacion.cantidad()
                );
            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException(
                        "La cantidad total asignada supera "
                                + "el límite permitido."
                );
            }

            costoTotal = costoTotal.add(
                    costo.multiply(
                            BigDecimal.valueOf(asignacion.cantidad())
                    )
            );

            asociaciones.add(
                    crearAsociacion(
                            movimiento,
                            capa,
                            asignacion.cantidad(),
                            costo
                    )
            );
        }

        if (cantidadTotal != resultado.cantidad()) {
            throw new IllegalArgumentException(
                    "Las cantidades asignadas no coinciden con el consumo."
            );
        }

        if (costoTotal.compareTo(resultado.costoTotal()) != 0) {
            throw new IllegalArgumentException(
                    "El costo de las asignaciones no coincide con "
                            + "el costo total del consumo."
            );
        }

        BigDecimal promedioCalculado = costoTotal.divide(
                BigDecimal.valueOf(cantidadTotal),
                2,
                RoundingMode.HALF_UP
        );

        if (promedioCalculado.compareTo(
                validarCosto(resultado.costoPromedio())) != 0) {
            throw new IllegalArgumentException(
                    "El costo promedio no coincide con "
                            + "las asignaciones PEPS."
            );
        }

        if (validarCosto(movimiento.getCostoUnitario())
                .compareTo(promedioCalculado) != 0) {
            throw new IllegalArgumentException(
                    "El costo del movimiento no coincide "
                            + "con el costo promedio PEPS."
            );
        }

        movimientoCapaRepositorio.saveAll(asociaciones);
    }

    /*
     * Repone las cantidades en las capas originales
     * al anular una salida.
     */
    @Transactional
    public void reponerCapas(
            MovimientoInventario movimientoOriginal,
            MovimientoInventario movimientoInverso) {

        validarMovimientosRelacionados(
                movimientoOriginal,
                movimientoInverso
        );

        if (!Objects.equals(
                movimientoOriginal.getIdTipoMovimiento(),
                SALIDA
        )) {
            throw new IllegalArgumentException(
                    "La reposición PEPS requiere un movimiento "
                            + "original de salida."
            );
        }

        List<MovimientoCapaInventario> asociaciones =
                obtenerAsociacionesOriginales(movimientoOriginal);

        validarMovimientoSinAsociaciones(movimientoInverso);

        int cantidadTotal = 0;
        BigDecimal costoTotal = BigDecimal.ZERO;

        Set<Integer> capasRegistradas = new HashSet<>();

        List<CapaInventario> capasActualizadas =
                new ArrayList<>();

        List<MovimientoCapaInventario> asociacionesInversas =
                new ArrayList<>();

        for (MovimientoCapaInventario asociacion : asociaciones) {

            validarAsociacion(asociacion);

            if (!Objects.equals(
                    asociacion.getIdMovimientoInventario(),
                    movimientoOriginal.getIdMovimientoInventario()
            )) {
                throw new IllegalArgumentException(
                        "Una asociación no pertenece al movimiento original."
                );
            }

            if (!capasRegistradas.add(
                    asociacion.getIdCapaInventario())) {
                throw new IllegalArgumentException(
                        "El movimiento original contiene capas duplicadas."
                );
            }

            CapaInventario capa = capaRepositorio
                    .buscarPorIdConBloqueo(
                            asociacion.getIdCapaInventario()
                    )
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "No se encontró una capa asociada "
                                            + "al movimiento."
                            )
                    );

            validarCapa(capa, movimientoOriginal.getIdInventario());

            BigDecimal costoAsociacion = validarCosto(
                    asociacion.getCostoUnitario()
            );

            if (costoAsociacion.compareTo(
                    capa.getCostoUnitario()) != 0) {
                throw new IllegalArgumentException(
                        "El costo de la asociación no coincide "
                                + "con el costo de la capa."
                );
            }

            int nuevaCantidad;

            try {
                nuevaCantidad = Math.addExact(
                        capa.getCantidadRestante(),
                        asociacion.getCantidad()
                );

                cantidadTotal = Math.addExact(
                        cantidadTotal,
                        asociacion.getCantidad()
                );

            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException(
                        "La cantidad de reposición supera "
                                + "el límite permitido."
                );
            }

            if (nuevaCantidad > capa.getCantidadInicial()) {
                throw new IllegalArgumentException(
                        "La reposición supera la cantidad inicial "
                                + "de la capa de inventario."
                );
            }

            costoTotal = costoTotal.add(
                    costoAsociacion.multiply(
                            BigDecimal.valueOf(asociacion.getCantidad())
                    )
            );

            capa.setCantidadRestante(nuevaCantidad);
            capasActualizadas.add(capa);

            asociacionesInversas.add(
                    crearAsociacion(
                            movimientoInverso,
                            capa,
                            asociacion.getCantidad(),
                            costoAsociacion
                    )
            );
        }

        validarCantidadesReversion(
                cantidadTotal,
                movimientoOriginal,
                movimientoInverso
        );

        validarCostoPromedioReversion(
                costoTotal,
                cantidadTotal,
                movimientoOriginal,
                movimientoInverso
        );

        capaRepositorio.saveAll(capasActualizadas);
        movimientoCapaRepositorio.saveAll(asociacionesInversas);
    }

    /*
     * Retira la capa creada por una entrada original
     * al anular una compra.
     */
    @Transactional
    public void retirarCapaEntrada(
            MovimientoInventario movimientoOriginal,
            MovimientoInventario movimientoInverso) {

        validarMovimientosRelacionados(
                movimientoOriginal,
                movimientoInverso
        );

        if (!Objects.equals(
                movimientoOriginal.getIdTipoMovimiento(),
                ENTRADA
        )) {
            throw new IllegalArgumentException(
                    "El retiro de capa requiere un movimiento "
                            + "original de entrada."
            );
        }

        List<MovimientoCapaInventario> asociaciones =
                obtenerAsociacionesOriginales(movimientoOriginal);

        if (asociaciones.size() != 1) {
            throw new IllegalArgumentException(
                    "No se pudo identificar de forma única la capa "
                            + "creada por la entrada original."
            );
        }

        validarMovimientoSinAsociaciones(movimientoInverso);

        MovimientoCapaInventario asociacion =
                asociaciones.get(0);

        validarAsociacion(asociacion);

        if (!Objects.equals(
                asociacion.getIdMovimientoInventario(),
                movimientoOriginal.getIdMovimientoInventario()
        )) {
            throw new IllegalArgumentException(
                    "La asociación no pertenece al movimiento original."
            );
        }

        CapaInventario capa = capaRepositorio
                .buscarPorIdConBloqueo(
                        asociacion.getIdCapaInventario()
                )
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No se encontró la capa creada "
                                        + "por la entrada original."
                        )
                );

        validarCapa(capa, movimientoOriginal.getIdInventario());

        if (!Objects.equals(
                capa.getCantidadRestante(),
                capa.getCantidadInicial()
        )) {
            throw new IllegalArgumentException(
                    "No se puede anular la compra porque parte de las "
                            + "existencias de esa compra ya fueron consumidas."
            );
        }

        if (!Objects.equals(
                asociacion.getCantidad(),
                capa.getCantidadInicial())
                || !Objects.equals(
                asociacion.getCantidad(),
                movimientoOriginal.getCantidad())) {
            throw new IllegalArgumentException(
                    "La cantidad de la asociación no coincide "
                            + "con la entrada original."
            );
        }

        BigDecimal costo = validarCosto(
                asociacion.getCostoUnitario()
        );

        if (costo.compareTo(capa.getCostoUnitario()) != 0
                || costo.compareTo(
                validarCosto(movimientoOriginal.getCostoUnitario())) != 0) {
            throw new IllegalArgumentException(
                    "El costo de la asociación no coincide "
                            + "con el costo original."
            );
        }

        capa.setCantidadRestante(0);
        capaRepositorio.save(capa);

        MovimientoCapaInventario asociacionInversa =
                crearAsociacion(
                        movimientoInverso,
                        capa,
                        asociacion.getCantidad(),
                        costo
                );

        movimientoCapaRepositorio.save(asociacionInversa);
    }

    private List<MovimientoCapaInventario>
    obtenerAsociacionesOriginales(
            MovimientoInventario movimiento) {

        List<MovimientoCapaInventario> asociaciones =
                movimientoCapaRepositorio.findByIdMovimientoInventario(
                        movimiento.getIdMovimientoInventario()
                );

        if (asociaciones == null || asociaciones.isEmpty()) {
            throw new IllegalArgumentException(
                    "No existen asociaciones de capas para "
                            + "el movimiento original."
            );
        }

        return asociaciones;
    }

    /*
     * Verifica que el movimiento inverso corresponda
     * realmente al original y que los datos coincidan.
     */
    private void validarMovimientosRelacionados(
            MovimientoInventario original,
            MovimientoInventario inverso) {

        validarMovimiento(original);
        validarMovimiento(inverso);

        if (Objects.equals(
                original.getIdMovimientoInventario(),
                inverso.getIdMovimientoInventario()
        )) {
            throw new IllegalArgumentException(
                    "El movimiento original y el inverso deben ser distintos."
            );
        }

        if (original.getIdMovimientoOriginalRevertido() != null) {
            throw new IllegalArgumentException(
                    "El movimiento indicado como original ya es una reversión."
            );
        }

        if (!Objects.equals(
                original.getIdInventario(),
                inverso.getIdInventario()
        )) {
            throw new IllegalArgumentException(
                    "Los movimientos deben pertenecer al mismo inventario."
            );
        }

        if (!Objects.equals(
                inverso.getIdMovimientoOriginalRevertido(),
                original.getIdMovimientoInventario()
        )) {
            throw new IllegalArgumentException(
                    "El movimiento inverso no referencia "
                            + "al movimiento original."
            );
        }

        if (!Objects.equals(
                original.getIdDetalleDocumento(),
                inverso.getIdDetalleDocumento()
        )) {
            throw new IllegalArgumentException(
                    "Los movimientos no pertenecen al mismo detalle documental."
            );
        }

        Integer tipoOriginal = original.getIdTipoMovimiento();
        Integer tipoInverso = inverso.getIdTipoMovimiento();

        if (Objects.equals(tipoOriginal, ENTRADA)) {

            if (!Objects.equals(tipoInverso, SALIDA)) {
                throw new IllegalArgumentException(
                        "Una entrada debe revertirse mediante una salida."
                );
            }

        } else if (Objects.equals(tipoOriginal, SALIDA)) {

            if (!Objects.equals(tipoInverso, ENTRADA)) {
                throw new IllegalArgumentException(
                        "Una salida debe revertirse mediante una entrada."
                );
            }

        } else {
            throw new IllegalArgumentException(
                    "El movimiento original no es una entrada ni una salida."
            );
        }

        if (!Objects.equals(
                original.getCantidad(),
                inverso.getCantidad()
        )) {
            throw new IllegalArgumentException(
                    "La cantidad del movimiento inverso no coincide "
                            + "con la cantidad original."
            );
        }

        if (validarCosto(original.getCostoUnitario())
                .compareTo(validarCosto(inverso.getCostoUnitario())) != 0) {
            throw new IllegalArgumentException(
                    "El costo del movimiento inverso no coincide "
                            + "con el costo original."
            );
        }
    }

    private void validarCantidadesReversion(
            Integer cantidadTotal,
            MovimientoInventario original,
            MovimientoInventario inverso) {

        if (!Objects.equals(
                cantidadTotal,
                original.getCantidad()
        )) {
            throw new IllegalArgumentException(
                    "Las cantidades asociadas no coinciden "
                            + "con el movimiento original."
            );
        }

        if (!Objects.equals(
                cantidadTotal,
                inverso.getCantidad()
        )) {
            throw new IllegalArgumentException(
                    "La cantidad del movimiento inverso no coincide "
                            + "con la reposición."
            );
        }
    }

    /*
     * Comprueba que el costo ponderado de las capas
     * coincida con el costo registrado en ambos movimientos.
     */
    private void validarCostoPromedioReversion(
            BigDecimal costoTotal,
            Integer cantidadTotal,
            MovimientoInventario original,
            MovimientoInventario inverso) {

        BigDecimal costoPromedio = costoTotal.divide(
                BigDecimal.valueOf(cantidadTotal),
                2,
                RoundingMode.HALF_UP
        );

        if (costoPromedio.compareTo(
                validarCosto(original.getCostoUnitario())) != 0) {
            throw new IllegalArgumentException(
                    "El costo de las capas no coincide con "
                            + "el costo promedio del movimiento original."
            );
        }

        if (costoPromedio.compareTo(
                validarCosto(inverso.getCostoUnitario())) != 0) {
            throw new IllegalArgumentException(
                    "El costo de las capas no coincide con "
                            + "el costo del movimiento inverso."
            );
        }
    }

    private void validarMovimientoSinAsociaciones(
            MovimientoInventario movimiento) {

        List<MovimientoCapaInventario> asociaciones =
                movimientoCapaRepositorio.findByIdMovimientoInventario(
                        movimiento.getIdMovimientoInventario()
                );

        if (asociaciones != null && !asociaciones.isEmpty()) {
            throw new IllegalArgumentException(
                    "El movimiento inverso ya tiene asociaciones de capas."
            );
        }
    }

    private void validarAsociacion(
            MovimientoCapaInventario asociacion) {

        if (asociacion == null
                || asociacion.getIdMovimientoInventario() == null
                || asociacion.getIdCapaInventario() == null
                || asociacion.getIdMovimientoInventario() <= 0
                || asociacion.getIdCapaInventario() <= 0) {
            throw new IllegalArgumentException(
                    "La asociación de capas contiene identificadores inválidos."
            );
        }

        validarCantidadPositiva(asociacion.getCantidad());
        validarCosto(asociacion.getCostoUnitario());
    }

    private void validarCapa(
            CapaInventario capa,
            Integer idInventarioEsperado) {

        if (capa == null
                || capa.getIdCapaInventario() == null
                || capa.getIdCapaInventario() <= 0
                || capa.getIdInventario() == null
                || !capa.getIdInventario().equals(idInventarioEsperado)
                || capa.getCantidadInicial() == null
                || capa.getCantidadRestante() == null) {
            throw new IllegalArgumentException(
                    "La capa de inventario contiene datos inválidos."
            );
        }

        if (capa.getCantidadInicial() <= 0
                || capa.getCantidadRestante() < 0
                || capa.getCantidadRestante()
                > capa.getCantidadInicial()) {
            throw new IllegalArgumentException(
                    "Las cantidades de la capa de inventario son inconsistentes."
            );
        }

        validarCosto(capa.getCostoUnitario());
    }

    private MovimientoCapaInventario crearAsociacion(
            MovimientoInventario movimiento,
            CapaInventario capa,
            Integer cantidad,
            BigDecimal costo) {

        MovimientoCapaInventario asociacion =
                new MovimientoCapaInventario();

        asociacion.setIdMovimientoInventario(
                movimiento.getIdMovimientoInventario()
        );

        asociacion.setIdCapaInventario(
                capa.getIdCapaInventario()
        );

        asociacion.setCantidad(cantidad);
        asociacion.setCostoUnitario(costo);

        return asociacion;
    }

    private void guardarAsociacion(
            MovimientoInventario movimiento,
            CapaInventario capa,
            Integer cantidad,
            BigDecimal costo) {

        if (movimientoCapaRepositorio
                .existsByIdMovimientoInventarioAndIdCapaInventario(
                        movimiento.getIdMovimientoInventario(),
                        capa.getIdCapaInventario()
                )) {
            throw new IllegalArgumentException(
                    "La asociación entre el movimiento y la capa ya existe."
            );
        }

        movimientoCapaRepositorio.save(
                crearAsociacion(movimiento, capa, cantidad, costo)
        );
    }

    private void validarMovimiento(MovimientoInventario movimiento) {

        if (movimiento == null
                || movimiento.getIdMovimientoInventario() == null
                || movimiento.getIdMovimientoInventario() <= 0
                || movimiento.getIdInventario() == null
                || movimiento.getIdInventario() <= 0
                || movimiento.getIdTipoMovimiento() == null
                || movimiento.getIdTipoMovimiento() <= 0) {
            throw new IllegalArgumentException(
                    "El movimiento debe estar guardado y tener "
                            + "un inventario y tipo válidos."
            );
        }

        validarCantidadPositiva(movimiento.getCantidad());
        validarCosto(movimiento.getCostoUnitario());
    }

    private void validarCantidadPositiva(Integer cantidad) {

        if (cantidad == null || cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero."
            );
        }
    }

    private BigDecimal validarCosto(BigDecimal costoUnitario) {

        if (costoUnitario == null || costoUnitario.signum() < 0) {
            throw new IllegalArgumentException(
                    "El costo unitario no puede ser negativo."
            );
        }

        BigDecimal costo = costoUnitario.setScale(
                2,
                RoundingMode.HALF_UP
        );

        if (costo.compareTo(COSTO_MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "El costo unitario supera el máximo permitido."
            );
        }

        return costo;
    }

    public record AsignacionCapa(
            Integer idCapaInventario,
            Integer cantidad,
            BigDecimal costoUnitario
    ) {}

    public record ResultadoConsumo(
            Integer cantidad,
            BigDecimal costoTotal,
            BigDecimal costoPromedio,
            List<AsignacionCapa> asignaciones
    ) {}
}
