
package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;

import org.Api_Inventario.Servicios.Interfaces.IEmpleadoServicios;
import org.Api_Inventario.dtos.Empleado.*;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/empleados")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class EmpleadoControlador {

    private final IEmpleadoServicios servicios;

    public EmpleadoControlador(IEmpleadoServicios servicios) {
        this.servicios = servicios;
    }

    @GetMapping
    public ResponseEntity<PaginaRespuesta<EmpleadoSalida>> obtenerTodos(
            @RequestParam(required = false) String busqueda,
            @RequestParam(required = false) Integer estado,
            @RequestParam(required = false) Integer departamentoId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<EmpleadoSalida> resultado = servicios.obtenerTodos(
                busqueda,
                estado,
                departamentoId,
                page,
                size
        );

        return ResponseEntity.ok(
                PaginaRespuesta.desde(resultado)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmpleadoSalida> obtenerPorId(
            @PathVariable Integer id) {

        return servicios.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<EmpleadoSalida> guardar(
            @Valid @RequestBody EmpleadoGuardar dto) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(servicios.guardar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EmpleadoSalida> modificar(
            @PathVariable Integer id,
            @Valid @RequestBody EmpleadoModificar dto) {

        return ResponseEntity.ok(
                servicios.modificar(id, dto)
        );
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<Void> cambiarEstado(
            @PathVariable Integer id,
            @RequestBody EmpleadoEstado dto) {

        servicios.cambiarEstado(id, dto.activo());

        return ResponseEntity.noContent().build();
    }
}
