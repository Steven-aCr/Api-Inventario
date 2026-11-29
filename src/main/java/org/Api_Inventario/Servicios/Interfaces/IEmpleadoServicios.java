
package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Empleado.*;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface IEmpleadoServicios {

    Page<EmpleadoSalida> obtenerTodos(
            String busqueda,
            Integer estado,
            Integer departamentoId,
            int page,
            int size
    );

    Optional<EmpleadoSalida> obtenerPorId(Integer id);

    EmpleadoSalida guardar(EmpleadoGuardar dto);

    EmpleadoSalida modificar(Integer id, EmpleadoModificar dto);

    void cambiarEstado(Integer id, boolean activo);
}
