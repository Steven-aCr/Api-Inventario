
package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Documento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

import java.util.List;

@Repository
public interface IDocumentoRepositorio
        extends JpaRepository<Documento, Integer> {

    Page<Documento> findByIdTipoDocumentoIn(List<Integer> idsTipoDocumento, Pageable pageable);

    List<Documento> findByIdPersona(Integer idPersona);

    List<Documento> findByIdTipoDocumento(Integer idTipoDocumento);

    boolean existsByNumeroDocumento(String numeroDocumento);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT d FROM Documento d
    WHERE d.idDocumento = :idDocumento
    """)
    Optional<Documento> buscarPorIdConBloqueo(
            @Param("idDocumento") Integer idDocumento
    );
}
