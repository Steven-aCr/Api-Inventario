
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioLogin {

    @NotBlank(message = "El correo o nombre de usuario es obligatorio")
    @Size(max = 255, message = "El identificador no puede superar 255 caracteres")
    private String identificador;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}
