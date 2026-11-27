
package org.Api_Inventario.Servicios.Interfaces;

import org.Api_Inventario.dtos.Categoria.CategoriaGuardar;
import org.Api_Inventario.dtos.Categoria.CategoriaModificar;
import org.Api_Inventario.dtos.Categoria.CategoriaSalida;
import org.springframework.data.domain.Page;

import java.util.Optional;

public interface ICategoriaServicios {

    Page<CategoriaSalida> obtenerTodas(int page, int size);

    Page<CategoriaSalida> obtenerActivas(int page, int size);

    Optional<CategoriaSalida> obtenerPorId(Integer id);

    CategoriaSalida guardar(CategoriaGuardar dto, Integer idUsuario);

    CategoriaSalida modificar(CategoriaModificar dto);

    void eliminar(Integer id);
}
