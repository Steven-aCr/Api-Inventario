package org.Api_Inventario.dtos.Cliente;

import java.time.LocalDateTime;

public record ClienteSalida(
        Integer idCliente, Integer idPersona, String nombre, String apellido,
        String direccion, String telefono, String dui, LocalDateTime fechaCreacion,
        Integer idEstado
) {}
