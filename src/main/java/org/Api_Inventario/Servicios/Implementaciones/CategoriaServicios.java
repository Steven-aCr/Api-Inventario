
package org.Api_Inventario.Servicios.Implementaciones;

import org.Api_Inventario.Modelos.Categoria;
import org.Api_Inventario.Repositorios.ICategoriaRepositorios;
import org.Api_Inventario.Servicios.Interfaces.ICategoriaServicios;
import org.Api_Inventario.dtos.Categoria.CategoriaGuardar;
import org.Api_Inventario.dtos.Categoria.CategoriaModificar;
import org.Api_Inventario.dtos.Categoria.CategoriaSalida;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class CategoriaServicios implements ICategoriaServicios {

    private static final int ACTIVO = 1;
    private static final int INACTIVO = 2;

    private final ICategoriaRepositorios categoriaRepositorio;

    public CategoriaServicios(
            ICategoriaRepositorios categoriaRepositorio) {

        this.categoriaRepositorio = categoriaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoriaSalida> obtenerTodas(int page, int size) {

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idCategoria")
        );

        return categoriaRepositorio.findAll(pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CategoriaSalida> obtenerActivas(int page, int size) {

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idCategoria")
        );

        return categoriaRepositorio.findByIdEstado(ACTIVO, pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CategoriaSalida> obtenerPorId(Integer id) {

        return categoriaRepositorio.findById(id)
                .map(this::convertirADto);
    }

    @Override
    @Transactional
    public CategoriaSalida guardar(
            CategoriaGuardar dto,
            Integer idUsuario) {

        if (categoriaRepositorio.existsByNombre(dto.nombre())) {

            throw new IllegalArgumentException(
                    "Ya existe una categoría con el mismo nombre."
            );
        }

        Categoria categoria = new Categoria();

        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());

        categoria.setIdEstado(ACTIVO);
        categoria.setCreadoPorUsuario(idUsuario);

        Categoria guardada = categoriaRepositorio.save(categoria);

        return convertirADto(guardada);
    }

    @Override
    @Transactional
    public CategoriaSalida modificar(CategoriaModificar dto) {

        validarEstado(dto.idEstado());

        Categoria categoria = categoriaRepositorio
                .findById(dto.idCategoria())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La categoría no existe."
                        )
                );

        if (categoriaRepositorio.existsByNombreAndIdCategoriaNot(
                dto.nombre(),
                dto.idCategoria())) {

            throw new IllegalArgumentException(
                    "Ya existe otra categoría con el mismo nombre."
            );
        }

        categoria.setNombre(dto.nombre());
        categoria.setDescripcion(dto.descripcion());

        categoria.setIdEstado(dto.idEstado());

        // No se modifica creadoPorUsuario.
        Categoria modificada = categoriaRepositorio.save(categoria);

        return convertirADto(modificada);
    }

    @Override
    @Transactional
    public void eliminar(Integer id) {

        Categoria categoria = categoriaRepositorio.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "La categoría no existe."
                        )
                );

        // Desactivación lógica: se conserva el registro.
        categoria.setIdEstado(INACTIVO);

        categoriaRepositorio.save(categoria);
    }

    private void validarEstado(Integer estado) {

        if (estado != ACTIVO && estado != INACTIVO) {

            throw new IllegalArgumentException(
                    "El estado de la categoría debe ser 1 (activo) o 2 (inactivo)."
            );
        }
    }

    private CategoriaSalida convertirADto(Categoria entidad) {

        return new CategoriaSalida(
                entidad.getIdCategoria(),
                entidad.getNombre(),
                entidad.getDescripcion(),
                entidad.getIdEstado(),
                entidad.getCreadoPorUsuario()
        );
    }
}
