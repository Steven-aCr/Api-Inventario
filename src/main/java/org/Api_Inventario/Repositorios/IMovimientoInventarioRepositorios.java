
package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.MovimientoInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IMovimientoInventarioRepositorios
        extends JpaRepository<MovimientoInventario, Integer> {

    Page<MovimientoInventario> findByIdInventario(
            Integer idInventario, Pageable pageable
    );

    List<MovimientoInventario> findByIdDetalleDocumentoIn(
            List<Integer> idsDetalles
    );

    List<MovimientoInventario>
    findByIdDetalleDocumentoInOrderByIdMovimientoInventarioAsc(
            List<Integer> idsDetalles
    );

    List<MovimientoInventario>
    findByIdMovimientoOriginalRevertidoIn(
            List<Integer> idsMovimientosOriginales
    );

    boolean existsByIdMovimientoOriginalRevertido(
            Integer idMovimientoOriginal
    );
}
