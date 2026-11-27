
package org.Api_Inventario.Seguridad.Modelos;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "RolPermission")
public class RolPermission {

    @EmbeddedId
    private RolPermissionId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("rolId")
    @JoinColumn(name = "RolId", nullable = false)
    private Rol rol;

    @ManyToOne(fetch = FetchType.EAGER)
    @MapsId("permisoId")
    @JoinColumn(name = "PermissionId", nullable = false)
    private Permission permiso;

    @Builder.Default
    @Column(name = "AssignedAt", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaAsignacion = LocalDateTime.now();

    @Column(name = "AssignedByUser", nullable = false)
    private Integer asignadoPorUsuario;

    @Builder.Default
    @Column(name = "IsActive", nullable = false)
    private Boolean activo = true;
}
