package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Discount")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Descuento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DiscountId")
    private Integer idDescuento;

    @Column(name = "Name", nullable = false, length = 100)
    private String nombre;

    @Column(name = "Percentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentaje;

    @Column(name = "StartDate", nullable = false)
    private LocalDateTime fechaInicio;

    @Column(name = "EndDate", nullable = false)
    private LocalDateTime fechaFin;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;

    @PrePersist
    public void asignarFechaCreacion() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}