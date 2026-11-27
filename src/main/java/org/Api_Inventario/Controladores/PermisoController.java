
package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.Api_Inventario.Seguridad.Servicios.PermisoService;
import org.Api_Inventario.Seguridad.dtos.PermisoActualizar;
import org.Api_Inventario.Seguridad.dtos.PermisoCrear;
import org.Api_Inventario.Seguridad.dtos.PermisoEstado;
import org.Api_Inventario.Seguridad.dtos.PermisoRespuesta;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;


@RestController
@RequestMapping("/api/permisos")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class PermisoController {

    private final PermisoService permisoService;

    @GetMapping
    public ResponseEntity<PaginaRespuesta<PermisoRespuesta>> obtenerTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<PermisoRespuesta> resultado = permisoService.obtenerTodos(page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/activos")
    public ResponseEntity<PaginaRespuesta<PermisoRespuesta>> obtenerActivos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<PermisoRespuesta> resultado = permisoService.obtenerActivos(page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PermisoRespuesta> obtenerPorId(
            @PathVariable Integer id) {
        return ResponseEntity.ok(permisoService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<PermisoRespuesta> crear(
            @Valid @RequestBody PermisoCrear dto) {
        PermisoRespuesta respuesta = permisoService.crear(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PermisoRespuesta> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody PermisoActualizar dto) {
        return ResponseEntity.ok(permisoService.actualizar(id, dto));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<PermisoRespuesta> cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody PermisoEstado dto) {
        return ResponseEntity.ok(permisoService.cambiarEstado(id, dto));
    }
}
