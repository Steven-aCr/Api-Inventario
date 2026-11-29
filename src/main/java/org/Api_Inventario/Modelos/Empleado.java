package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.*;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Modelos.Usuario;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "Employee")
public class Empleado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EmployeeId")
    private Integer idEmpleado;

    @Column(name = "EmployeeCode", nullable = false, length = 50, unique = true)
    private String codigoEmpleado;

    @Column(name = "HireDate", nullable = false)
    private LocalDateTime fechaContratacion;

    @Column(name = "Salary", nullable = false, precision = 10, scale = 2)
    private BigDecimal salario;

    @Column(name = "DepartmentId")
    private Integer idDepartamento;

    @Column(name = "UserId")
    private Integer idUsuario;

    @Column(name = "PersonId", nullable = false, unique = true)
    private Integer idPersona;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;

    // Relaciones con otras entidades

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "PersonId",
            insertable = false,
            updatable = false
    )
    private Persona persona;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "DepartmentId",
            insertable = false,
            updatable = false
    )
    private Departamento departamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "UserId",
            insertable = false,
            updatable = false
    )
    private Usuario usuario;
}