package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.CapaInventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface ICapaInventarioRepositorios
        extends JpaRepository<CapaInventario, Integer> {

    // Obtiene las capas disponibles más antiguas primero.
    // Bloquea las filas para evitar que dos operaciones
    // consuman simultáneamente las mismas existencias.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT c FROM CapaInventario c
    WHERE c.idInventario = :idInventario
      AND c.cantidadRestante > 0
    ORDER BY c.idCapaInventario ASC
    """)
    List<CapaInventario> buscarCapasDisponiblesConBloqueo(
            @Param("idInventario") Integer idInventario
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c FROM CapaInventario c
        WHERE c.idCapaInventario = :idCapa
        """)
    Optional<CapaInventario> buscarPorIdConBloqueo(
            @Param("idCapa") Integer idCapa
    );
}
