package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Servicios.Interfaces.IDepartamentoServicios;
import org.Api_Inventario.dtos.Departamento.DepartamentoGuardar;
import org.Api_Inventario.dtos.Departamento.DepartamentoModificar;
import org.Api_Inventario.dtos.Departamento.DepartamentoSalida;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/departamentos")
public class DepartamentoControlador {

    private final IDepartamentoServicios departamentoServicios;

    public DepartamentoControlador(
            IDepartamentoServicios departamentoServicios) {
        this.departamentoServicios = departamentoServicios;
    }

    @GetMapping
    public ResponseEntity<PaginaRespuesta<DepartamentoSalida>> obtenerTodos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<DepartamentoSalida> resultado =
                departamentoServicios.obtenerTodos(page, size);

        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/activas")
    public ResponseEntity<PaginaRespuesta<DepartamentoSalida>> obtenerActivos(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<DepartamentoSalida> resultado =
                departamentoServicios.obtenerActivos(page, size);

        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartamentoSalida> obtenerPorId(
            @PathVariable Integer id) {

        return departamentoServicios.obtenerPorId(id)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<DepartamentoSalida> guardar(
            @Valid @RequestBody DepartamentoGuardar dto) {

        DepartamentoSalida respuesta =
                departamentoServicios.guardar(dto);

        return new ResponseEntity<>(respuesta, HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<DepartamentoSalida> modificar(
            @Valid @RequestBody DepartamentoModificar dto) {

        return ResponseEntity.ok(
                departamentoServicios.modificar(dto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactivar(
            @PathVariable Integer id) {

        departamentoServicios.desactivar(id);

        return ResponseEntity.noContent().build();
    }
}