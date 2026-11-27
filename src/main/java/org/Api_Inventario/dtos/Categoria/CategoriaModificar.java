
package org.Api_Inventario.dtos.Categoria;

import jakarta.validation.constraints.*;

public record CategoriaModificar(

        @NotNull(message = "El idCategoria es obligatorio.")
        @Positive(message = "El idCategoria debe ser mayor a 0.")
        Integer idCategoria,

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(
                min = 3,
                max = 50,
                message = "El nombre debe tener entre 3 y 50 caracteres."
        )
        String nombre,

        @Size(
                max = 255,
                message = "La descripción no puede exceder los 255 caracteres."
        )
        String descripcion,

        @NotNull(message = "El idEstado es obligatorio.")
        @Min(value = 1, message = "El estado mínimo es 1.")
        @Max(value = 2, message = "El estado máximo es 2.")
        Integer idEstado

) {
}
