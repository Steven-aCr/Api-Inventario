package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Proveedor.*;
import org.springframework.data.domain.Page;
import java.util.Optional;

public interface IProveedorServicios {
    Page<ProveedorSalida> obtenerTodos(Integer estado, int page, int size);
    Optional<ProveedorSalida> obtenerPorId(Integer id);
    ProveedorSalida guardar(ProveedorGuardar dto);
    ProveedorSalida modificar(ProveedorModificar dto);
    void desactivar(Integer id);
}
