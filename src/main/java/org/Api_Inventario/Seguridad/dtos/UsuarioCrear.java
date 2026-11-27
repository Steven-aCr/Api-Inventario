
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioCrear {

    // Datos personales
    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 50, message = "El nombre no puede superar 50 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 50, message = "El apellido no puede superar 50 caracteres")
    private String apellido;

    @NotBlank(message = "La dirección es obligatoria")
    @Size(max = 255, message = "La dirección no puede superar 255 caracteres")
    private String direccion;

    @Size(max = 10, message = "El DUI no puede superar 10 caracteres")
    private String dui;

    @NotBlank(message = "El teléfono es obligatorio")
    @Size(max = 20, message = "El teléfono no puede superar 20 caracteres")
    private String telefono;

    // Datos de la cuenta
    @NotBlank(message = "El nombre de usuario es obligatorio")
    @Size(max = 50, message = "El nombre de usuario no puede superar 50 caracteres")
    private String username;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    @Size(max = 255, message = "El email no puede superar 255 caracteres")
    private String email;

    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min = 8, max = 255,
            message = "La contraseña debe tener entre 8 y 255 caracteres")
    private String password;

    @NotNull(message = "El rol es obligatorio")
    private Integer rolId;

    // Datos laborales: necesarios solamente para el rol Empleado
    @Size(max = 50, message = "El código de empleado no puede superar 50 caracteres")
    private String codigoEmpleado;

    private LocalDateTime fechaContratacion;

    @DecimalMin(value = "0.00", message = "El salario no puede ser negativo")
    private BigDecimal salario;

    // Puede ser null porque actualmente no hay departamentos registrados
    private Integer idDepartamento;
}
