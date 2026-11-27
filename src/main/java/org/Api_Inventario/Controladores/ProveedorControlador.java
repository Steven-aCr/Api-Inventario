package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Servicios.Interfaces.IProveedorServicios;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.Api_Inventario.dtos.Proveedor.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/proveedores")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ProveedorControlador {
    private final IProveedorServicios servicios;
    public ProveedorControlador(IProveedorServicios servicios) { this.servicios = servicios; }

    @GetMapping
    public ResponseEntity<PaginaRespuesta<ProveedorSalida>> obtenerTodos(
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ProveedorSalida> resultado = servicios.obtenerTodos(estado, page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProveedorSalida> obtenerPorId(@PathVariable Integer id) {
        return servicios.obtenerPorId(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ProveedorSalida> guardar(@Valid @RequestBody ProveedorGuardar dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicios.guardar(dto));
    }

    @PutMapping
    public ResponseEntity<ProveedorSalida> modificar(@Valid @RequestBody ProveedorModificar dto) {
        return ResponseEntity.ok(servicios.modificar(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        servicios.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
