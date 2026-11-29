
package org.Api_Inventario.dtos.Empleado;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EmpleadoSalida {

    private Integer idEmpleado;

    private String codigoEmpleado;

    private LocalDateTime fechaContratacion;

    private BigDecimal salario;

    private Integer idDepartamento;

    private String nombreDepartamento;

    private Integer idUsuario;

    private String nombreUsuario;

    private Integer idPersona;

    private String nombre;

    private String apellido;

    private String direccion;

    private String telefono;

    private String dui;

    private Integer idEstado;
}
