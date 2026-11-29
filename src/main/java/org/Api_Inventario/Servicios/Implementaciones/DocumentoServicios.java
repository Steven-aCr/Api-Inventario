
package org.Api_Inventario.Servicios.Implementaciones;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Modelos.*;
import org.Api_Inventario.Repositorios.*;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Repositorio.PersonaRepositorio;
import org.Api_Inventario.Servicios.Interfaces.IDocumentoServicios;
import org.Api_Inventario.dtos.Documento.*;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocumentoServicios implements IDocumentoServicios {

    private static final int ACTIVO_GENERAL = 1;
    private static final int INACTIVO_GENERAL = 2;

    private static final int ACTIVO_PERSONA = 1;
    private static final int ACTIVO_PRODUCTO = 5;
    private static final int ACTIVO_INVENTARIO = 7;

    private static final int ENTRADA = 1;
    private static final int SALIDA = 2;

    private static final BigDecimal CERO = new BigDecimal("0.00");
    private static final BigDecimal CIEN = new BigDecimal("100");

    private static final BigDecimal MAXIMO_IMPORTE =
            new BigDecimal("99999999.99");

    private final IDocumentoRepositorio documentoRepositorio;
    private final IDetalleDocumentoRepositorio detalleRepositorio;
    private final ITipoDocumentoRepositorio tipoDocumentoRepositorio;
    private final IInventarioRepositorios inventarioRepositorio;
    private final IMovimientoInventarioRepositorios movimientoRepositorio;
    private final IProductoRepositorios productoRepositorio;
    private final IClienteRepositorio clienteRepositorio;
    private final IProveedorRepositorio proveedorRepositorio;
    private final PersonaRepositorio personaRepositorio;
    private final GestionCapasInventarioServicios gestionCapasInventarioServicios;

    private final IDescuentoRepositorio descuentoRepositorio;
    private final IProductoDescuentoRepositorio productoDescuentoRepositorio;

    public DocumentoServicios(
            IDocumentoRepositorio documentoRepositorio,
            IDetalleDocumentoRepositorio detalleRepositorio,
            ITipoDocumentoRepositorio tipoDocumentoRepositorio,
            IInventarioRepositorios inventarioRepositorio,
            IMovimientoInventarioRepositorios movimientoRepositorio,
            IProductoRepositorios productoRepositorio,
            IClienteRepositorio clienteRepositorio,
            IProveedorRepositorio proveedorRepositorio,
            PersonaRepositorio personaRepositorio,
            GestionCapasInventarioServicios gestionCapasInventarioServicios,
            IDescuentoRepositorio descuentoRepositorio,
            IProductoDescuentoRepositorio productoDescuentoRepositorio) {

        this.documentoRepositorio = documentoRepositorio;
        this.detalleRepositorio = detalleRepositorio;
        this.tipoDocumentoRepositorio = tipoDocumentoRepositorio;
        this.inventarioRepositorio = inventarioRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
        this.productoRepositorio = productoRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.proveedorRepositorio = proveedorRepositorio;
        this.personaRepositorio = personaRepositorio;
        this.gestionCapasInventarioServicios =
                gestionCapasInventarioServicios;
        this.descuentoRepositorio = descuentoRepositorio;
        this.productoDescuentoRepositorio = productoDescuentoRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DocumentoSalida> obtenerTodos(
            List<Integer> idsTipoDocumento, int page, int size) {

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.DESC, "fechaEmision")
                        .and(Sort.by(Sort.Direction.DESC, "idDocumento"))
        );

        if (idsTipoDocumento == null || idsTipoDocumento.isEmpty()) {
            return Page.empty(pageable);
        }

        return documentoRepositorio
                .findByIdTipoDocumentoIn(idsTipoDocumento, pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DocumentoSalida> obtenerPorId(Integer idDocumento) {

        return documentoRepositorio.findById(idDocumento)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<TipoDocumentoSalida> obtenerTiposDocumento() {

        return tipoDocumentoRepositorio.findByIdEstado(ACTIVO_GENERAL)
                .stream()
                .map(tipo -> new TipoDocumentoSalida(
                        tipo.getIdTipoDocumento(),
                        tipo.getNombre(),
                        tipo.getDescripcion(),
                        tipo.getIdEstado(),
                        tipo.getIdTipoMovimientoPredeterminado()
                ))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public DocumentoSalida guardar(
            DocumentoGuardar dto,
            Integer idUsuario) {

        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "No se pudo identificar al usuario autenticado."
            );
        }

        String numero = dto.numeroDocumento().trim();

        if (numero.isEmpty() || numero.length() > 50) {
            throw new IllegalArgumentException(
                    "El número de documento no es válido."
            );
        }

        if (documentoRepositorio.existsByNumeroDocumento(numero)) {
            throw new IllegalArgumentException(
                    "Ya existe un documento registrado con ese número."
            );
        }

        TipoDocumento tipo = tipoDocumentoRepositorio
                .findById(dto.idTipoDocumento())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El tipo de documento no existe."
                        )
                );

        if (!Objects.equals(tipo.getIdEstado(), ACTIVO_GENERAL)) {
            throw new IllegalArgumentException(
                    "El tipo de documento está inactivo."
            );
        }

        Integer tipoMovimiento =
                tipo.getIdTipoMovimientoPredeterminado();

        if (!Objects.equals(tipoMovimiento, ENTRADA)
                && !Objects.equals(tipoMovimiento, SALIDA)) {

            throw new IllegalArgumentException(
                    "El tipo de documento debe tener configurada "
                            + "una entrada o salida de inventario."
            );
        }

        validarPersona(dto.idPersona(), tipoMovimiento);

        Set<Integer> productosOrdenados = dto.detalles()
                .stream()
                .map(DetalleDocumentoGuardar::idProducto)
                .collect(Collectors.toCollection(TreeSet::new));

        Map<Integer, Inventario> inventarios = new HashMap<>();

        for (Integer idProducto : productosOrdenados) {

            Producto producto = productoRepositorio.findById(idProducto)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "No existe el producto con ID " + idProducto
                            )
                    );

            if (!Objects.equals(producto.getIdEstado(), ACTIVO_PRODUCTO)) {
                throw new IllegalArgumentException(
                        "El producto " + producto.getNombre()
                                + " no está disponible."
                );
            }

            Inventario inventario = inventarioRepositorio
                    .buscarPorProductoConBloqueo(idProducto)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "El producto " + producto.getNombre()
                                            + " no tiene inventario registrado."
                            )
                    );

            if (!Objects.equals(
                    inventario.getIdEstado(),
                    ACTIVO_INVENTARIO)) {

                throw new IllegalArgumentException(
                        "El inventario del producto "
                                + producto.getNombre()
                                + " está inactivo."
                );
            }

            inventarios.put(idProducto, inventario);
        }

        Documento documento = new Documento();
        documento.setIdTipoDocumento(tipo.getIdTipoDocumento());
        documento.setNumeroDocumento(numero);
        documento.setFechaEmision(LocalDateTime.now());
        documento.setMontoTotal(CERO);
        documento.setIdPersona(dto.idPersona());
        documento.setCreadoPorUsuario(idUsuario);
        documento.setIdEstado(ACTIVO_GENERAL);

        Documento documentoGuardado =
                documentoRepositorio.save(documento);

        BigDecimal totalDocumento = CERO;

        for (DetalleDocumentoGuardar entrada : dto.detalles()) {

            Inventario inventario = inventarios.get(entrada.idProducto());

            BigDecimal precio = redondear(entrada.precioUnitario());

            BigDecimal impuesto = entrada.porcentajeImpuesto() == null
                    ? CERO
                    : entrada.porcentajeImpuesto()
                    .setScale(2, RoundingMode.HALF_UP);

            validarMontos(entrada, precio, impuesto);

            BigDecimal bruto = precio.multiply(
                    BigDecimal.valueOf(entrada.cantidad())
            ).setScale(2, RoundingMode.HALF_UP);

            /*
             * El descuento comercial solamente se permite
             * en documentos de salida (ventas).
             *
             * El importe nunca se recibe del frontend:
             * se calcula utilizando el descuento seleccionado.
             */
            Integer idDescuento = null;
            BigDecimal porcentajeDescuento = CERO;
            BigDecimal descuento = CERO;

            if (Objects.equals(tipoMovimiento, SALIDA)) {

                if (entrada.idDescuentoSeleccionado() != null) {

                    Descuento descuentoSeleccionado =
                            validarDescuentoProducto(
                                    entrada.idProducto(),
                                    entrada.idDescuentoSeleccionado()
                            );

                    idDescuento =
                            descuentoSeleccionado.getIdDescuento();

                    porcentajeDescuento =
                            descuentoSeleccionado.getPorcentaje()
                                    .setScale(2, RoundingMode.HALF_UP);

                    descuento = bruto
                            .multiply(porcentajeDescuento)
                            .divide(CIEN, 2, RoundingMode.HALF_UP);
                }

            } else if (entrada.idDescuentoSeleccionado() != null) {

                throw new IllegalArgumentException(
                        "Los descuentos comerciales solamente "
                                + "pueden aplicarse en ventas."
                );
            }

            if (descuento.compareTo(bruto) > 0) {
                throw new IllegalArgumentException(
                        "El descuento no puede superar el importe del producto."
                );
            }

            BigDecimal subtotal = bruto.subtract(descuento)
                    .setScale(2, RoundingMode.HALF_UP);

            validarImporteBD(subtotal, "subtotal del detalle");

            BigDecimal montoImpuesto = subtotal
                    .multiply(impuesto)
                    .divide(CIEN, 2, RoundingMode.HALF_UP);

            validarImporteBD(montoImpuesto, "impuesto del detalle");

            BigDecimal totalDetalle = subtotal
                    .add(montoImpuesto)
                    .setScale(2, RoundingMode.HALF_UP);

            validarImporteBD(totalDetalle, "total del detalle");

            DetalleDocumento detalle = new DetalleDocumento();
            detalle.setIdDocumento(documentoGuardado.getIdDocumento());
            detalle.setIdProducto(entrada.idProducto());
            detalle.setCantidad(entrada.cantidad());
            detalle.setPrecioUnitario(precio);

            detalle.setIdDescuento(idDescuento);
            detalle.setPorcentajeDescuento(porcentajeDescuento);

            detalle.setMontoDescuento(descuento);
            detalle.setSubtotal(subtotal);
            detalle.setPorcentajeImpuesto(impuesto);
            detalle.setMontoImpuesto(montoImpuesto);
            detalle.setMontoTotal(totalDetalle);
            detalle.setNotas(entrada.notas());

            DetalleDocumento detalleGuardado =
                    detalleRepositorio.save(detalle);

            aplicarMovimiento(
                    inventario,
                    tipoMovimiento,
                    entrada.cantidad()
            );

            inventarioRepositorio.save(inventario);

            MovimientoInventario movimiento =
                    new MovimientoInventario();

            movimiento.setIdTipoMovimiento(tipoMovimiento);
            movimiento.setCantidad(entrada.cantidad());
            movimiento.setCostoUnitario(precio);
            movimiento.setNotas(
                    "Documento " + numero
                            + " - " + tipo.getNombre()
            );
            movimiento.setCreadoPorUsuario(idUsuario);
            movimiento.setIdInventario(inventario.getIdInventario());
            movimiento.setIdDetalleDocumento(
                    detalleGuardado.getIdDetalleDocumento()
            );

            MovimientoInventario movimientoGuardado =
                    movimientoRepositorio.save(movimiento);

            /*
             * INTEGRACIÓN PEPS
             *
             * Compra:
             * Crea una capa con el costo de adquisición.
             *
             * Venta:
             * Consume las capas más antiguas y registra
             * el costo promedio real de las unidades consumidas.
             */
            if (Objects.equals(tipoMovimiento, ENTRADA)) {

                gestionCapasInventarioServicios.crearCapa(
                        movimientoGuardado,
                        entrada.cantidad(),
                        precio,
                        detalleGuardado.getIdDetalleDocumento()
                );

            } else {

                GestionCapasInventarioServicios.ResultadoConsumo resultado =
                        gestionCapasInventarioServicios.consumirCapas(
                                inventario.getIdInventario(),
                                entrada.cantidad()
                        );

                movimientoGuardado.setCostoUnitario(
                        resultado.costoPromedio()
                );

                movimientoGuardado =
                        movimientoRepositorio.save(movimientoGuardado);

                gestionCapasInventarioServicios.registrarConsumo(
                        movimientoGuardado,
                        resultado
                );
            }

            totalDocumento = totalDocumento.add(totalDetalle);

            validarImporteBD(totalDocumento, "total del documento");
        }

        documentoGuardado.setMontoTotal(
                totalDocumento.setScale(2, RoundingMode.HALF_UP)
        );

        Documento finalizado =
                documentoRepositorio.save(documentoGuardado);

        return convertirADto(finalizado);
    }

    /**
     * Comprueba que el descuento:
     * - Exista.
     * - Esté activo.
     * - Se encuentre dentro de su periodo de vigencia.
     * - Esté asignado al producto.
     * - Tenga activa la asignación.
     *
     * Un producto solamente puede utilizar un descuento
     * por cada detalle de documento.
     */
    private Descuento validarDescuentoProducto(
            Integer idProducto,
            Integer idDescuento) {

        Descuento descuento = descuentoRepositorio.findById(idDescuento)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El descuento seleccionado no existe."
                        )
                );

        if (!Objects.equals(descuento.getIdEstado(), ACTIVO_GENERAL)) {
            throw new IllegalArgumentException(
                    "El descuento seleccionado está inactivo."
            );
        }

        LocalDateTime ahora = LocalDateTime.now();

        if (descuento.getFechaInicio() == null
                || descuento.getFechaFin() == null
                || ahora.isBefore(descuento.getFechaInicio())
                || ahora.isAfter(descuento.getFechaFin())) {

            throw new IllegalArgumentException(
                    "El descuento seleccionado no está vigente."
            );
        }

        if (descuento.getPorcentaje() == null
                || descuento.getPorcentaje().compareTo(CERO) <= 0
                || descuento.getPorcentaje().compareTo(CIEN) > 0) {

            throw new IllegalArgumentException(
                    "El porcentaje del descuento no es válido."
            );
        }

        ProductoDescuento asignacion =
                productoDescuentoRepositorio
                        .findByIdProductoAndIdDescuento(
                                idProducto,
                                idDescuento
                        )
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "El descuento seleccionado "
                                                + "no está asignado a este producto."
                                )
                        );

        if (!Boolean.TRUE.equals(asignacion.getActivo())) {
            throw new IllegalArgumentException(
                    "La asignación del descuento a este producto está inactiva."
            );
        }

        return descuento;
    }

    @Override
    @Transactional
    public DocumentoSalida anular(
            Integer idDocumento,
            Integer idUsuario) {

        if (idDocumento == null || idDocumento <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del documento no es válido."
            );
        }

        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "No se pudo identificar al usuario autenticado."
            );
        }

        /*
         * Bloquear el documento para evitar anulaciones
         * simultáneas del mismo documento.
         */
        Documento documento = documentoRepositorio
                .buscarPorIdConBloqueo(idDocumento)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No existe el documento indicado."
                        )
                );

        if (!Objects.equals(documento.getIdEstado(), ACTIVO_GENERAL)) {
            throw new IllegalArgumentException(
                    "El documento ya está anulado o inactivo."
            );
        }

        /*
         * Recuperar el tipo documental para verificar
         * que los movimientos correspondan a su configuración.
         */
        TipoDocumento tipo = tipoDocumentoRepositorio
                .findById(documento.getIdTipoDocumento())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se encontró el tipo del documento."
                        )
                );

        Integer tipoMovimientoEsperado =
                tipo.getIdTipoMovimientoPredeterminado();

        if (!Objects.equals(tipoMovimientoEsperado, ENTRADA)
                && !Objects.equals(tipoMovimientoEsperado, SALIDA)) {

            throw new IllegalArgumentException(
                    "El tipo de documento no tiene configurada "
                            + "una entrada o salida válida."
            );
        }

        List<DetalleDocumento> detalles =
                detalleRepositorio.findByIdDocumento(idDocumento);

        if (detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "El documento no tiene detalles para revertir."
            );
        }

        List<Integer> idsDetalles = detalles.stream()
                .map(DetalleDocumento::getIdDetalleDocumento)
                .collect(Collectors.toList());

        /*
         * Recuperar todos los movimientos relacionados
         * con los detalles del documento.
         */
        List<MovimientoInventario> movimientosRegistrados =
                movimientoRepositorio
                        .findByIdDetalleDocumentoInOrderByIdMovimientoInventarioAsc(
                                idsDetalles
                        );

        Map<Integer, MovimientoInventario> movimientosOriginales =
                new HashMap<>();

        /*
         * Identificar exactamente un movimiento original por detalle.
         * No se permiten movimientos adicionales ni reversiones previas.
         */
        for (DetalleDocumento detalle : detalles) {

            Integer idDetalle = detalle.getIdDetalleDocumento();

            if (idDetalle == null || idDetalle <= 0
                    || detalle.getIdProducto() == null
                    || detalle.getIdProducto() <= 0
                    || detalle.getCantidad() == null
                    || detalle.getCantidad() <= 0) {

                throw new IllegalArgumentException(
                        "El detalle " + idDetalle
                                + " contiene datos inválidos."
                );
            }

            List<MovimientoInventario> movimientosDetalle =
                    movimientosRegistrados.stream()
                            .filter(movimiento ->
                                    Objects.equals(
                                            movimiento.getIdDetalleDocumento(),
                                            idDetalle
                                    )
                            )
                            .toList();

            List<MovimientoInventario> candidatosOriginales =
                    movimientosDetalle.stream()
                            .filter(movimiento ->
                                    movimiento.getIdMovimientoOriginalRevertido() == null
                            )
                            .filter(movimiento ->
                                    Objects.equals(
                                            movimiento.getIdTipoMovimiento(),
                                            ENTRADA
                                    )
                                            || Objects.equals(
                                            movimiento.getIdTipoMovimiento(),
                                            SALIDA
                                    )
                            )
                            .toList();

            if (candidatosOriginales.size() != 1) {
                throw new IllegalArgumentException(
                        "El detalle " + idDetalle
                                + " no tiene exactamente un movimiento original válido."
                );
            }

            MovimientoInventario original =
                    candidatosOriginales.get(0);

            if (original.getIdMovimientoInventario() == null
                    || original.getIdMovimientoInventario() <= 0) {
                throw new IllegalArgumentException(
                        "El movimiento original del detalle "
                                + idDetalle + " tiene un identificador inválido."
                );
            }

            if (!Objects.equals(
                    original.getIdTipoMovimiento(),
                    tipoMovimientoEsperado
            )) {
                throw new IllegalArgumentException(
                        "El tipo de movimiento original no corresponde "
                                + "al tipo de documento."
                );
            }

            if (!Objects.equals(
                    original.getIdDetalleDocumento(),
                    idDetalle
            )) {
                throw new IllegalArgumentException(
                        "El movimiento original no corresponde "
                                + "al detalle del documento."
                );
            }

            if (!Objects.equals(
                    original.getCantidad(),
                    detalle.getCantidad()
            )) {
                throw new IllegalArgumentException(
                        "La cantidad del movimiento original no coincide "
                                + "con el detalle del documento."
                );
            }

            if (original.getIdInventario() == null
                    || original.getIdInventario() <= 0) {
                throw new IllegalArgumentException(
                        "El movimiento original no tiene un inventario válido."
                );
            }

            if (original.getCostoUnitario() == null
                    || original.getCostoUnitario().signum() < 0) {
                throw new IllegalArgumentException(
                        "El costo del movimiento original es inválido."
                );
            }

            validarImporteBD(
                    original.getCostoUnitario(),
                    "costo del movimiento original"
            );

            if (movimientosDetalle.size() != 1) {
                throw new IllegalArgumentException(
                        "El detalle " + idDetalle
                                + " contiene movimientos adicionales o reversiones "
                                + "que requieren revisión."
                );
            }

            if (movimientoRepositorio
                    .existsByIdMovimientoOriginalRevertido(
                            original.getIdMovimientoInventario()
                    )) {
                throw new IllegalArgumentException(
                        "El movimiento original del detalle "
                                + idDetalle
                                + " ya tiene una reversión registrada."
                );
            }

            movimientosOriginales.put(idDetalle, original);
        }

        /*
         * Ordenar los productos por ID para bloquear inventarios
         * de forma consistente y reducir el riesgo de deadlocks.
         */
        Set<Integer> productosOrdenados = detalles.stream()
                .map(DetalleDocumento::getIdProducto)
                .collect(Collectors.toCollection(TreeSet::new));

        Map<Integer, Inventario> inventarios = new HashMap<>();

        for (Integer idProducto : productosOrdenados) {

            Inventario inventario = inventarioRepositorio
                    .buscarPorProductoConBloqueo(idProducto)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "No existe inventario para el producto "
                                            + idProducto
                            )
                    );

            inventarios.put(idProducto, inventario);
        }

        /*
         * Validar todos los inventarios y movimientos
         * antes de modificar las existencias.
         */
        for (DetalleDocumento detalle : detalles) {

            MovimientoInventario original =
                    movimientosOriginales.get(
                            detalle.getIdDetalleDocumento()
                    );

            Inventario inventario =
                    inventarios.get(detalle.getIdProducto());

            if (inventario == null
                    || inventario.getIdInventario() == null
                    || inventario.getStockActual() == null
                    || inventario.getStockActual() < 0) {

                throw new IllegalArgumentException(
                        "El inventario del producto "
                                + detalle.getIdProducto()
                                + " contiene datos inválidos."
                );
            }

            if (!Objects.equals(
                    original.getIdInventario(),
                    inventario.getIdInventario()
            )) {
                throw new IllegalArgumentException(
                        "El inventario del movimiento original no coincide "
                                + "con el inventario del producto "
                                + detalle.getIdProducto() + "."
                );
            }

            /*
             * Una compra se revierte retirando existencias.
             * Una venta se revierte reponiendo existencias.
             */
            if (Objects.equals(original.getIdTipoMovimiento(), ENTRADA)
                    && inventario.getStockActual() < detalle.getCantidad()) {

                throw new IllegalArgumentException(
                        "No se puede anular el documento porque el stock "
                                + "actual es insuficiente para revertir el producto "
                                + detalle.getIdProducto() + "."
                );
            }

            /*
             * Comprobar que el stock no desborde Integer
             * cuando se revierta una salida.
             */
            if (Objects.equals(original.getIdTipoMovimiento(), SALIDA)) {

                try {
                    Math.addExact(
                            inventario.getStockActual(),
                            detalle.getCantidad()
                    );
                } catch (ArithmeticException ex) {
                    throw new IllegalArgumentException(
                            "La reversión supera el stock máximo permitido "
                                    + "para el producto "
                                    + detalle.getIdProducto() + "."
                    );
                }
            }
        }

        /*
         * Aplicar las reversiones.
         * Todo se ejecuta dentro de la misma transacción.
         */
        for (DetalleDocumento detalle : detalles) {

            MovimientoInventario original =
                    movimientosOriginales.get(
                            detalle.getIdDetalleDocumento()
                    );

            Inventario inventario =
                    inventarios.get(detalle.getIdProducto());

            Integer tipoReversion =
                    Objects.equals(original.getIdTipoMovimiento(), ENTRADA)
                            ? SALIDA
                            : ENTRADA;

            aplicarMovimiento(
                    inventario,
                    tipoReversion,
                    detalle.getCantidad()
            );

            inventarioRepositorio.save(inventario);

            MovimientoInventario movimientoInverso =
                    new MovimientoInventario();

            movimientoInverso.setIdTipoMovimiento(tipoReversion);
            movimientoInverso.setCantidad(detalle.getCantidad());

            movimientoInverso.setCostoUnitario(
                    original.getCostoUnitario()
            );

            movimientoInverso.setNotas(
                    "Reversión por anulación del documento "
                            + documento.getNumeroDocumento()
            );

            movimientoInverso.setCreadoPorUsuario(idUsuario);

            movimientoInverso.setIdInventario(
                    inventario.getIdInventario()
            );

            movimientoInverso.setIdDetalleDocumento(
                    detalle.getIdDetalleDocumento()
            );

            /*
             * Referencia explícita al movimiento original.
             * ReversedMovementId apunta al InventoryMovementId original.
             */
            movimientoInverso.setIdMovimientoOriginalRevertido(
                    original.getIdMovimientoInventario()
            );

            MovimientoInventario movimientoInversoGuardado =
                    movimientoRepositorio.save(movimientoInverso);

            /*
             * Integración PEPS:
             *
             * Compra: retirar la capa creada por la entrada.
             * Venta: reponer las unidades en las capas originales.
             */
            if (Objects.equals(original.getIdTipoMovimiento(), ENTRADA)) {

                gestionCapasInventarioServicios.retirarCapaEntrada(
                        original,
                        movimientoInversoGuardado
                );

            } else {

                gestionCapasInventarioServicios.reponerCapas(
                        original,
                        movimientoInversoGuardado
                );
            }
        }

        documento.setIdEstado(INACTIVO_GENERAL);

        Documento documentoAnulado =
                documentoRepositorio.save(documento);

        return convertirADto(documentoAnulado);
    }

    private void validarPersona(
            Integer idPersona,
            Integer tipoMovimiento) {

        Persona persona = personaRepositorio.findById(idPersona)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "La persona indicada no existe."
                        )
                );

        if (!Objects.equals(persona.getIdEstado(), ACTIVO_PERSONA)) {
            throw new IllegalArgumentException(
                    "La persona seleccionada está inactiva."
            );
        }

        if (Objects.equals(tipoMovimiento, ENTRADA)) {

            Proveedor proveedor = proveedorRepositorio
                    .findByIdPersona(idPersona)
                    .orElseThrow(() ->
                            new IllegalArgumentException(
                                    "La persona seleccionada no está registrada como proveedor."
                            )
                    );

            if (!Objects.equals(proveedor.getIdEstado(), ACTIVO_GENERAL)) {
                throw new IllegalArgumentException(
                        "El proveedor seleccionado está inactivo."
                );
            }

        } else {

            boolean esCliente =
                    clienteRepositorio.existsByIdPersona(idPersona);

            if (!esCliente) {
                throw new IllegalArgumentException(
                        "La persona seleccionada no está registrada como cliente."
                );
            }
        }
    }

    private void validarMontos(
            DetalleDocumentoGuardar entrada,
            BigDecimal precio,
            BigDecimal impuesto) {

        if (precio.compareTo(CERO) < 0
                || impuesto.compareTo(CERO) < 0) {

            throw new IllegalArgumentException(
                    "Los precios e impuestos no pueden ser negativos."
            );
        }

        if (impuesto.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException(
                    "El porcentaje de impuesto no puede superar el 100%."
            );
        }

        if (entrada.notas() != null && entrada.notas().length() > 255) {
            throw new IllegalArgumentException(
                    "Las notas no pueden superar los 255 caracteres."
            );
        }
    }

    private void aplicarMovimiento(
            Inventario inventario,
            Integer tipoMovimiento,
            Integer cantidad) {

        if (Objects.equals(tipoMovimiento, ENTRADA)) {

            try {
                inventario.setStockActual(
                        Math.addExact(
                                inventario.getStockActual(),
                                cantidad
                        )
                );

            } catch (ArithmeticException ex) {
                throw new IllegalArgumentException(
                        "La cantidad supera el stock máximo permitido para el producto "
                                + inventario.getIdProducto() + "."
                );
            }

        } else if (Objects.equals(tipoMovimiento, SALIDA)) {

            if (inventario.getStockActual() < cantidad) {
                throw new IllegalArgumentException(
                        "Stock insuficiente para el producto "
                                + inventario.getIdProducto() + "."
                );
            }

            inventario.setStockActual(
                    inventario.getStockActual() - cantidad
            );

        } else {
            throw new IllegalArgumentException(
                    "El tipo de movimiento no es válido."
            );
        }
    }

    private BigDecimal redondear(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }

    private void validarImporteBD(BigDecimal valor, String campo) {

        if (valor.compareTo(MAXIMO_IMPORTE) > 0) {
            throw new IllegalArgumentException(
                    "El importe de " + campo
                            + " supera el máximo permitido de 99,999,999.99."
            );
        }
    }

    private DocumentoSalida convertirADto(Documento documento) {

        List<DetalleDocumentoSalida> detalles =
                detalleRepositorio.findByIdDocumento(
                                documento.getIdDocumento()
                        )
                        .stream()
                        .map(detalle -> new DetalleDocumentoSalida(
                                detalle.getIdDetalleDocumento(),
                                detalle.getIdProducto(),
                                detalle.getCantidad(),
                                detalle.getPrecioUnitario(),
                                detalle.getIdDescuento(),
                                detalle.getPorcentajeDescuento(),
                                detalle.getMontoDescuento(),
                                detalle.getSubtotal(),
                                detalle.getPorcentajeImpuesto(),
                                detalle.getMontoImpuesto(),
                                detalle.getMontoTotal(),
                                detalle.getNotas()
                        ))
                        .collect(Collectors.toList());

        return new DocumentoSalida(
                documento.getIdDocumento(),
                documento.getIdTipoDocumento(),
                documento.getNumeroDocumento(),
                documento.getFechaEmision(),
                documento.getMontoTotal(),
                documento.getIdPersona(),
                documento.getCreadoPorUsuario(),
                documento.getIdEstado(),
                detalles
        );
    }
}
