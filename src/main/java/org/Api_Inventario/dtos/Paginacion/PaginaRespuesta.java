
package org.Api_Inventario.dtos.Paginacion;

import org.springframework.data.domain.Page;

import java.util.List;

public record PaginaRespuesta<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {

    public static <T> PaginaRespuesta<T> desde(Page<T> resultado) {
        return new PaginaRespuesta<>(
                resultado.getContent(),
                resultado.getNumber(),
                resultado.getSize(),
                resultado.getTotalElements(),
                resultado.getTotalPages(),
                resultado.isFirst(),
                resultado.isLast()
        );
    }
}
