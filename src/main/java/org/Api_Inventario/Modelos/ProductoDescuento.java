package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "ProductDiscount")
@IdClass(ProductoDescuentoId.class)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ProductoDescuento {

    @Id
    @Column(name = "ProductId")
    private Integer idProducto;

    @Id
    @Column(name = "DiscountId")
    private Integer idDescuento;

    @Column(name = "AssignedAt", nullable = false)
    private LocalDateTime fechaAsignacion;

    @Column(name = "AssignedByUser", nullable = false)
    private Integer asignadoPorUsuario;

    @Column(name = "IsActive", nullable = false)
    private Boolean activo;

    @PrePersist
    public void asignarFecha() {
        if (fechaAsignacion == null) {
            fechaAsignacion = LocalDateTime.now();
        }

        if (activo == null) {
            activo = true;
        }
    }
}