
package org.Api_Inventario.Servicios.Implementaciones;

import org.Api_Inventario.Modelos.Inventario;
import org.Api_Inventario.Modelos.MovimientoInventario;
import org.Api_Inventario.Repositorios.IInventarioRepositorios;
import org.Api_Inventario.Repositorios.IMovimientoInventarioRepositorios;
import org.Api_Inventario.Servicios.Interfaces.IMovimientoInventarioServicios;
import org.Api_Inventario.dtos.MovimientoInventario.MovimientoInventarioGuardar;
import org.Api_Inventario.dtos.MovimientoInventario.MovimientoInventarioSalida;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Service
public class MovimientoInventarioServicios
        implements IMovimientoInventarioServicios {

    private static final int ENTRADA = 1;
    private static final int SALIDA = 2;
    private static final int AJUSTE = 3;
    private static final int DEVOLUCION = 4;
    private static final int TRANSFERENCIA = 5;

    private static final int ACTIVO_INVENTARIO = 7;

    private static final BigDecimal CERO =
            new BigDecimal("0.00");

    private static final BigDecimal COSTO_MAXIMO =
            new BigDecimal("99999999.99");

    private final IMovimientoInventarioRepositorios movimientoRepositorio;
    private final IInventarioRepositorios inventarioRepositorio;
    private final GestionCapasInventarioServicios gestionCapasServicios;

    public MovimientoInventarioServicios(
            IMovimientoInventarioRepositorios movimientoRepositorio,
            IInventarioRepositorios inventarioRepositorio,
            GestionCapasInventarioServicios gestionCapasServicios) {

        this.movimientoRepositorio = movimientoRepositorio;
        this.inventarioRepositorio = inventarioRepositorio;
        this.gestionCapasServicios = gestionCapasServicios;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovimientoInventarioSalida> obtenerTodos(int page, int size) {

        return movimientoRepositorio.findAll(PaginacionUtil.crear(
                page, size, Sort.by(Sort.Direction.DESC, "fechaCreacion")
                        .and(Sort.by(Sort.Direction.DESC, "idMovimientoInventario"))
        )).map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<MovimientoInventarioSalida> obtenerPorId(Integer id) {

        return movimientoRepositorio.findById(id)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MovimientoInventarioSalida> obtenerPorInventario(
            Integer idInventario, int page, int size) {

        return movimientoRepositorio
                .findByIdInventario(idInventario, PaginacionUtil.crear(
                        page, size, Sort.by(Sort.Direction.DESC, "fechaCreacion")
                                .and(Sort.by(Sort.Direction.DESC, "idMovimientoInventario"))
                ))
                .map(this::convertirADto);
    }

    @Override
    @Transactional
    public MovimientoInventarioSalida guardar(
            MovimientoInventarioGuardar dto,
            Integer idUsuario) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Los datos del movimiento son obligatorios."
            );
        }

        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El usuario que registra el movimiento no es válido."
            );
        }

        if (dto.idTipoMovimiento() == null) {
            throw new IllegalArgumentException(
                    "El tipo de movimiento es obligatorio."
            );
        }

        if (dto.cantidad() == null || dto.cantidad() < 0) {
            throw new IllegalArgumentException(
                    "La cantidad no puede ser negativa."
            );
        }

        if (dto.costoUnitario() == null
                || dto.costoUnitario().signum() < 0) {

            throw new IllegalArgumentException(
                    "El costo unitario no puede ser negativo."
            );
        }

        BigDecimal costoUnitario = dto.costoUnitario()
                .setScale(2, RoundingMode.HALF_UP);

        if (costoUnitario.compareTo(COSTO_MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "El costo unitario supera el máximo permitido (99999999.99)."
            );
        }

        if (dto.idInventario() == null || dto.idInventario() <= 0) {
            throw new IllegalArgumentException(
                    "El inventario indicado no es válido."
            );
        }

        if (dto.idTipoMovimiento() == TRANSFERENCIA) {
            throw new IllegalArgumentException(
                    "Las transferencias todavía no están disponibles. "
                            + "Es necesario implementar el inventario de destino."
            );
        }

        if (dto.idTipoMovimiento() < ENTRADA
                || dto.idTipoMovimiento() > DEVOLUCION) {

            throw new IllegalArgumentException(
                    "El tipo de movimiento indicado no es válido."
            );
        }

        if (dto.idTipoMovimiento() != AJUSTE
                && dto.cantidad() <= 0) {

            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor que cero para este tipo de movimiento."
            );
        }

        // Bloquea el inventario durante toda la operación.
        Inventario inventario = inventarioRepositorio
                .buscarPorIdConBloqueo(dto.idInventario())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El inventario indicado no existe."
                        )
                );

        if (!Integer.valueOf(ACTIVO_INVENTARIO)
                .equals(inventario.getIdEstado())) {

            throw new IllegalArgumentException(
                    "No se pueden registrar movimientos en un inventario inactivo."
            );
        }

        Integer stockActual = inventario.getStockActual();

        if (stockActual == null || stockActual < 0) {
            throw new IllegalArgumentException(
                    "El inventario tiene una cantidad de existencias inválida."
            );
        }

        int nuevoStock = stockActual;
        int cantidadNuevaCapa = 0;
        int cantidadMovimiento = dto.cantidad();

        BigDecimal costoRegistro = costoUnitario;

        GestionCapasInventarioServicios.ResultadoConsumo resultadoConsumo =
                null;

        try {

            switch (dto.idTipoMovimiento()) {

                // Entrada: aumenta el stock y crea una capa.
                case ENTRADA -> {

                    nuevoStock = Math.addExact(
                            stockActual,
                            dto.cantidad()
                    );

                    cantidadNuevaCapa = dto.cantidad();

                }

                // Salida: consume las capas más antiguas.
                case SALIDA -> {

                    if (stockActual < dto.cantidad()) {
                        throw new IllegalArgumentException(
                                "No existe stock suficiente para realizar el movimiento."
                        );
                    }

                    resultadoConsumo =
                            gestionCapasServicios.consumirCapas(
                                    inventario.getIdInventario(),
                                    dto.cantidad()
                            );

                    nuevoStock = Math.subtractExact(
                            stockActual,
                            dto.cantidad()
                    );

                    // Registra el costo promedio real de las capas consumidas.
                    costoRegistro = resultadoConsumo.costoPromedio();
                }

                // Ajuste: la cantidad recibida representa el stock final.
                case AJUSTE -> {

                    if (dto.cantidad() < stockActual) {

                        int cantidadConsumida = Math.subtractExact(
                                stockActual,
                                dto.cantidad()
                        );
                        cantidadMovimiento = cantidadConsumida;

                        resultadoConsumo =
                                gestionCapasServicios.consumirCapas(
                                        inventario.getIdInventario(),
                                        cantidadConsumida
                                );

                        costoRegistro = resultadoConsumo.costoPromedio();

                    } else if (dto.cantidad() > stockActual) {

                        cantidadNuevaCapa = Math.subtractExact(
                                dto.cantidad(),
                                stockActual
                        );
                        cantidadMovimiento = cantidadNuevaCapa;

                        costoRegistro = costoUnitario;

                    } else {

                        // No existe diferencia de existencias.
                        costoRegistro = CERO;
                        cantidadMovimiento = 0;
                    }


                    nuevoStock = dto.cantidad();
                }

                // Devolución manual: crea una nueva capa.
                case DEVOLUCION -> {

                    nuevoStock = Math.addExact(
                            stockActual,
                            dto.cantidad()
                    );

                    cantidadNuevaCapa = dto.cantidad();
                }

                default -> throw new IllegalArgumentException(
                        "El tipo de movimiento indicado no es válido."
                );
            }

        } catch (ArithmeticException ex) {

            throw new IllegalArgumentException(
                    "La cantidad del movimiento supera el límite permitido."
            );
        }

        // Actualiza las existencias generales.
        inventario.setStockActual(nuevoStock);

        inventarioRepositorio.save(inventario);

        // Construye el movimiento general.
        MovimientoInventario movimiento =
                new MovimientoInventario();

        movimiento.setIdTipoMovimiento(dto.idTipoMovimiento());
        movimiento.setCantidad(cantidadMovimiento);
        movimiento.setCostoUnitario(costoRegistro);
        movimiento.setNotas(dto.notas());
        movimiento.setCreadoPorUsuario(idUsuario);
        movimiento.setIdInventario(inventario.getIdInventario());

        // Los movimientos manuales no pertenecen a detalles documentales.
        movimiento.setIdDetalleDocumento(null);

        // Primero se guarda el movimiento para obtener su identificador.
        MovimientoInventario guardado =
                movimientoRepositorio.save(movimiento);

        // Registra una nueva capa cuando aumenta el inventario.
        if (cantidadNuevaCapa > 0) {

            gestionCapasServicios.crearCapa(
                    guardado,
                    cantidadNuevaCapa,
                    costoUnitario,
                    null
            );
        }

        // Registra las capas consumidas cuando disminuye el inventario.
        if (resultadoConsumo != null) {

            gestionCapasServicios.registrarConsumo(
                    guardado,
                    resultadoConsumo
            );
        }

        return convertirADto(guardado);
    }

    private MovimientoInventarioSalida convertirADto(
            MovimientoInventario entidad) {

        return new MovimientoInventarioSalida(
                entidad.getIdMovimientoInventario(),
                entidad.getIdTipoMovimiento(),
                entidad.getCantidad(),
                entidad.getCostoUnitario(),
                entidad.getNotas(),
                entidad.getFechaCreacion(),
                entidad.getCreadoPorUsuario(),
                entidad.getIdInventario(),
                entidad.getIdDetalleDocumento()
        );
    }
}
