
package org.Api_Inventario.Seguridad.dtos;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UsuarioEstado {

    @NotNull(message = "Debe especificar si el usuario estará activo")
    private Boolean activo;
}
