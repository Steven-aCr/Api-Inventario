
package org.Api_Inventario.Seguridad.Repositorio;

import org.Api_Inventario.Seguridad.Modelos.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PermissionRepositorio
        extends JpaRepository<Permission, Integer> {

    Page<Permission> findByActivoTrue(Pageable pageable);

    Optional<Permission> findByIdPermisoAndActivoTrue(Integer idPermiso);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdPermisoNot(
            String nombre,
            Integer idPermiso
    );
}
