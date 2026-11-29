package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Departamento.DepartamentoGuardar;
import org.Api_Inventario.dtos.Departamento.DepartamentoModificar;
import org.Api_Inventario.dtos.Departamento.DepartamentoSalida;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface IDepartamentoServicios {

    Page<DepartamentoSalida> obtenerTodos(int page, int size);

    Page<DepartamentoSalida> obtenerActivos(int page, int size);

    Optional<DepartamentoSalida> obtenerPorId(Integer id);

    DepartamentoSalida guardar(DepartamentoGuardar dto);

    DepartamentoSalida modificar(DepartamentoModificar dto);

    void desactivar(Integer id);
}