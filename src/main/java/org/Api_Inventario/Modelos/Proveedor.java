package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.*;
import org.Api_Inventario.Seguridad.Modelos.Persona;

@Entity
@Table(name = "Supplier")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Proveedor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SupplierId")
    private Integer idProveedor;

    @Column(name = "PersonId", nullable = false, unique = true)
    private Integer idPersona;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PersonId", insertable = false, updatable = false)
    private Persona persona;

    @Column(name = "CompanyName", nullable = false, length = 150)
    private String nombreEmpresa;

    @Column(name = "Nit", nullable = false, length = 17)
    private String nit;

    @Column(name = "Nrc", nullable = false, length = 10)
    private String nrc;

    @Column(name = "Description", length = 255)
    private String descripcion;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;
}
