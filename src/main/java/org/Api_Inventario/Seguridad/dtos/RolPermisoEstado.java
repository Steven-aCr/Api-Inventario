
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolPermisoEstado {

    @NotNull(message = "El estado de la asignación es obligatorio")
    private Boolean activo;
}
