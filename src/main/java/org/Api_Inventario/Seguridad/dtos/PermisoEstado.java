
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermisoEstado {

    @NotNull(message = "Debe indicar si el permiso estará activo.")
    private Boolean activo;
}
