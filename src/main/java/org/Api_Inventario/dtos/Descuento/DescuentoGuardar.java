package org.Api_Inventario.dtos.Descuento;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DescuentoGuardar(

        @NotBlank(message = "El nombre del descuento es obligatorio.")
        @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
        String nombre,

        @NotNull(message = "El porcentaje es obligatorio.")
        @DecimalMin(value = "0.01", message = "El porcentaje debe ser mayor que cero.")
        @DecimalMax(value = "100.00", message = "El porcentaje no puede superar 100.")
        @Digits(integer = 3, fraction = 2)
        BigDecimal porcentaje,

        @NotNull(message = "La fecha de inicio es obligatoria.")
        LocalDateTime fechaInicio,

        @NotNull(message = "La fecha de finalización es obligatoria.")
        LocalDateTime fechaFin

) {
}