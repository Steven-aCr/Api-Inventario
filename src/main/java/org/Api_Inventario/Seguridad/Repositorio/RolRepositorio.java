
package org.Api_Inventario.Seguridad.Repositorio;

import org.Api_Inventario.Seguridad.Modelos.Rol;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolRepositorio extends JpaRepository<Rol, Integer> {

    List<Rol> findByIdEstado(Integer idEstado);

    Optional<Rol> findByIdRolAndIdEstado(Integer idRol, Integer idEstado);

    Optional<Rol> findByNombreIgnoreCaseAndIdEstado(String nombre, Integer idEstado);
}