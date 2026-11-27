
package org.Api_Inventario.Repositorios;

import jakarta.persistence.LockModeType;
import org.Api_Inventario.Modelos.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IInventarioRepositorios
        extends JpaRepository<Inventario, Integer> {

    Optional<Inventario> findByIdProducto(Integer idProducto);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventario i WHERE i.idProducto = :idProducto")
    Optional<Inventario> buscarPorProductoConBloqueo(
            @Param("idProducto") Integer idProducto
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT i FROM Inventario i WHERE i.idInventario = :idInventario")
    Optional<Inventario> buscarPorIdConBloqueo(
            @Param("idInventario") Integer idInventario
    );
}
