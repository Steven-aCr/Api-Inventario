
package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Producto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface IProductoRepositorios
        extends JpaRepository<Producto, Integer> {

    Page<Producto> findByIdCategoria(
            Integer idCategoria,
            Pageable pageable
    );

    boolean existsByCodigoBarras(String codigoBarras);

    boolean existsByCodigoBarrasAndIdProductoNot(
            String codigoBarras,
            Integer idProducto
    );
}
