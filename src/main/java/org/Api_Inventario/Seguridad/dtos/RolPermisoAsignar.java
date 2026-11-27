
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RolPermisoAsignar {

    @NotNull(message = "El ID del permiso es obligatorio")
    private Integer permisoId;
}
