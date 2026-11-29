package org.Api_Inventario.dtos.Descuento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DescuentoSalida(
        Integer idDescuento,
        String nombre,
        BigDecimal porcentaje,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        LocalDateTime fechaCreacion,
        Integer idEstado
) {
}