package org.Api_Inventario.dtos.Descuento;

import jakarta.validation.constraints.NotNull;

public record DescuentoEstado(
        @NotNull(message = "El estado es obligatorio.")
        Boolean activo
) {
}