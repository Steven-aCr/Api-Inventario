
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PermisoActualizar {

    @NotBlank(message = "El nombre del permiso es obligatorio.")
    @Size(max = 100, message = "El nombre no puede superar 100 caracteres.")
    private String nombre;

    @Size(max = 200, message = "La descripción no puede superar 200 caracteres.")
    private String descripcion;
}
