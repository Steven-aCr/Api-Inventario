package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.MovimientoInventario.MovimientoInventarioGuardar;
import org.Api_Inventario.dtos.MovimientoInventario.MovimientoInventarioSalida;

import org.springframework.data.domain.Page;
import java.util.Optional;

public interface IMovimientoInventarioServicios {

    Page<MovimientoInventarioSalida> obtenerTodos(int page, int size);

    Optional<MovimientoInventarioSalida> obtenerPorId(Integer id);

    Page<MovimientoInventarioSalida> obtenerPorInventario(Integer idInventario, int page, int size);

    MovimientoInventarioSalida guardar(
            MovimientoInventarioGuardar dto,
            Integer idUsuario
    );
}