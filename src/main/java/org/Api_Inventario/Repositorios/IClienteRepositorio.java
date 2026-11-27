package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IClienteRepositorio extends JpaRepository<Cliente, Integer> {
    boolean existsByIdPersona(Integer idPersona);

    @Query(value = "select c from Cliente c join fetch c.persona p where (:estado is null or p.idEstado = :estado)", countQuery = "select count(c) from Cliente c join c.persona p where (:estado is null or p.idEstado = :estado)")
    Page<Cliente> buscarTodos(@Param("estado") Integer estado, Pageable pageable);

    @Query("select c from Cliente c join fetch c.persona where c.idCliente = :id")
    Optional<Cliente> buscarPorId(@Param("id") Integer id);
}
