
package org.Api_Inventario.dtos.Documento;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.List;

public record DocumentoGuardar(

        @NotNull(message = "El tipo de documento es obligatorio.")
        @Positive(message = "El tipo de documento debe ser válido.")
        Integer idTipoDocumento,

        @NotBlank(message = "El número de documento es obligatorio.")
        String numeroDocumento,

        @NotNull(message = "El cliente o proveedor es obligatorio.")
        @Positive(message = "La persona debe ser válida.")
        Integer idPersona,

        @NotEmpty(message = "El documento debe contener al menos un producto.")
        List<@Valid DetalleDocumentoGuardar> detalles

) {
}
