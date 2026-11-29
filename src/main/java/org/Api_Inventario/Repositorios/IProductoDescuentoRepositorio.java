package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.ProductoDescuento;
import org.Api_Inventario.Modelos.ProductoDescuentoId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface IProductoDescuentoRepositorio
        extends JpaRepository<ProductoDescuento, ProductoDescuentoId> {

    List<ProductoDescuento> findByIdProductoOrderByFechaAsignacionDesc(
            Integer idProducto
    );

    List<ProductoDescuento> findByIdProductoAndActivoTrue(
            Integer idProducto
    );

    Optional<ProductoDescuento> findByIdProductoAndIdDescuento(
            Integer idProducto,
            Integer idDescuento
    );
}