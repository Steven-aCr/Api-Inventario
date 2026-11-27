
package org.Api_Inventario.Seguridad.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioRespuesta {

    // Identificación de la cuenta
    private Integer usuarioId;
    private String username;
    private String email;
    private LocalDateTime fechaCreacion;

    // Datos personales
    private Integer personaId;
    private String nombre;
    private String apellido;
    private String direccion;
    private String telefono;
    private String dui;

    // Información del rol
    private Integer rolId;
    private String nombreRol;

    // Estado de la cuenta
    private Integer estadoId;
    private String nombreEstado;
    private Boolean activo;

    // Datos laborales, cuando corresponda
    private Integer empleadoId;
    private String codigoEmpleado;
    private LocalDateTime fechaContratacion;
    private BigDecimal salario;
    private Integer idDepartamento;
}
