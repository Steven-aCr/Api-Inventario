package org.Api_Inventario.dtos.Cliente;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClienteGuardar(
        @NotBlank(message = "El nombre es obligatorio.") @Size(min=2,max=50,message="El nombre debe tener entre 2 y 50 caracteres.") String nombre,
        @NotBlank(message = "El apellido es obligatorio.") @Size(min=2,max=50,message="El apellido debe tener entre 2 y 50 caracteres.") String apellido,
        @NotBlank(message = "La dirección es obligatoria.") @Size(max=255,message="La dirección no puede exceder 255 caracteres.") String direccion,
        @NotBlank(message = "El teléfono es obligatorio.") @Size(max=20,message="El teléfono no puede exceder 20 caracteres.") String telefono,
        @Pattern(regexp="^$|^\\d{8}-\\d$", message="El DUI debe tener el formato 12345678-9.") @Size(max=10) String dui
) {}
