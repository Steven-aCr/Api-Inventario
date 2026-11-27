package org.Api_Inventario.dtos.Paginacion;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PaginacionUtilTest {

    @Test
    void crearDebeConservarPaginaTamanoYOrden() {
        Pageable pageable = PaginacionUtil.crear(
                2,
                25,
                Sort.by(Sort.Direction.ASC, "id")
        );

        assertEquals(2, pageable.getPageNumber());
        assertEquals(25, pageable.getPageSize());
        assertEquals(Sort.Direction.ASC, pageable.getSort().getOrderFor("id").getDirection());
    }

    @Test
    void crearDebeRechazarPaginaNegativa() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PaginacionUtil.crear(
                        -1,
                        PaginacionUtil.TAMANO_POR_DEFECTO,
                        Sort.by("id")
                )
        );
    }

    @Test
    void crearDebeRechazarTamanoMenorQueUno() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PaginacionUtil.crear(0, 0, Sort.by("id"))
        );
    }

    @Test
    void crearDebeRechazarTamanoMayorQueElMaximo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> PaginacionUtil.crear(
                        0,
                        PaginacionUtil.TAMANO_MAXIMO + 1,
                        Sort.by("id")
                )
        );
    }
}
