package org.Api_Inventario.Servicios.Implementaciones;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Modelos.Descuento;
import org.Api_Inventario.Modelos.Producto;
import org.Api_Inventario.Modelos.ProductoDescuento;
import org.Api_Inventario.Repositorios.IDescuentoRepositorio;
import org.Api_Inventario.Repositorios.IProductoDescuentoRepositorio;
import org.Api_Inventario.Repositorios.IProductoRepositorios;
import org.Api_Inventario.Servicios.Interfaces.IDescuentoServicios;
import org.Api_Inventario.dtos.Descuento.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class DescuentoServicios implements IDescuentoServicios {

    private static final int ACTIVO_GENERAL = 1;
    private static final int INACTIVO_GENERAL = 2;

    private final IDescuentoRepositorio descuentoRepositorio;
    private final IProductoDescuentoRepositorio productoDescuentoRepositorio;
    private final IProductoRepositorios productoRepositorio;

    public DescuentoServicios(
            IDescuentoRepositorio descuentoRepositorio,
            IProductoDescuentoRepositorio productoDescuentoRepositorio,
            IProductoRepositorios productoRepositorio) {

        this.descuentoRepositorio = descuentoRepositorio;
        this.productoDescuentoRepositorio = productoDescuentoRepositorio;
        this.productoRepositorio = productoRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public List<DescuentoSalida> obtenerTodos() {

        return descuentoRepositorio.findAll()
                .stream()
                .sorted(Comparator.comparing(
                        Descuento::getIdDescuento
                ).reversed())
                .map(this::convertir)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DescuentoSalida> obtenerPorId(Integer id) {

        return descuentoRepositorio.findById(id)
                .map(this::convertir);
    }

    @Override
    @Transactional
    public DescuentoSalida guardar(DescuentoGuardar dto) {

        validarDatos(dto);

        Descuento descuento = new Descuento();

        descuento.setNombre(dto.nombre().trim());
        descuento.setPorcentaje(dto.porcentaje());
        descuento.setFechaInicio(dto.fechaInicio());
        descuento.setFechaFin(dto.fechaFin());
        descuento.setIdEstado(ACTIVO_GENERAL);

        return convertir(descuentoRepositorio.save(descuento));
    }

    @Override
    @Transactional
    public DescuentoSalida modificar(
            Integer id,
            DescuentoGuardar dto) {

        validarDatos(dto);

        Descuento descuento = descuentoRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El descuento no existe."
                        )
                );

        descuento.setNombre(dto.nombre().trim());
        descuento.setPorcentaje(dto.porcentaje());
        descuento.setFechaInicio(dto.fechaInicio());
        descuento.setFechaFin(dto.fechaFin());

        return convertir(descuentoRepositorio.save(descuento));
    }

    @Override
    @Transactional
    public DescuentoSalida cambiarEstado(
            Integer id,
            Boolean activo) {

        if (activo == null) {
            throw new IllegalArgumentException(
                    "El estado del descuento es obligatorio."
            );
        }

        Descuento descuento = descuentoRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El descuento no existe."
                        )
                );

        descuento.setIdEstado(
                activo ? ACTIVO_GENERAL : INACTIVO_GENERAL
        );

        return convertir(descuentoRepositorio.save(descuento));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDescuentoSalida> obtenerPorProducto(
            Integer idProducto) {

        validarProducto(idProducto);

        return productoDescuentoRepositorio
                .findByIdProductoOrderByFechaAsignacionDesc(idProducto)
                .stream()
                .map(this::convertirAsignacion)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoDescuentoSalida> obtenerVigentesPorProducto(
            Integer idProducto) {

        validarProducto(idProducto);

        LocalDateTime ahora = LocalDateTime.now();

        return productoDescuentoRepositorio
                .findByIdProductoAndActivoTrue(idProducto)
                .stream()
                .map(asignacion -> descuentoRepositorio
                        .findById(asignacion.getIdDescuento())
                        .map(descuento -> convertirAsignacion(
                                asignacion,
                                descuento,
                                ahora
                        ))
                        .orElse(null))
                .filter(dto -> dto != null && Boolean.TRUE.equals(dto.vigente()))
                .toList();
    }

    @Override
    @Transactional
    public ProductoDescuentoSalida asignar(
            Integer idProducto,
            Integer idDescuento,
            Integer idUsuario) {

        if (idUsuario == null || idUsuario <= 0) {
            throw new IllegalArgumentException(
                    "No se pudo identificar al usuario autenticado."
            );
        }

        validarProducto(idProducto);

        Descuento descuento = descuentoRepositorio.findById(idDescuento)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El descuento no existe."
                        )
                );

        ProductoDescuento asignacion =
                productoDescuentoRepositorio
                        .findByIdProductoAndIdDescuento(
                                idProducto,
                                idDescuento
                        )
                        .orElseGet(() -> {
                            ProductoDescuento nueva =
                                    new ProductoDescuento();

                            nueva.setIdProducto(idProducto);
                            nueva.setIdDescuento(idDescuento);

                            return nueva;
                        });

        asignacion.setActivo(true);
        asignacion.setFechaAsignacion(LocalDateTime.now());
        asignacion.setAsignadoPorUsuario(idUsuario);

        ProductoDescuento guardada =
                productoDescuentoRepositorio.save(asignacion);

        return convertirAsignacion(
                guardada,
                descuento,
                LocalDateTime.now()
        );
    }

    @Override
    @Transactional
    public ProductoDescuentoSalida cambiarEstadoAsignacion(
            Integer idProducto,
            Integer idDescuento,
            Boolean activo) {

        if (activo == null) {
            throw new IllegalArgumentException(
                    "El estado de la asignación es obligatorio."
            );
        }

        ProductoDescuento asignacion =
                productoDescuentoRepositorio
                        .findByIdProductoAndIdDescuento(
                                idProducto,
                                idDescuento
                        )
                        .orElseThrow(() ->
                                new EntityNotFoundException(
                                        "La asignación del descuento no existe."
                                )
                        );

        asignacion.setActivo(activo);

        ProductoDescuento guardada =
                productoDescuentoRepositorio.save(asignacion);

        Descuento descuento = descuentoRepositorio.findById(idDescuento)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El descuento no existe."
                        )
                );

        return convertirAsignacion(
                guardada,
                descuento,
                LocalDateTime.now()
        );
    }

    private void validarDatos(DescuentoGuardar dto) {

        if (dto == null) {
            throw new IllegalArgumentException(
                    "Los datos del descuento son obligatorios."
            );
        }

        if (dto.nombre() == null || dto.nombre().isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del descuento es obligatorio."
            );
        }

        if (dto.porcentaje() == null
                || dto.porcentaje().compareTo(BigDecimal.ZERO) <= 0
                || dto.porcentaje().compareTo(new BigDecimal("100")) > 0) {

            throw new IllegalArgumentException(
                    "El porcentaje debe ser mayor que cero y no superar 100."
            );
        }

        if (dto.fechaInicio() == null || dto.fechaFin() == null) {
            throw new IllegalArgumentException(
                    "Las fechas del descuento son obligatorias."
            );
        }

        if (!dto.fechaFin().isAfter(dto.fechaInicio())) {
            throw new IllegalArgumentException(
                    "La fecha de finalización debe ser posterior a la fecha de inicio."
            );
        }
    }

    private void validarProducto(Integer idProducto) {

        if (idProducto == null || idProducto <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del producto no es válido."
            );
        }

        Producto producto = productoRepositorio.findById(idProducto)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El producto no existe."
                        )
                );

        if (!Integer.valueOf(5).equals(producto.getIdEstado())) {
            throw new IllegalArgumentException(
                    "No se pueden administrar descuentos de un producto no disponible."
            );
        }
    }

    private boolean estaVigente(
            Descuento descuento,
            ProductoDescuento asignacion,
            LocalDateTime ahora) {

        return Boolean.TRUE.equals(asignacion.getActivo())
                && Integer.valueOf(ACTIVO_GENERAL)
                .equals(descuento.getIdEstado())
                && !ahora.isBefore(descuento.getFechaInicio())
                && !ahora.isAfter(descuento.getFechaFin());
    }

    private DescuentoSalida convertir(Descuento descuento) {

        return new DescuentoSalida(
                descuento.getIdDescuento(),
                descuento.getNombre(),
                descuento.getPorcentaje(),
                descuento.getFechaInicio(),
                descuento.getFechaFin(),
                descuento.getFechaCreacion(),
                descuento.getIdEstado()
        );
    }

    private ProductoDescuentoSalida convertirAsignacion(
            ProductoDescuento asignacion) {

        Descuento descuento = descuentoRepositorio
                .findById(asignacion.getIdDescuento())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El descuento asignado ya no existe."
                        )
                );

        return convertirAsignacion(
                asignacion,
                descuento,
                LocalDateTime.now()
        );
    }

    private ProductoDescuentoSalida convertirAsignacion(
            ProductoDescuento asignacion,
            Descuento descuento,
            LocalDateTime ahora) {

        return new ProductoDescuentoSalida(
                asignacion.getIdProducto(),
                descuento.getIdDescuento(),
                descuento.getNombre(),
                descuento.getPorcentaje(),
                descuento.getFechaInicio(),
                descuento.getFechaFin(),
                descuento.getIdEstado(),
                asignacion.getActivo(),
                asignacion.getFechaAsignacion(),
                asignacion.getAsignadoPorUsuario(),
                estaVigente(descuento, asignacion, ahora)
        );
    }
}