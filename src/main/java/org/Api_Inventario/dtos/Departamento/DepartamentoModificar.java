package org.Api_Inventario.dtos.Departamento;

import jakarta.validation.constraints.*;

public record DepartamentoModificar(

        @NotNull(message = "El identificador del departamento es obligatorio.")
        @Positive(message = "El identificador debe ser mayor a 0.")
        Integer idDepartamento,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(
                min = 3,
                max = 100,
                message = "El nombre debe tener entre 3 y 100 caracteres."
        )
        String nombre,

        @Size(
                max = 255,
                message = "La descripción no puede exceder los 255 caracteres."
        )
        String descripcion,

        @NotNull(message = "El estado es obligatorio.")
        @Min(value = 1, message = "El estado mínimo es 1.")
        @Max(value = 2, message = "El estado máximo es 2.")
        Integer idEstado

) {
}