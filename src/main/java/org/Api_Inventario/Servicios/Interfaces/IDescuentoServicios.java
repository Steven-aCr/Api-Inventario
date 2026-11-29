package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Descuento.*;

import java.util.List;
import java.util.Optional;

public interface IDescuentoServicios {

    List<DescuentoSalida> obtenerTodos();

    Optional<DescuentoSalida> obtenerPorId(Integer id);

    DescuentoSalida guardar(DescuentoGuardar dto);

    DescuentoSalida modificar(Integer id, DescuentoGuardar dto);

    DescuentoSalida cambiarEstado(Integer id, Boolean activo);

    List<ProductoDescuentoSalida> obtenerPorProducto(
            Integer idProducto
    );

    List<ProductoDescuentoSalida> obtenerVigentesPorProducto(
            Integer idProducto
    );

    ProductoDescuentoSalida asignar(
            Integer idProducto,
            Integer idDescuento,
            Integer idUsuario
    );

    ProductoDescuentoSalida cambiarEstadoAsignacion(
            Integer idProducto,
            Integer idDescuento,
            Boolean activo
    );
}