
package org.Api_Inventario.Seguridad.dtos;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RolPermisoRespuesta {

    private Integer rolId;
    private String nombreRol;

    private Integer permisoId;
    private String nombrePermiso;
    private String descripcionPermiso;

    private LocalDateTime fechaAsignacion;
    private Integer asignadoPorUsuario;

    private Boolean activo;
    private Boolean permisoActivo;
    private Boolean accesoEfectivo;
}
