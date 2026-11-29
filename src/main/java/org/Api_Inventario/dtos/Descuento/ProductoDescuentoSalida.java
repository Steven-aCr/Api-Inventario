package org.Api_Inventario.dtos.Descuento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ProductoDescuentoSalida(
        Integer idProducto,
        Integer idDescuento,
        String nombre,
        BigDecimal porcentaje,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin,
        Integer idEstadoDescuento,
        Boolean activoAsignacion,
        LocalDateTime fechaAsignacion,
        Integer asignadoPorUsuario,
        Boolean vigente
) {
}