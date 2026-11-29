package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Servicios.Interfaces.IDescuentoServicios;
import org.Api_Inventario.dtos.Descuento.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/descuentos")
@PreAuthorize("hasRole('ADMINISTRADOR')")
public class DescuentoControlador {

    private final IDescuentoServicios servicios;

    public DescuentoControlador(IDescuentoServicios servicios) {
        this.servicios = servicios;
    }

    @GetMapping
    public ResponseEntity<List<DescuentoSalida>> obtenerTodos() {
        return ResponseEntity.ok(servicios.obtenerTodos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DescuentoSalida> obtenerPorId(
            @PathVariable Integer id) {

        return servicios.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DescuentoSalida> guardar(
            @Valid @RequestBody DescuentoGuardar dto) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicios.guardar(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DescuentoSalida> modificar(
            @PathVariable Integer id,
            @Valid @RequestBody DescuentoGuardar dto) {

        return ResponseEntity.ok(servicios.modificar(id, dto));
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<DescuentoSalida> cambiarEstado(
            @PathVariable Integer id,
            @Valid @RequestBody DescuentoEstado dto) {

        return ResponseEntity.ok(
                servicios.cambiarEstado(id, dto.activo())
        );
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<List<ProductoDescuentoSalida>>
    obtenerPorProducto(@PathVariable Integer idProducto) {

        return ResponseEntity.ok(
                servicios.obtenerPorProducto(idProducto)
        );
    }

    @GetMapping("/producto/{idProducto}/vigentes")
    public ResponseEntity<List<ProductoDescuentoSalida>>
    obtenerVigentes(@PathVariable Integer idProducto) {

        return ResponseEntity.ok(
                servicios.obtenerVigentesPorProducto(idProducto)
        );
    }

    @PostMapping("/producto/{idProducto}")
    public ResponseEntity<ProductoDescuentoSalida> asignar(
            @PathVariable Integer idProducto,
            @Valid @RequestBody ProductoDescuentoGuardar dto,
            @AuthenticationPrincipal Usuario usuario) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicios.asignar(
                        idProducto,
                        dto.idDescuento(),
                        usuario.getIdUsuario()
                ));
    }

    @PatchMapping("/producto/{idProducto}/{idDescuento}/estado")
    public ResponseEntity<ProductoDescuentoSalida> cambiarEstadoAsignacion(
            @PathVariable Integer idProducto,
            @PathVariable Integer idDescuento,
            @Valid @RequestBody DescuentoEstado dto) {

        return ResponseEntity.ok(
                servicios.cambiarEstadoAsignacion(
                        idProducto,
                        idDescuento,
                        dto.activo()
                )
        );
    }
}