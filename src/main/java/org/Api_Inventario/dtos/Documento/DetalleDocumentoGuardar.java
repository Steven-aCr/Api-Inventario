
package org.Api_Inventario.dtos.Documento;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.DecimalMax;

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
        @Digits(integer = 8, fraction = 2,
                message = "El precio admite hasta 8 enteros y 2 decimales.")
        BigDecimal precioUnitario,

        @DecimalMin(value = "0.0", message = "El descuento no puede ser negativo.")
        @Digits(integer = 8, fraction = 2,
                message = "El descuento admite hasta 8 enteros y 2 decimales.")
        BigDecimal montoDescuento,

        @DecimalMin(value = "0.0", message = "El impuesto no puede ser negativo.")
        @DecimalMax(value = "100.0", message = "El impuesto no puede superar el 100%.")
        @Digits(integer = 3, fraction = 2,
                message = "El impuesto admite hasta 3 enteros y 2 decimales.")
        BigDecimal porcentajeImpuesto,

        String notas

) {
}
