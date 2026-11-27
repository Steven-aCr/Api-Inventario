
package org.Api_Inventario.Seguridad.Modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.*;

import java.io.Serializable;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@Embeddable
public class RolPermissionId implements Serializable {

    @Column(name = "RolId")
    private Integer rolId;

    @Column(name = "PermissionId")
    private Integer permisoId;
}
