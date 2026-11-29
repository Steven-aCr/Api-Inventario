package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Departamento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IDepartamentoRepositorio
        extends JpaRepository<Departamento, Integer> {

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdDepartamentoNot(
            String nombre,
            Integer idDepartamento
    );

    Page<Departamento> findByIdEstado(
            Integer idEstado,
            Pageable pageable
    );
}