package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Servicios.Interfaces.IMovimientoInventarioServicios;
import org.Api_Inventario.dtos.MovimientoInventario.MovimientoInventarioGuardar;
import org.Api_Inventario.dtos.MovimientoInventario.MovimientoInventarioSalida;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/movimientos-inventario")
public class MovimientoInventarioControlador {

    private final IMovimientoInventarioServicios movimientoServicios;

    public MovimientoInventarioControlador(
            IMovimientoInventarioServicios movimientoServicios) {

        this.movimientoServicios = movimientoServicios;
    }

    @GetMapping
    public ResponseEntity<PaginaRespuesta<MovimientoInventarioSalida>>
    obtenerTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<MovimientoInventarioSalida> resultado = movimientoServicios.obtenerTodos(page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MovimientoInventarioSalida>
    obtenerPorId(@PathVariable Integer id) {

        return movimientoServicios.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() ->
                        ResponseEntity.notFound().build()
                );
    }

    @GetMapping("/inventario/{idInventario}")
    public ResponseEntity<PaginaRespuesta<MovimientoInventarioSalida>>
    obtenerPorInventario(
            @PathVariable Integer idInventario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<MovimientoInventarioSalida> resultado = movimientoServicios
                .obtenerPorInventario(idInventario, page, size);
        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @PostMapping
    public ResponseEntity<MovimientoInventarioSalida> guardar(
            @Valid @RequestBody MovimientoInventarioGuardar dto,
            @AuthenticationPrincipal Usuario usuario) {

        MovimientoInventarioSalida respuesta =
                movimientoServicios.guardar(
                        dto,
                        usuario.getIdUsuario()
                );

        return new ResponseEntity<>(
                respuesta,
                HttpStatus.CREATED
        );
    }
}