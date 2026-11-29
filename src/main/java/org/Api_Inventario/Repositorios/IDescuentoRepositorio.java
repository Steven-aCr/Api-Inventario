package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Descuento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IDescuentoRepositorio
        extends JpaRepository<Descuento, Integer> {
}