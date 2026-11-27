
package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.DetalleDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IDetalleDocumentoRepositorio
        extends JpaRepository<DetalleDocumento, Integer> {

    List<DetalleDocumento> findByIdDocumento(Integer idDocumento);
}
