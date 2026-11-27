
package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "InventoryLayer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CapaInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "InventoryLayerId")
    private Integer idCapaInventario;

    @Column(name = "InventoryId", nullable = false)
    private Integer idInventario;

    @Column(name = "InitialQuantity", nullable = false)
    private Integer cantidadInicial;

    @Column(name = "RemainingQuantity", nullable = false)
    private Integer cantidadRestante;

    @Column(name = "UnitCost", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoUnitario;

    @Column(name = "CreatedAt", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "DocumentDetailId")
    private Integer idDetalleDocumento;

    @PrePersist
    public void asignarFechaCreacion() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}
