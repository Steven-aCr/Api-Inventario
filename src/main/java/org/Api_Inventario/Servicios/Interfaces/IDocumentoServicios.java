
package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Documento.DocumentoGuardar;
import org.Api_Inventario.dtos.Documento.DocumentoSalida;
import org.Api_Inventario.dtos.Documento.TipoDocumentoSalida;

import java.util.List;
import org.springframework.data.domain.Page;
import java.util.Optional;

public interface IDocumentoServicios {

    Page<DocumentoSalida> obtenerTodos(List<Integer> idsTipoDocumento, int page, int size);

    Optional<DocumentoSalida> obtenerPorId(Integer idDocumento);

    List<TipoDocumentoSalida> obtenerTiposDocumento();

    DocumentoSalida guardar(
            DocumentoGuardar dto,
            Integer idUsuario
    );

    DocumentoSalida anular(
            Integer idDocumento,
            Integer idUsuario
    );
}
