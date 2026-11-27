
package org.Api_Inventario.dtos.Documento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record DocumentoSalida(

        Integer idDocumento,
        Integer idTipoDocumento,
        String numeroDocumento,
        LocalDateTime fechaEmision,
        BigDecimal montoTotal,
        Integer idPersona,
        Integer creadoPorUsuario,
        Integer idEstado,
        List<DetalleDocumentoSalida> detalles

) {
}
