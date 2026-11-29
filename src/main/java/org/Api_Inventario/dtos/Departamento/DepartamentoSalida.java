package org.Api_Inventario.dtos.Departamento;

import java.io.Serializable;
import java.time.LocalDateTime;

public record DepartamentoSalida(

        Integer idDepartamento,
        String nombre,
        String descripcion,
        LocalDateTime fechaCreacion,
        Integer idEstado

) implements Serializable {
}