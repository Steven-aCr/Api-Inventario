
package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Document")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DocumentId")
    private Integer idDocumento;

    @Column(name = "DocTypeId", nullable = false)
    private Integer idTipoDocumento;

    @Column(name = "DocNumber", nullable = false, length = 50)
    private String numeroDocumento;

    @Column(name = "IssueDate", nullable = false)
    private LocalDateTime fechaEmision;

    @Column(name = "TotalAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Column(name = "PersonId", nullable = false)
    private Integer idPersona;

    @Column(name = "CreatedByUser", nullable = false)
    private Integer creadoPorUsuario;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;

    @PrePersist
    public void asignarFechaEmision() {
        if (fechaEmision == null) {
            fechaEmision = LocalDateTime.now();
        }
    }
}
