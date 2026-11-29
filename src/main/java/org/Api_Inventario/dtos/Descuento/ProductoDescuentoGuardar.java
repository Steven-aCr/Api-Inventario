package org.Api_Inventario.dtos.Descuento;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ProductoDescuentoGuardar(

        @NotNull(message = "El descuento es obligatorio.")
        @Positive(message = "El descuento seleccionado no es válido.")
        Integer idDescuento

) {
}