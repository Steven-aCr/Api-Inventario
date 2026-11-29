package org.Api_Inventario.Servicios.Implementaciones;

import org.Api_Inventario.Modelos.Departamento;
import org.Api_Inventario.Repositorios.IDepartamentoRepositorio;
import org.Api_Inventario.Servicios.Interfaces.IDepartamentoServicios;
import org.Api_Inventario.dtos.Departamento.DepartamentoGuardar;
import org.Api_Inventario.dtos.Departamento.DepartamentoModificar;
import org.Api_Inventario.dtos.Departamento.DepartamentoSalida;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class DepartamentoServicios implements IDepartamentoServicios {

    private static final int ACTIVO = 1;
    private static final int INACTIVO = 2;

    private final IDepartamentoRepositorio departamentoRepositorio;

    public DepartamentoServicios(
            IDepartamentoRepositorio departamentoRepositorio) {
        this.departamentoRepositorio = departamentoRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartamentoSalida> obtenerTodos(int page, int size) {

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idDepartamento")
        );

        return departamentoRepositorio.findAll(pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<DepartamentoSalida> obtenerActivos(int page, int size) {

        Pageable pageable = PaginacionUtil.crear(
                page,
                size,
                Sort.by(Sort.Direction.ASC, "idDepartamento")
        );

        return departamentoRepositorio.findByIdEstado(ACTIVO, pageable)
                .map(this::convertirADto);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<DepartamentoSalida> obtenerPorId(Integer id) {

        return departamentoRepositorio.findById(id)
                .map(this::convertirADto);
    }

    @Override
    @Transactional
    public DepartamentoSalida guardar(DepartamentoGuardar dto) {

        String nombre = dto.nombre().trim();

        if (departamentoRepositorio.existsByNombreIgnoreCase(nombre)) {
            throw new IllegalArgumentException(
                    "Ya existe un departamento con ese nombre."
            );
        }

        Departamento departamento = new Departamento();
        departamento.setNombre(nombre);
        departamento.setDescripcion(normalizarDescripcion(dto.descripcion()));
        departamento.setIdEstado(ACTIVO);

        Departamento guardado = departamentoRepositorio.save(departamento);

        return convertirADto(guardado);
    }

    @Override
    @Transactional
    public DepartamentoSalida modificar(DepartamentoModificar dto) {

        validarEstado(dto.idEstado());

        Departamento departamento = departamentoRepositorio
                .findById(dto.idDepartamento())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El departamento no existe."
                        )
                );

        String nombre = dto.nombre().trim();

        if (departamentoRepositorio.existsByNombreIgnoreCaseAndIdDepartamentoNot(
                nombre,
                dto.idDepartamento())) {

            throw new IllegalArgumentException(
                    "Ya existe otro departamento con ese nombre."
            );
        }

        departamento.setNombre(nombre);
        departamento.setDescripcion(normalizarDescripcion(dto.descripcion()));
        departamento.setIdEstado(dto.idEstado());

        return convertirADto(departamentoRepositorio.save(departamento));
    }

    @Override
    @Transactional
    public void desactivar(Integer id) {

        Departamento departamento = departamentoRepositorio
                .findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "El departamento no existe."
                        )
                );

        // Desactivación lógica: no se elimina el registro.
        departamento.setIdEstado(INACTIVO);

        departamentoRepositorio.save(departamento);
    }

    private void validarEstado(Integer estado) {

        if (estado == null || (estado != ACTIVO && estado != INACTIVO)) {
            throw new IllegalArgumentException(
                    "El estado debe ser 1 (activo) o 2 (inactivo)."
            );
        }
    }

    private String normalizarDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            return null;
        }

        return descripcion.trim();
    }

    private DepartamentoSalida convertirADto(Departamento departamento) {

        return new DepartamentoSalida(
                departamento.getIdDepartamento(),
                departamento.getNombre(),
                departamento.getDescripcion(),
                departamento.getFechaCreacion(),
                departamento.getIdEstado()
        );
    }
}