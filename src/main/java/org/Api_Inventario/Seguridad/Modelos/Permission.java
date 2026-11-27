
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
@Table(name = "Permission")
public class Permission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PermissionId")
    private Integer idPermiso;

    @Column(name = "Name", nullable = false, length = 100)
    private String nombre;

    @Column(name = "Description", length = 200)
    private String descripcion;

    @Builder.Default
    @Column(name = "CreatedAt", nullable = false,
            insertable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    @Builder.Default
    @Column(name = "IsActive", nullable = false)
    private Boolean activo = true;
}
