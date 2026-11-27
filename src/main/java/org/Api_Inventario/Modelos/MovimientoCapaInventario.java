
package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "InventoryMovementLayer")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class MovimientoCapaInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "InventoryMovementLayerId")
    private Integer idMovimientoCapaInventario;

    @Column(name = "InventoryMovementId", nullable = false)
    private Integer idMovimientoInventario;

    @Column(name = "InventoryLayerId", nullable = false)
    private Integer idCapaInventario;

    @Column(name = "Quantity", nullable = false)
    private Integer cantidad;

    @Column(name = "UnitCost", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoUnitario;
}
