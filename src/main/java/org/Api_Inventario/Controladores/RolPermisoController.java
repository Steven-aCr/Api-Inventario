
package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.Api_Inventario.Seguridad.Servicios.RolPermisoService;
import org.Api_Inventario.Seguridad.dtos.RolPermisoAsignar;
import org.Api_Inventario.Seguridad.dtos.RolPermisoEstado;
import org.Api_Inventario.Seguridad.dtos.RolPermisoRespuesta;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/roles/{rolId}/permisos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class RolPermisoController {

    private final RolPermisoService rolPermisoService;

    // Consultar todas las asignaciones de un rol.
    @GetMapping
    public ResponseEntity<PaginaRespuesta<RolPermisoRespuesta>> obtenerPorRol(
            @PathVariable Integer rolId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<RolPermisoRespuesta> resultado =
                rolPermisoService.obtenerPorRol(rolId, page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    // Asignar un permiso a un rol.
    @PostMapping
    public ResponseEntity<RolPermisoRespuesta> asignar(
            @PathVariable Integer rolId,
            @Valid @RequestBody RolPermisoAsignar dto) {

        RolPermisoRespuesta respuesta =
                rolPermisoService.asignar(rolId, dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    // Activar o retirar una asignación sin eliminar su historial.
    @PatchMapping("/{permisoId}/estado")
    public ResponseEntity<RolPermisoRespuesta> cambiarEstado(
            @PathVariable Integer rolId,
            @PathVariable Integer permisoId,
            @Valid @RequestBody RolPermisoEstado dto) {

        return ResponseEntity.ok(
                rolPermisoService.cambiarEstado(
                        rolId,
                        permisoId,
                        dto
                )
        );
    }
}
