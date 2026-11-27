
package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Servicios.Interfaces.IInventarioServicios;
import org.Api_Inventario.dtos.Inventario.InventarioGuardar;
import org.Api_Inventario.dtos.Inventario.InventarioModificar;
import org.Api_Inventario.dtos.Inventario.InventarioSalida;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/inventario")
public class InventarioControlador {

    private final IInventarioServicios inventarioServicios;

    public InventarioControlador(
            IInventarioServicios inventarioServicios) {

        this.inventarioServicios = inventarioServicios;
    }

    @GetMapping
    public ResponseEntity<PaginaRespuesta<InventarioSalida>> obtenerTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<InventarioSalida> resultado =
                inventarioServicios.obtenerTodos(page, size);

        return ResponseEntity.ok(
                PaginaRespuesta.desde(resultado)
        );
    }

    @GetMapping("/producto/{idProducto}")
    public ResponseEntity<InventarioSalida> obtenerPorProducto(
            @PathVariable Integer idProducto) {

        return inventarioServicios
                .obtenerPorProducto(idProducto)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    @PostMapping
    public ResponseEntity<InventarioSalida> guardar(
            @Valid @RequestBody InventarioGuardar dto,
            @AuthenticationPrincipal Usuario usuario) {

        InventarioSalida respuesta =
                inventarioServicios.guardar(
                        dto,
                        usuario.getIdUsuario()
                );

        return new ResponseEntity<>(
                respuesta,
                HttpStatus.CREATED
        );
    }

    @PutMapping
    public ResponseEntity<InventarioSalida> modificar(
            @Valid @RequestBody InventarioModificar dto) {

        return ResponseEntity.ok(
                inventarioServicios.modificar(dto)
        );
    }
}
