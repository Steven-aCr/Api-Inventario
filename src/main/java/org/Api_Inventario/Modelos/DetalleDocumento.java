package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "DocumentDetail")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DetalleDocumento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DocDetailId")
    private Integer idDetalleDocumento;

    @Column(name = "DocumentId", nullable = false)
    private Integer idDocumento;

    @Column(name = "ProductId", nullable = false)
    private Integer idProducto;

    @Column(name = "DiscountId")
    private Integer idDescuento;

    @Column(name = "Quantity", nullable = false)
    private Integer cantidad;

    @Column(name = "UnitPrice", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "DiscountAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoDescuento;

    @Column(name = "DiscountPercentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeDescuento;

    @Column(name = "Subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "TaxPercentage", nullable = false, precision = 5, scale = 2)
    private BigDecimal porcentajeImpuesto;

    @Column(name = "TaxAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoImpuesto;

    @Column(name = "TotalAmount", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoTotal;

    @Column(name = "Notes", length = 255)
    private String notas;
}