
package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Inventario.InventarioGuardar;
import org.Api_Inventario.dtos.Inventario.InventarioModificar;
import org.Api_Inventario.dtos.Inventario.InventarioSalida;

import org.springframework.data.domain.Page;

import java.util.Optional;

public interface IInventarioServicios {

    Page<InventarioSalida> obtenerTodos(int page, int size);

    Optional<InventarioSalida> obtenerPorProducto(Integer idProducto);

    InventarioSalida guardar(
            InventarioGuardar dto,
            Integer idUsuario
    );

    InventarioSalida modificar(InventarioModificar dto);
}
