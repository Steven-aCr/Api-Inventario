
package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Seguridad.Servicios.UsuarioAdminService;
import org.Api_Inventario.Seguridad.dtos.RolRespuesta;
import org.Api_Inventario.Seguridad.dtos.UsuarioActualizar;
import org.Api_Inventario.Seguridad.dtos.UsuarioCrear;
import org.Api_Inventario.Seguridad.dtos.UsuarioEstado;
import org.Api_Inventario.Seguridad.dtos.UsuarioRespuesta;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class UsuarioControlador {

    private final UsuarioAdminService usuarioAdminService;

    public UsuarioControlador(UsuarioAdminService usuarioAdminService) {
        this.usuarioAdminService = usuarioAdminService;
    }

    // =========================================================
    // LISTAR USUARIOS
    // =========================================================

    @GetMapping
    public ResponseEntity<PaginaRespuesta<UsuarioRespuesta>> obtenerTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<UsuarioRespuesta> resultado = usuarioAdminService.obtenerTodos(page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    // =========================================================
    // CONSULTAR USUARIO
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<UsuarioRespuesta> obtenerPorId(
            @PathVariable Integer id
    ) {

        return ResponseEntity.ok(
                usuarioAdminService.obtenerPorId(id)
        );
    }

    // =========================================================
    // CREAR USUARIO
    // =========================================================

    @PostMapping
    public ResponseEntity<UsuarioRespuesta> crear(
            @Valid @RequestBody UsuarioCrear dto
    ) {

        UsuarioRespuesta respuesta = usuarioAdminService.crear(dto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(respuesta);
    }

    // =========================================================
    // ACTUALIZAR USUARIO
    // =========================================================

    @PutMapping("/{id}")
    public ResponseEntity<UsuarioRespuesta> actualizar(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioActualizar dto
    ) {

        return ResponseEntity.ok(
                usuarioAdminService.actualizar(id, dto)
        );
    }

    // =========================================================
    // ACTIVAR / DESACTIVAR USUARIO
    // =========================================================

    @PatchMapping("/{id}/estado")
    public ResponseEntity<UsuarioRespuesta> cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody UsuarioEstado dto
    ) {

        return ResponseEntity.ok(
                usuarioAdminService.cambiarEstado(id, dto)
        );
    }

    // =========================================================
    // CONSULTAR ROLES
    // =========================================================

    @GetMapping("/roles")
    public ResponseEntity<List<RolRespuesta>> obtenerRoles() {

        return ResponseEntity.ok(
                usuarioAdminService.obtenerRoles()
        );
    }
}
