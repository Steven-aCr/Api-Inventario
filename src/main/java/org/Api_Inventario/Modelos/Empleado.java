package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
}