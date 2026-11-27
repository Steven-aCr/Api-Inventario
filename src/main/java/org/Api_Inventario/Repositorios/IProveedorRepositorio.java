package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Proveedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface IProveedorRepositorio extends JpaRepository<Proveedor, Integer> {
    boolean existsByIdPersona(Integer idPersona);
    boolean existsByNit(String nit);
    boolean existsByNitAndIdProveedorNot(String nit, Integer idProveedor);
    boolean existsByNrc(String nrc);
    boolean existsByNrcAndIdProveedorNot(String nrc, Integer idProveedor);

    @Query(value = "select s from Proveedor s join fetch s.persona p where (:estado is null or s.idEstado = :estado)", countQuery = "select count(s) from Proveedor s join s.persona p where (:estado is null or s.idEstado = :estado)")
    Page<Proveedor> buscarTodos(@Param("estado") Integer estado, Pageable pageable);

    @Query("select s from Proveedor s join fetch s.persona where s.idProveedor = :id")
    Optional<Proveedor> buscarPorId(@Param("id") Integer id);

    Optional<Proveedor> findByIdPersona(Integer idPersona);
}
