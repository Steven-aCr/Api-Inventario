
package org.Api_Inventario.Servicios.Implementaciones;

import org.Api_Inventario.Modelos.Inventario;
import org.Api_Inventario.Modelos.MovimientoInventario;
import org.Api_Inventario.Repositorios.IInventarioRepositorios;
import org.Api_Inventario.Repositorios.IMovimientoInventarioRepositorios;
import org.Api_Inventario.Servicios.Interfaces.IInventarioServicios;
import org.Api_Inventario.dtos.Inventario.InventarioGuardar;
import org.Api_Inventario.dtos.Inventario.InventarioModificar;
import org.Api_Inventario.dtos.Inventario.InventarioSalida;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class InventarioServicios implements IInventarioServicios {

    private static final int ENTRADA = 1;
    private static final int ESTADO_DISPONIBLE = 7;

    private static final BigDecimal COSTO_MAXIMO =
            new BigDecimal("99999999.99");

    private final IInventarioRepositorios inventarioRepositorio;
    private final IMovimientoInventarioRepositorios movimientoRepositorio;
    private final GestionCapasInventarioServicios gestionCapasServicios;

    public InventarioServicios(
            IInventarioRepositorios inventarioRepositorio,
            IMovimientoInventarioRepositorios movimientoRepositorio,
            GestionCapasInventarioServicios gestionCapasServicios) {

        this.inventarioRepositorio = inventarioRepositorio;
        this.movimientoRepositorio = movimientoRepositorio;
        this.gestionCapasServicios = gestionCapasServicios;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<InventarioSalida> obtenerTodos(int page, int size) {

        return inventarioRepositorio.findAll(PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idInventario")
        )).map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InventarioSalida> obtenerPorProducto(
            Integer idProducto) {

        return inventarioRepositorio
                .findByIdProducto(idProducto)
                .map(this::convertirADto);
    }

    @Override
    @Transactional
    public InventarioSalida guardar(
            InventarioGuardar dto,
            Integer idUsuario) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Los datos del inventario son obligatorios."
            );
        }

        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "El usuario que registra el inventario no es válido."
            );
        }

        // Cada producto debe tener un único registro de inventario.
        if (inventarioRepositorio
                .findByIdProducto(dto.idProducto())
                .isPresent()) {

            throw new IllegalArgumentException(
                    "Ya existe un registro de inventario para el producto "
                            + dto.idProducto()
            );
        }

        if (dto.stockActual() == null || dto.stockActual() < 0) {
            throw new IllegalArgumentException(
                    "El stock inicial no puede ser negativo."
            );
        }

        if (dto.precioCompra() == null
                || dto.precioCompra().signum() < 0) {

            throw new IllegalArgumentException(
                    "El precio de compra no puede ser negativo."
            );
        }

        BigDecimal costoInicial = dto.precioCompra()
                .setScale(2, RoundingMode.HALF_UP);

        if (costoInicial.compareTo(COSTO_MAXIMO) > 0) {
            throw new IllegalArgumentException(
                    "El costo inicial supera el máximo permitido "
                            + "(99999999.99)."
            );
        }

        Inventario inventario = new Inventario();

        inventario.setIdProducto(dto.idProducto());
        inventario.setPrecioCompra(dto.precioCompra());
        inventario.setPrecioVenta(dto.precioVenta());
        inventario.setStockActual(dto.stockActual());
        inventario.setStockMinimo(dto.stockMinimo());
        inventario.setIdEstado(ESTADO_DISPONIBLE);
        inventario.setFechaCreacion(LocalDateTime.now());

        // Primero se guarda el inventario para obtener su identificador.
        Inventario guardado =
                inventarioRepositorio.save(inventario);

        /*
         * Si el inventario comienza con existencias,
         * se genera automáticamente una entrada inicial
         * y su correspondiente capa PEPS.
         */
        if (dto.stockActual() > 0) {

            MovimientoInventario movimientoInicial =
                    new MovimientoInventario();

            movimientoInicial.setIdTipoMovimiento(ENTRADA);
            movimientoInicial.setCantidad(dto.stockActual());
            movimientoInicial.setCostoUnitario(costoInicial);
            movimientoInicial.setNotas(
                    "Registro de existencias iniciales del inventario."
            );
            movimientoInicial.setCreadoPorUsuario(idUsuario);
            movimientoInicial.setIdInventario(
                    guardado.getIdInventario()
            );
            movimientoInicial.setIdDetalleDocumento(null);
            movimientoInicial.setIdMovimientoOriginalRevertido(null);

            // Se guarda el movimiento para obtener su identificador.
            MovimientoInventario movimientoGuardado =
                    movimientoRepositorio.save(movimientoInicial);

            // Se genera la capa PEPS y su asociación con el movimiento.
            gestionCapasServicios.crearCapa(
                    movimientoGuardado,
                    dto.stockActual(),
                    costoInicial,
                    null
            );
        }

        return convertirADto(guardado);
    }

    @Override
    @Transactional
    public InventarioSalida modificar(InventarioModificar dto) {

        Inventario inventario = inventarioRepositorio
                .findById(dto.idInventario())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "No existe un inventario con id "
                                        + dto.idInventario()
                        )
                );

        /*
         * El stock actual no se modifica desde este método.
         * Las entradas y salidas deben realizarse mediante
         * MovimientoInventario para conservar el historial.
         */
        if (!Integer.valueOf(7).equals(dto.idEstado())
                && !Integer.valueOf(8).equals(dto.idEstado())) {

            throw new IllegalArgumentException(
                    "El estado del inventario debe ser 7 (Disponible) "
                            + "o 8 (Inactivo)."
            );
        }

        inventario.setPrecioCompra(dto.precioCompra());
        inventario.setPrecioVenta(dto.precioVenta());
        inventario.setStockMinimo(dto.stockMinimo());
        inventario.setIdEstado(dto.idEstado());

        Inventario guardado =
                inventarioRepositorio.save(inventario);

        return convertirADto(guardado);
    }

    private InventarioSalida convertirADto(Inventario entidad) {

        return new InventarioSalida(
                entidad.getIdInventario(),
                entidad.getIdProducto(),
                entidad.getPrecioCompra(),
                entidad.getPrecioVenta(),
                entidad.getStockActual(),
                entidad.getStockMinimo(),
                entidad.getIdEstado(),
                entidad.getFechaCreacion()
        );
    }
}
