package org.Api_Inventario.dtos.Paginacion;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Reglas comunes de paginación para los listados de la API. */
public final class PaginacionUtil {

    public static final int TAMANO_POR_DEFECTO = 10;
    public static final int TAMANO_MAXIMO = 100;

    private PaginacionUtil() {
    }

    public static Pageable crear(int page, int size, Sort sort) {
        if (page < 0) {
            throw new IllegalArgumentException("El parámetro page no puede ser negativo.");
        }
        if (size < 1 || size > TAMANO_MAXIMO) {
            throw new IllegalArgumentException("El parámetro size debe estar entre 1 y " + TAMANO_MAXIMO + ".");
        }
        return PageRequest.of(page, size, sort);
    }
}
