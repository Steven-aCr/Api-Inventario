
package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ITipoDocumentoRepositorio
        extends JpaRepository<TipoDocumento, Integer> {

    List<TipoDocumento> findByIdEstado(Integer idEstado);
}
