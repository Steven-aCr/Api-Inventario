package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Servicios.Interfaces.IClienteServicios;
import org.Api_Inventario.dtos.Cliente.*;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/clientes")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class ClienteControlador {
    private final IClienteServicios servicios;
    public ClienteControlador(IClienteServicios servicios) { this.servicios = servicios; }

    @GetMapping
    public ResponseEntity<PaginaRespuesta<ClienteSalida>> obtenerTodos(
            @RequestParam(required = false) Integer estado,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Page<ClienteSalida> resultado = servicios.obtenerTodos(estado, page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ClienteSalida> obtenerPorId(@PathVariable Integer id) {
        return servicios.obtenerPorId(id).map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ClienteSalida> guardar(@Valid @RequestBody ClienteGuardar dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicios.guardar(dto));
    }

    @PutMapping
    public ResponseEntity<ClienteSalida> modificar(@Valid @RequestBody ClienteModificar dto) {
        return ResponseEntity.ok(servicios.modificar(dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(@PathVariable Integer id) {
        servicios.desactivar(id);
        return ResponseEntity.noContent().build();
    }
}
