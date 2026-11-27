
package org.Api_Inventario.Seguridad.dtos;

import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermisoRespuesta {

    private Integer permisoId;
    private String nombre;
    private String descripcion;
    private LocalDateTime fechaCreacion;
    private Boolean activo;
}
