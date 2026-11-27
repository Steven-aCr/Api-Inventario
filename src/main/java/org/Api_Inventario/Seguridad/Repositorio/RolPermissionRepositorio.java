
package org.Api_Inventario.Seguridad.Repositorio;

import org.Api_Inventario.Seguridad.Modelos.RolPermission;
import org.Api_Inventario.Seguridad.Modelos.RolPermissionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RolPermissionRepositorio
        extends JpaRepository<RolPermission, RolPermissionId> {

    @Query("""
            SELECT rp
            FROM RolPermission rp
            WHERE rp.rol.idRol = :rolId
            """)
    Page<RolPermission> findByRolId(
            @Param("rolId") Integer rolId, Pageable pageable
    );

    @Query("""
            SELECT rp
            FROM RolPermission rp
            WHERE rp.rol.idRol = :rolId
              AND rp.permiso.idPermiso = :permisoId
            """)
    Optional<RolPermission> findByRolIdAndPermisoId(
            @Param("rolId") Integer rolId,
            @Param("permisoId") Integer permisoId
    );

    @Query("""
            SELECT COUNT(rp) > 0
            FROM RolPermission rp
            WHERE rp.rol.idRol = :rolId
              AND rp.permiso.idPermiso = :permisoId
              AND rp.activo = true
            """)
    boolean existeAsignacionActiva(
            @Param("rolId") Integer rolId,
            @Param("permisoId") Integer permisoId
    );
}
