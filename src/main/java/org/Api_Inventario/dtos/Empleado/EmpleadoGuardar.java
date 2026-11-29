
package org.Api_Inventario.dtos.Empleado;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record EmpleadoGuardar(

        @NotBlank(message = "El nombre es obligatorio.")
        @Size(min = 2, max = 50)
        String nombre,

        @NotBlank(message = "El apellido es obligatorio.")
        @Size(min = 2, max = 50)
        String apellido,

        @NotBlank(message = "La dirección es obligatoria.")
        @Size(max = 255)
        String direccion,

        @NotBlank(message = "El teléfono es obligatorio.")
        @Pattern(
                regexp = "^\\d{4}-\\d{4}$",
                message = "El teléfono debe tener el formato 1234-5678."
        )
        String telefono,

        @Pattern(
                regexp = "^$|^\\d{8}-\\d$",
                message = "El DUI debe tener el formato 12345678-9."
        )
        String dui,

        @NotBlank(message = "El código de empleado es obligatorio.")
        @Size(min = 3, max = 50)
        String codigoEmpleado,

        @NotNull(message = "La fecha de contratación es obligatoria.")
        @PastOrPresent(message = "La fecha de contratación no puede ser futura.")
        LocalDate fechaContratacion,

        @NotNull(message = "El salario es obligatorio.")
        @DecimalMin(
                value = "0.01",
                message = "El salario debe ser mayor que cero."
        )
        @Digits(integer = 8, fraction = 2)
        BigDecimal salario,

        Integer idDepartamento,

        Integer idUsuario
) {
}
