
package org.Api_Inventario.dtos.MovimientoInventario;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record MovimientoInventarioGuardar(

        @NotNull(message = "El tipo de movimiento es obligatorio.")
        @Positive(message = "El tipo de movimiento debe ser válido.")
        Integer idTipoMovimiento,

        @NotNull(message = "La cantidad es obligatoria.")
        @PositiveOrZero(message = "La cantidad no puede ser negativa.")
        Integer cantidad,

        @NotNull(message = "El costo unitario es obligatorio.")
        @DecimalMin(
                value = "0.0",
                inclusive = true,
                message = "El costo unitario no puede ser negativo."
        )
        BigDecimal costoUnitario,

        String notas,

        @NotNull(message = "El inventario es obligatorio.")
        @Positive(message = "El inventario indicado no es válido.")
        Integer idInventario

) {}
