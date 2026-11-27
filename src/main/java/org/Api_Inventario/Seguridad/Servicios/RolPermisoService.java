
package org.Api_Inventario.Seguridad.Servicios;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Seguridad.Modelos.Permission;
import org.Api_Inventario.Seguridad.Modelos.Rol;
import org.Api_Inventario.Seguridad.Modelos.RolPermission;
import org.Api_Inventario.Seguridad.Modelos.RolPermissionId;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Seguridad.Repositorio.PermissionRepositorio;
import org.Api_Inventario.Seguridad.Repositorio.RolPermissionRepositorio;
import org.Api_Inventario.Seguridad.dtos.RolPermisoAsignar;
import org.Api_Inventario.Seguridad.dtos.RolPermisoEstado;
import org.Api_Inventario.Seguridad.dtos.RolPermisoRespuesta;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;


@Service
public class RolPermisoService {

    private final RolPermissionRepositorio rolPermissionRepositorio;
    private final PermissionRepositorio permissionRepositorio;
    private final RolService rolService;

    public RolPermisoService(
            RolPermissionRepositorio rolPermissionRepositorio,
            PermissionRepositorio permissionRepositorio,
            RolService rolService
    ) {
        this.rolPermissionRepositorio = rolPermissionRepositorio;
        this.permissionRepositorio = permissionRepositorio;
        this.rolService = rolService;
    }

    // =========================================================
    // CONSULTAR PERMISOS ASIGNADOS A UN ROL
    // Incluye asignaciones activas e inactivas.
    // =========================================================

    @Transactional(readOnly = true)
    public Page<RolPermisoRespuesta> obtenerPorRol(Integer rolId, int page, int size) {

        Rol rol = rolService.obtenerPorId(rolId);

        return rolPermissionRepositorio.findByRolId(
                rol.getIdRol(), PaginacionUtil.crear(
                        page, size, Sort.by(Sort.Direction.ASC, "id.permisoId")
                )).map(this::convertir);
    }

    // =========================================================
    // ASIGNAR UN PERMISO A UN ROL
    // Si ya existe una asignación inactiva, se reactiva.
    // =========================================================

    @Transactional
    public RolPermisoRespuesta asignar(
            Integer rolId,
            RolPermisoAsignar dto
    ) {

        Rol rol = rolService.obtenerPorId(rolId);

        Permission permiso = permissionRepositorio
                .findByIdPermisoAndActivoTrue(dto.getPermisoId())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El permiso no existe o está inactivo."
                        )
                );

        Integer usuarioAutenticado = obtenerUsuarioAutenticado();

        RolPermission asignacionExistente =
                rolPermissionRepositorio
                        .findByRolIdAndPermisoId(
                                rolId,
                                permiso.getIdPermiso()
                        )
                        .orElse(null);

        // Si la asignación ya existe, se conserva el historial.
        if (asignacionExistente != null) {

            if (Boolean.TRUE.equals(asignacionExistente.getActivo())) {
                throw new IllegalArgumentException(
                        "El permiso ya está asignado a este rol."
                );
            }

            // Reactivar sin sobrescribir AssignedByUser.
            asignacionExistente.setActivo(true);

            RolPermission reactivada =
                    rolPermissionRepositorio.save(asignacionExistente);

            return convertir(reactivada);
        }

        // Crear una asignación nueva.
        RolPermissionId id = RolPermissionId.builder()
                .rolId(rol.getIdRol())
                .permisoId(permiso.getIdPermiso())
                .build();

        RolPermission asignacion = RolPermission.builder()
                .id(id)
                .rol(rol)
                .permiso(permiso)
                .asignadoPorUsuario(usuarioAutenticado)
                .activo(true)
                .build();

        RolPermission guardada =
                rolPermissionRepositorio.save(asignacion);

        return convertir(guardada);
    }

    // =========================================================
    // ACTIVAR / RETIRAR UNA ASIGNACIÓN
    // No elimina el registro histórico.
    // =========================================================

    @Transactional
    public RolPermisoRespuesta cambiarEstado(
            Integer rolId,
            Integer permisoId,
            RolPermisoEstado dto
    ) {

        rolService.obtenerPorId(rolId);

        RolPermission asignacion = rolPermissionRepositorio
                .findByRolIdAndPermisoId(rolId, permisoId)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No existe una asignación de este permiso para el rol."
                        )
                );

        asignacion.setActivo(dto.getActivo());

        RolPermission actualizada =
                rolPermissionRepositorio.save(asignacion);

        return convertir(actualizada);
    }

    // =========================================================
    // OBTENER EL USUARIO AUTENTICADO
    // =========================================================

    private Integer obtenerUsuarioAutenticado() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof Usuario usuario)) {

            throw new AccessDeniedException(
                    "No fue posible identificar al usuario autenticado."
            );
        }

        return usuario.getIdUsuario();
    }

    // =========================================================
    // CONVERTIR ASIGNACIÓN A DTO
    // =========================================================

    private RolPermisoRespuesta convertir(RolPermission asignacion) {

        boolean asignacionActiva =
                Boolean.TRUE.equals(asignacion.getActivo());

        boolean permisoActivo =
                asignacion.getPermiso() != null
                        && Boolean.TRUE.equals(
                        asignacion.getPermiso().getActivo()
                );

        return RolPermisoRespuesta.builder()
                .rolId(asignacion.getRol().getIdRol())
                .nombreRol(asignacion.getRol().getNombre())

                .permisoId(asignacion.getPermiso().getIdPermiso())
                .nombrePermiso(asignacion.getPermiso().getNombre())
                .descripcionPermiso(
                        asignacion.getPermiso().getDescripcion()
                )

                .fechaAsignacion(asignacion.getFechaAsignacion())
                .asignadoPorUsuario(asignacion.getAsignadoPorUsuario())

                .activo(asignacionActiva)
                .permisoActivo(permisoActivo)
                .accesoEfectivo(asignacionActiva && permisoActivo)
                .build();
    }
}
