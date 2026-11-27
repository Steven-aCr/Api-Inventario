
package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Producto.ProductoGuardar;
import org.Api_Inventario.dtos.Producto.ProductoModificar;
import org.Api_Inventario.dtos.Producto.ProductoSalida;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface IProductoServicios {

    Page<ProductoSalida> obtenerTodos(int page, int size);

    Optional<ProductoSalida> obtenerPorId(Integer id);

    Page<ProductoSalida> obtenerPorCategoria(
            Integer idCategoria,
            int page,
            int size
    );

    ProductoSalida guardar(ProductoGuardar dto, Integer idUsuario);

    ProductoSalida modificar(ProductoModificar dto);
}
