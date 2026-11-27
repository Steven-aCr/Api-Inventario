package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.MovimientoCapaInventario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IMovimientoCapaInventarioRepositorios
        extends JpaRepository<MovimientoCapaInventario, Integer> {

    List<MovimientoCapaInventario>
    findByIdMovimientoInventario(Integer idMovimientoInventario);

    List<MovimientoCapaInventario>
    findByIdCapaInventario(Integer idCapaInventario);

    boolean existsByIdMovimientoInventarioAndIdCapaInventario(
            Integer idMovimientoInventario,
            Integer idCapaInventario
    );
}