
package org.Api_Inventario.Seguridad.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RolRespuesta {

    private Integer rolId;
    private String nombre;
    private String descripcion;
}