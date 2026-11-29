
package org.Api_Inventario.dtos.Empleado;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface EmpleadoFila {

    Integer getIdEmpleado();

    String getCodigoEmpleado();

    LocalDateTime getFechaContratacion();

    BigDecimal getSalario();

    Integer getIdDepartamento();

    String getNombreDepartamento();

    Integer getIdUsuario();

    String getNombreUsuario();

    Integer getIdPersona();

    String getNombre();

    String getApellido();

    String getDireccion();

    String getTelefono();

    String getDui();

    Integer getIdEstado();
}
