
package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "DocumentType")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TipoDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DocTypeId")
    private Integer idTipoDocumento;

    @Column(name = "Name", nullable = false, length = 100)
    private String nombre;

    @Column(name = "Description", length = 255)
    private String descripcion;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;

    @Column(name = "DefaultMovementTypeId")
    private Integer idTipoMovimientoPredeterminado;
}
