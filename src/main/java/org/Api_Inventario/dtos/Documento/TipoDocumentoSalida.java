
package org.Api_Inventario.dtos.Documento;

public record TipoDocumentoSalida(

        Integer idTipoDocumento,
        String nombre,
        String descripcion,
        Integer idEstado,
        Integer idTipoMovimientoPredeterminado

) {
}
