package org.Api_Inventario.dtos.Proveedor;

import java.time.LocalDateTime;

public record ProveedorSalida(
        Integer idProveedor, Integer idPersona, String nombre, String apellido,
        String direccion, String telefono, String dui, LocalDateTime fechaCreacion,
        String nombreEmpresa, String nit, String nrc, String descripcion,
        Integer idEstado
) {}
