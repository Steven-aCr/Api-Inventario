
package org.Api_Inventario.Controladores;

import jakarta.validation.Valid;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Servicios.Interfaces.IDocumentoServicios;
import org.Api_Inventario.dtos.Documento.DocumentoGuardar;
import org.Api_Inventario.dtos.Documento.DocumentoSalida;
import org.Api_Inventario.dtos.Documento.TipoDocumentoSalida;
import org.Api_Inventario.dtos.Paginacion.PaginaRespuesta;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.data.domain.Page;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/documentos")
public class DocumentoControlador {

    private static final int ENTRADA = 1;
    private static final int SALIDA = 2;

    private final IDocumentoServicios documentoServicios;

    public DocumentoControlador(
            IDocumentoServicios documentoServicios) {

        this.documentoServicios = documentoServicios;
    }

    // =========================================================
    // CONSULTAR DOCUMENTOS
    // =========================================================

    @GetMapping
    public ResponseEntity<PaginaRespuesta<DocumentoSalida>> obtenerTodos(
            @AuthenticationPrincipal Usuario usuario,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Map<Integer, TipoDocumentoSalida> tipos = obtenerMapaTiposActivos();

        List<Integer> tiposPermitidos = tipos.values().stream()
                .filter(tipo -> tienePermiso(
                        usuario, obtenerPermiso(tipo, "CONSULTAR")))
                .map(TipoDocumentoSalida::idTipoDocumento)
                .toList();

        Page<DocumentoSalida> resultado = documentoServicios.obtenerTodos(
                tiposPermitidos, page, size);

        return ResponseEntity.ok(PaginaRespuesta.desde(resultado));
    }

    // =========================================================
    // CONSULTAR UN DOCUMENTO
    // =========================================================

    @GetMapping("/{id}")
    public ResponseEntity<DocumentoSalida> obtenerPorId(
            @PathVariable Integer id,
            @AuthenticationPrincipal Usuario usuario) {

        var documento = documentoServicios.obtenerPorId(id);

        if (documento.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DocumentoSalida resultado = documento.get();

        TipoDocumentoSalida tipo =
                obtenerMapaTiposActivos()
                        .get(resultado.idTipoDocumento());

        // No revelar documentos de tipos que el usuario no puede consultar.
        if (tipo == null
                || !tienePermiso(
                usuario,
                obtenerPermiso(tipo, "CONSULTAR")
        )) {

            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(resultado);
    }

    // =========================================================
    // CONSULTAR TIPOS DE DOCUMENTOS
    // =========================================================

    @GetMapping("/tipos")
    public ResponseEntity<List<TipoDocumentoSalida>>
    obtenerTiposDocumento(
            @AuthenticationPrincipal Usuario usuario) {

        List<TipoDocumentoSalida> tipos =
                documentoServicios.obtenerTiposDocumento()
                        .stream()
                        .filter(tipo ->
                                tienePermiso(
                                        usuario,
                                        obtenerPermiso(tipo, "CREAR")
                                )
                        )
                        .toList();

        return ResponseEntity.ok(tipos);
    }

    // =========================================================
    // REGISTRAR COMPRA O VENTA
    // =========================================================

    @PostMapping
    public ResponseEntity<DocumentoSalida> guardar(
            @Valid @RequestBody DocumentoGuardar dto,
            @AuthenticationPrincipal Usuario usuario) {

        TipoDocumentoSalida tipo =
                obtenerMapaTiposActivos()
                        .get(dto.idTipoDocumento());

        /*
         * Si el tipo existe y está activo, verificamos
         * el permiso correspondiente antes de registrar.
         *
         * Si no existe o está inactivo, el servicio conserva
         * sus validaciones originales.
         */
        if (tipo != null) {

            exigirPermiso(
                    usuario,
                    obtenerPermiso(tipo, "CREAR")
            );
        }

        DocumentoSalida respuesta =
                documentoServicios.guardar(
                        dto,
                        usuario.getIdUsuario()
                );

        return new ResponseEntity<>(
                respuesta,
                HttpStatus.CREATED
        );
    }

    // =========================================================
    // ANULAR DOCUMENTO
    // =========================================================

    @PatchMapping("/{id}/anular")
    public ResponseEntity<DocumentoSalida> anular(
            @PathVariable Integer id,
            @AuthenticationPrincipal Usuario usuario) {

        var documento = documentoServicios.obtenerPorId(id);

        if (documento.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        DocumentoSalida documentoEncontrado = documento.get();

        TipoDocumentoSalida tipo =
                obtenerMapaTiposActivos()
                        .get(documentoEncontrado.idTipoDocumento());

        if (tipo == null) {
            return ResponseEntity.notFound().build();
        }

        exigirPermiso(
                usuario,
                obtenerPermiso(tipo, "ANULAR")
        );

        DocumentoSalida respuesta =
                documentoServicios.anular(
                        id,
                        usuario.getIdUsuario()
                );

        return ResponseEntity.ok(respuesta);
    }

    // =========================================================
    // MÉTODOS AUXILIARES DE AUTORIZACIÓN
    // =========================================================

    private Map<Integer, TipoDocumentoSalida> obtenerMapaTiposActivos() {

        return documentoServicios.obtenerTiposDocumento()
                .stream()
                .collect(Collectors.toMap(
                        TipoDocumentoSalida::idTipoDocumento,
                        Function.identity()
                ));
    }

    private String obtenerPermiso(
            TipoDocumentoSalida tipo,
            String operacion) {

        Integer tipoMovimiento =
                tipo.idTipoMovimientoPredeterminado();

        if (tipoMovimiento == null) {
            throw new IllegalArgumentException(
                    "El tipo de documento no tiene un movimiento configurado."
            );
        }

        if (tipoMovimiento.equals(ENTRADA)) {
            return "COMPRA_" + operacion;
        }

        if (tipoMovimiento.equals(SALIDA)) {
            return "VENTA_" + operacion;
        }

        throw new IllegalArgumentException(
                "El tipo de movimiento del documento no es válido."
        );
    }

    private boolean tienePermiso(
            Usuario usuario,
            String permiso) {

        if (usuario == null || permiso == null) {
            return false;
        }

        return usuario.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .anyMatch(permiso::equals);
    }

    private void exigirPermiso(
            Usuario usuario,
            String permiso) {

        if (!tienePermiso(usuario, permiso)) {

            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "No tienes permiso para realizar esta operación. "
                            + "Permiso requerido: " + permiso
            );
        }
    }
}
