
package org.Api_Inventario.Seguridad.Servicios;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Seguridad.Modelos.Permission;
import org.Api_Inventario.Seguridad.Repositorio.PermissionRepositorio;
import org.Api_Inventario.Seguridad.dtos.PermisoActualizar;
import org.Api_Inventario.Seguridad.dtos.PermisoCrear;
import org.Api_Inventario.Seguridad.dtos.PermisoEstado;
import org.Api_Inventario.Seguridad.dtos.PermisoRespuesta;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class PermisoService {

    private final PermissionRepositorio permisoRepositorio;

    public PermisoService(PermissionRepositorio permisoRepositorio) {
        this.permisoRepositorio = permisoRepositorio;
    }

    // =========================================================
    // LISTAR TODOS LOS PERMISOS
    // Incluye permisos activos e inactivos.
    // =========================================================

    @Transactional(readOnly = true)
    public Page<PermisoRespuesta> obtenerTodos(int page, int size) {

        return permisoRepositorio.findAll(PaginacionUtil.crear(
                page, size, Sort.by(Sort.Direction.ASC, "idPermiso")
        )).map(this::convertir);
    }

    // =========================================================
    // LISTAR SOLAMENTE PERMISOS ACTIVOS
    // =========================================================

    @Transactional(readOnly = true)
    public Page<PermisoRespuesta> obtenerActivos(int page, int size) {

        return permisoRepositorio.findByActivoTrue(PaginacionUtil.crear(
                page, size, Sort.by(Sort.Direction.ASC, "idPermiso")
        )).map(this::convertir);
    }

    // =========================================================
    // CONSULTAR PERMISO POR ID
    // Permite consultar también permisos inactivos.
    // =========================================================

    @Transactional(readOnly = true)
    public PermisoRespuesta obtenerPorId(Integer id) {

        Permission permiso = obtenerPermiso(id);

        return convertir(permiso);
    }

    // =========================================================
    // CREAR PERMISO
    // =========================================================

    @Transactional
    public PermisoRespuesta crear(PermisoCrear dto) {

        String nombre = normalizarNombre(dto.getNombre());

        validarNombreDuplicado(nombre);

        Permission permiso = Permission.builder()
                .nombre(nombre)
                .descripcion(normalizarDescripcion(dto.getDescripcion()))
                .activo(true)
                .build();

        Permission permisoGuardado = permisoRepositorio.save(permiso);

        return convertir(permisoGuardado);
    }

    // =========================================================
    // ACTUALIZAR PERMISO
    // =========================================================

    @Transactional
    public PermisoRespuesta actualizar(
            Integer id,
            PermisoActualizar dto
    ) {

        Permission permiso = obtenerPermiso(id);

        String nombre = normalizarNombre(dto.getNombre());

        validarNombreDuplicado(nombre, id);

        permiso.setNombre(nombre);
        permiso.setDescripcion(
                normalizarDescripcion(dto.getDescripcion())
        );

        Permission permisoActualizado = permisoRepositorio.save(permiso);

        return convertir(permisoActualizado);
    }

    // =========================================================
    // ACTIVAR / DESACTIVAR PERMISO
    // No elimina registros ni asignaciones históricas.
    // =========================================================

    @Transactional
    public PermisoRespuesta cambiarEstado(
            Integer id,
            PermisoEstado dto
    ) {

        Permission permiso = obtenerPermiso(id);

        permiso.setActivo(dto.getActivo());

        Permission permisoActualizado = permisoRepositorio.save(permiso);

        return convertir(permisoActualizado);
    }

    // =========================================================
    // VALIDACIONES
    // =========================================================

    private Permission obtenerPermiso(Integer id) {

        return permisoRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No existe un permiso con el identificador " + id
                        )
                );
    }

    private void validarNombreDuplicado(String nombre) {

        if (permisoRepositorio.existsByNombreIgnoreCase(nombre)) {

            throw new IllegalArgumentException(
                    "Ya existe un permiso con ese nombre."
            );
        }
    }

    private void validarNombreDuplicado(
            String nombre,
            Integer idPermiso
    ) {

        if (permisoRepositorio.existsByNombreIgnoreCaseAndIdPermisoNot(
                nombre,
                idPermiso
        )) {

            throw new IllegalArgumentException(
                    "Ya existe otro permiso con ese nombre."
            );
        }
    }

    private String normalizarNombre(String nombre) {

        if (nombre == null || nombre.isBlank()) {

            throw new IllegalArgumentException(
                    "El nombre del permiso es obligatorio."
            );
        }

        return nombre.trim().toUpperCase(Locale.ROOT);
    }

    private String normalizarDescripcion(String descripcion) {

        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }

        return descripcion.trim();
    }

    // =========================================================
    // CONVERSIÓN A DTO DE RESPUESTA
    // =========================================================

    private PermisoRespuesta convertir(Permission permiso) {

        return PermisoRespuesta.builder()
                .permisoId(permiso.getIdPermiso())
                .nombre(permiso.getNombre())
                .descripcion(permiso.getDescripcion())
                .fechaCreacion(permiso.getFechaCreacion())
                .activo(permiso.getActivo())
                .build();
    }
}
