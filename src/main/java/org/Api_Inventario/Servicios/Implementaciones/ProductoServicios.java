
package org.Api_Inventario.Servicios.Implementaciones;

import org.Api_Inventario.Modelos.Categoria;
import org.Api_Inventario.Modelos.Producto;
import org.Api_Inventario.Repositorios.ICategoriaRepositorios;
import org.Api_Inventario.Repositorios.IProductoRepositorios;
import org.Api_Inventario.Servicios.Interfaces.IProductoServicios;
import org.Api_Inventario.dtos.Producto.ProductoGuardar;
import org.Api_Inventario.dtos.Producto.ProductoModificar;
import org.Api_Inventario.dtos.Producto.ProductoSalida;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProductoServicios implements IProductoServicios {

    private static final int PRODUCTO_DISPONIBLE = 5;
    private static final int PRODUCTO_NO_DISPONIBLE = 6;

    private static final int CATEGORIA_ACTIVA = 1;

    private final IProductoRepositorios productoRepositorio;
    private final ICategoriaRepositorios categoriaRepositorio;

    public ProductoServicios(
            IProductoRepositorios productoRepositorio,
            ICategoriaRepositorios categoriaRepositorio) {

        this.productoRepositorio = productoRepositorio;
        this.categoriaRepositorio = categoriaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductoSalida> obtenerTodos(int page, int size) {

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idProducto")
        );

        return productoRepositorio.findAll(pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProductoSalida> obtenerPorId(Integer id) {

        return productoRepositorio.findById(id)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductoSalida> obtenerPorCategoria(
            Integer idCategoria,
            int page,
            int size) {

        if (!categoriaRepositorio.existsById(idCategoria)) {

            throw new IllegalArgumentException(
                    "La categoría no existe."
            );
        }

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idProducto")
        );

        return productoRepositorio
                .findByIdCategoria(idCategoria, pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional
    public ProductoSalida guardar(
            ProductoGuardar dto,
            Integer idUsuario) {

        validarCategoriaActiva(dto.idCategoria());

        if (productoRepositorio.existsByCodigoBarras(dto.codigoBarras())) {

            throw new IllegalArgumentException(
                    "Ya existe un producto con el mismo código de barras."
            );
        }

        Producto producto = new Producto();

        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setCodigoBarras(dto.codigoBarras());
        producto.setImagenUrl(dto.imagenUrl());

        producto.setIdEstado(PRODUCTO_DISPONIBLE);
        producto.setIdCategoria(dto.idCategoria());

        producto.setCreadoPorUsuario(idUsuario);

        // fechaCreacion se asigna mediante @PrePersist.

        Producto guardado = productoRepositorio.save(producto);

        return convertirADto(guardado);
    }

    @Override
    @Transactional
    public ProductoSalida modificar(ProductoModificar dto) {

        validarEstadoProducto(dto.idEstado());

        Producto producto = productoRepositorio.findById(dto.idProducto())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El producto no existe."
                        )
                );

        /*
         * Si conserva su categoría actual, se permite mantenerla
         * aunque haya sido desactivada posteriormente.
         *
         * Si cambia de categoría, la nueva debe estar activa.
         */
        if (producto.getIdCategoria().equals(dto.idCategoria())) {

            validarCategoriaExiste(dto.idCategoria());

        } else {

            validarCategoriaActiva(dto.idCategoria());
        }

        if (productoRepositorio.existsByCodigoBarrasAndIdProductoNot(
                dto.codigoBarras(),
                dto.idProducto())) {

            throw new IllegalArgumentException(
                    "Ya existe otro producto con el mismo código de barras."
            );
        }

        // No se modifican fechaCreacion ni creadoPorUsuario.
        producto.setNombre(dto.nombre());
        producto.setDescripcion(dto.descripcion());
        producto.setCodigoBarras(dto.codigoBarras());
        producto.setImagenUrl(dto.imagenUrl());

        producto.setIdEstado(dto.idEstado());
        producto.setIdCategoria(dto.idCategoria());

        Producto modificado = productoRepositorio.save(producto);

        return convertirADto(modificado);
    }

    private void validarEstadoProducto(Integer estado) {

        if (estado != PRODUCTO_DISPONIBLE &&
                estado != PRODUCTO_NO_DISPONIBLE) {

            throw new IllegalArgumentException(
                    "El estado del producto debe ser 5 (disponible) o 6 (no disponible)."
            );
        }
    }

    private void validarCategoriaExiste(Integer idCategoria) {

        if (!categoriaRepositorio.existsById(idCategoria)) {

            throw new IllegalArgumentException(
                    "La categoría indicada no existe."
            );
        }
    }

    private void validarCategoriaActiva(Integer idCategoria) {

        Categoria categoria = categoriaRepositorio.findById(idCategoria)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La categoría indicada no existe."
                        )
                );

        if (!Integer.valueOf(CATEGORIA_ACTIVA).equals(
                categoria.getIdEstado())) {

            throw new IllegalArgumentException(
                    "La categoría seleccionada está inactiva. Seleccione una categoría activa."
            );
        }
    }

    private ProductoSalida convertirADto(Producto entidad) {

        return new ProductoSalida(
                entidad.getIdProducto(),
                entidad.getNombre(),
                entidad.getDescripcion(),
                entidad.getCodigoBarras(),
                entidad.getImagenUrl(),
                entidad.getFechaCreacion(),
                entidad.getIdEstado(),
                entidad.getIdCategoria()
        );
    }
}
