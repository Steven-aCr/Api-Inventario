
package org.Api_Inventario.dtos.Documento;

import java.math.BigDecimal;

public record DetalleDocumentoSalida(
        Integer idDetalleDocumento,
        Integer idProducto,
        Integer cantidad,
        BigDecimal precioUnitario,
        Integer idDescuento,
        BigDecimal porcentajeDescuento,
        BigDecimal montoDescuento,
        BigDecimal subtotal,
        BigDecimal porcentajeImpuesto,
        BigDecimal montoImpuesto,
        BigDecimal montoTotal,
        String notas
) {
}
