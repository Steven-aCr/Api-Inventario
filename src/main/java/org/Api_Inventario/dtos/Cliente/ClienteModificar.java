
package org.Api_Inventario.dtos.Cliente;

import jakarta.validation.constraints.*;

public record ClienteModificar(

        @NotNull(message = "El idCliente es obligatorio.")
        @Positive(message = "El idCliente debe ser mayor a 0.")
        Integer idCliente,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 2, max = 50)
        String nombre,

        @NotBlank(message = "El apellido es obligatorio.")
        @Size(min = 2, max = 50)
        String apellido,

        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 255)
        String direccion,

        @NotBlank(message = "El teléfono es obligatorio.")
        @Size(max = 20)
        String telefono,

        @Pattern(
                regexp = "^$|^\\d{8}-\\d$",
                message = "El DUI debe tener el formato 12345678-9."
        )
        @Size(max = 10)
        String dui,

        @NotNull(message = "El estado es obligatorio.")
        @Min(value = 1, message = "El estado mínimo es 1.")
        @Max(value = 2, message = "El estado máximo es 2.")
        Integer idEstado

) {
}
