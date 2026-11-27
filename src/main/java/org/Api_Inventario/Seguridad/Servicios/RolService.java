
package org.Api_Inventario.Seguridad.Servicios;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Seguridad.Modelos.Rol;
import org.Api_Inventario.Seguridad.Repositorio.RolRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolService {

    private static final Integer ESTADO_ACTIVO = 1;

    @Autowired
    private RolRepositorio rolRepositorio;

    public List<Rol> obtenerRoles() {
        return rolRepositorio.findByIdEstado(ESTADO_ACTIVO);
    }

    public Rol obtenerPorId(Integer rolId) {
        return rolRepositorio.findByIdRolAndIdEstado(rolId, ESTADO_ACTIVO)
                .orElseThrow(() -> new EntityNotFoundException(
                        "El rol con id " + rolId + " no existe o está inactivo"
                ));
    }

    public Rol obtenerRolCliente() {
        return rolRepositorio.findByNombreIgnoreCaseAndIdEstado(
                        "Cliente",
                        ESTADO_ACTIVO
                )
                .orElseThrow(() -> new EntityNotFoundException(
                        "No existe un rol Cliente activo"
                ));
    }
}
