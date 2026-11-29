package org.Api_Inventario.dtos.Documento;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record DetalleDocumentoGuardar(

        @NotNull(message = "El producto es obligatorio.")
        @Positive(message = "El producto debe ser válido.")
        Integer idProducto,

        @NotNull(message = "La cantidad es obligatoria.")
        @Positive(message = "La cantidad debe ser mayor a cero.")
        Integer cantidad,

        @NotNull(message = "El precio unitario es obligatorio.")
        @DecimalMin(value = "0.0", message = "El precio no puede ser negativo.")
        @Digits(integer = 8, fraction = 2)
        BigDecimal precioUnitario,

        @Positive(message = "El descuento seleccionado no es válido.")
        Integer idDescuentoSeleccionado,

        @DecimalMin(value = "0.0", message = "El impuesto no puede ser negativo.")
        @DecimalMax(value = "100.0", message = "El impuesto no puede superar el 100%.")
        @Digits(integer = 3, fraction = 2)
        BigDecimal porcentajeImpuesto,

        String notas

) {
}