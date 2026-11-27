package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Cliente.*;
import org.springframework.data.domain.Page;
import java.util.Optional;

public interface IClienteServicios {
    Page<ClienteSalida> obtenerTodos(Integer estado, int page, int size);
    Optional<ClienteSalida> obtenerPorId(Integer id);
    ClienteSalida guardar(ClienteGuardar dto);
    ClienteSalida modificar(ClienteModificar dto);
    void desactivar(Integer id);
}
