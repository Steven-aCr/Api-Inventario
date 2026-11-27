package org.Api_Inventario.dtos.Proveedor;

import jakarta.validation.constraints.*;

public record ProveedorModificar(
        @NotNull @Positive Integer idProveedor,
        @NotBlank(message="El nombre es obligatorio.") @Size(min=2,max=50) String nombre,
        @NotBlank(message="El apellido es obligatorio.") @Size(min=2,max=50) String apellido,
        @NotBlank(message="La dirección es obligatoria.") @Size(max=255) String direccion,
        @NotBlank(message="El teléfono es obligatorio.") @Size(max=20) String telefono,
        @Pattern(regexp="^$|^\\d{8}-\\d$", message="El DUI debe tener el formato 12345678-9.") @Size(max=10) String dui,
        @NotBlank(message="El nombre de la empresa es obligatorio.") @Size(min=3,max=150) String nombreEmpresa,
        @NotBlank(message="El NIT es obligatorio.") @Pattern(regexp="^\\d{4}-\\d{6}-\\d{3}-\\d$", message="Formato NIT: 1234-567890-123-4.") String nit,
        @NotBlank(message="El NRC es obligatorio.") @Pattern(regexp="^\\d{1,8}-\\d$", message="Formato NRC: 12345678-9.") String nrc,
        @Size(max=255) String descripcion,
        @NotNull @Min(1) @Max(2) Integer idEstado
) {}
