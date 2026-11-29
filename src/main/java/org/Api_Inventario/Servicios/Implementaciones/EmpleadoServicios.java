
package org.Api_Inventario.Servicios.Implementaciones;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;

import org.Api_Inventario.Modelos.Empleado;
import org.Api_Inventario.Repositorios.IEmpleadoRepositorio;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Repositorio.PersonaRepositorio;
import org.Api_Inventario.Seguridad.Repositorio.UsuarioRepositorio;
import org.Api_Inventario.Servicios.Interfaces.IEmpleadoServicios;
import org.Api_Inventario.dtos.Empleado.*;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class EmpleadoServicios implements IEmpleadoServicios {

    private static final int ACTIVO = 1;
    private static final int INACTIVO = 2;

    private final IEmpleadoRepositorio empleadoRepositorio;
    private final PersonaRepositorio personaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final EntityManager entityManager;

    public EmpleadoServicios(
            IEmpleadoRepositorio empleadoRepositorio,
            PersonaRepositorio personaRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            EntityManager entityManager) {

        this.empleadoRepositorio = empleadoRepositorio;
        this.personaRepositorio = personaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.entityManager = entityManager;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpleadoSalida> obtenerTodos(
            String busqueda,
            Integer estado,
            Integer departamentoId,
            int page,
            int size) {

        validarEstadoFiltro(estado);

        if (departamentoId != null && departamentoId <= 0) {
            throw new IllegalArgumentException(
                    "El departamento seleccionado no es válido."
            );
        }

        return empleadoRepositorio.buscarTodos(
                normalizar(busqueda),
                estado,
                departamentoId,
                PaginacionUtil.crear(
                        page,
                        size,
                        Sort.unsorted()
                )
        ).map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<EmpleadoSalida> obtenerPorId(Integer id) {

        validarId(id);

        return empleadoRepositorio.buscarPorId(id)
                .map(this::convertir);
    }

    @Override
    @Transactional
    public EmpleadoSalida guardar(EmpleadoGuardar dto) {

        validarDatos(
                dto.codigoEmpleado(),
                dto.fechaContratacion(),
                dto.salario(),
                dto.idDepartamento(),
                dto.idUsuario(),
                null
        );

        validarPersona(dto.dui(), dto.telefono(), null);

        Persona persona = new Persona();

        persona.setNombre(dto.nombre().trim());
        persona.setApellido(dto.apellido().trim());
        persona.setDireccion(dto.direccion().trim());
        persona.setTelefono(dto.telefono().trim());
        persona.setDui(normalizar(dto.dui()));
        persona.setIdEstado(ACTIVO);

        Persona personaGuardada = personaRepositorio.save(persona);

        Empleado empleado = new Empleado();

        empleado.setCodigoEmpleado(dto.codigoEmpleado().trim());
        empleado.setFechaContratacion(
                dto.fechaContratacion().atStartOfDay()
        );
        empleado.setSalario(dto.salario());
        empleado.setIdDepartamento(dto.idDepartamento());
        empleado.setIdUsuario(dto.idUsuario());
        empleado.setIdPersona(personaGuardada.getIdPersona());
        empleado.setIdEstado(ACTIVO);

        Empleado empleadoGuardado = empleadoRepositorio.save(empleado);

        return empleadoRepositorio.buscarPorId(
                empleadoGuardado.getIdEmpleado()
        ).map(this::convertir).orElseThrow();
    }

    @Override
    @Transactional
    public EmpleadoSalida modificar(
            Integer id,
            EmpleadoModificar dto) {

        validarId(id);

        Empleado empleado = empleadoRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El empleado no existe."
                        )
                );

        validarDatos(
                dto.codigoEmpleado(),
                dto.fechaContratacion(),
                dto.salario(),
                dto.idDepartamento(),
                dto.idUsuario(),
                id
        );

        Persona persona = personaRepositorio.findById(
                empleado.getIdPersona()
        ).orElseThrow(() ->
                new EntityNotFoundException(
                        "No se encontró la persona asociada al empleado."
                )
        );

        validarPersona(
                dto.dui(),
                dto.telefono(),
                persona.getIdPersona()
        );

        persona.setNombre(dto.nombre().trim());
        persona.setApellido(dto.apellido().trim());
        persona.setDireccion(dto.direccion().trim());
        persona.setTelefono(dto.telefono().trim());
        persona.setDui(normalizar(dto.dui()));

        personaRepositorio.save(persona);

        empleado.setCodigoEmpleado(dto.codigoEmpleado().trim());
        empleado.setFechaContratacion(
                dto.fechaContratacion().atStartOfDay()
        );
        empleado.setSalario(dto.salario());
        empleado.setIdDepartamento(dto.idDepartamento());
        empleado.setIdUsuario(dto.idUsuario());

        empleadoRepositorio.save(empleado);

        return empleadoRepositorio.buscarPorId(id)
                .map(this::convertir)
                .orElseThrow();
    }

    @Override
    @Transactional
    public void cambiarEstado(Integer id, boolean activo) {

        validarId(id);

        Empleado empleado = empleadoRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El empleado no existe."
                        )
                );

        empleado.setIdEstado(activo ? ACTIVO : INACTIVO);

        empleadoRepositorio.save(empleado);
    }

    private void validarDatos(
            String codigo,
            LocalDate fecha,
            BigDecimal salario,
            Integer departamentoId,
            Integer usuarioId,
            Integer empleadoExcluir) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El código de empleado es obligatorio."
            );
        }

        String codigoNormalizado = codigo.trim();

        boolean codigoExiste = empleadoExcluir == null
                ? empleadoRepositorio.existsByCodigoEmpleado(
                codigoNormalizado
        )
                : empleadoRepositorio.existsByCodigoEmpleadoAndIdEmpleadoNot(
                codigoNormalizado,
                empleadoExcluir
        );

        if (codigoExiste) {
            throw new IllegalArgumentException(
                    "El código de empleado ya existe."
            );
        }

        if (fecha == null || fecha.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "La fecha de contratación no puede ser futura."
            );
        }

        if (salario == null ||
                salario.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "El salario debe ser mayor a $0.00."
            );
        }

        if (departamentoId != null) {

            if (departamentoId <= 0) {
                throw new IllegalArgumentException(
                        "El departamento seleccionado no es válido."
                );
            }

            Number cantidad = (Number) entityManager
                    .createNativeQuery("""
                        SELECT COUNT(*)
                        FROM Department
                        WHERE DepartmentId = :id
                          AND StatusId = 1
                    """)
                    .setParameter("id", departamentoId)
                    .getSingleResult();

            if (cantidad.longValue() == 0) {
                throw new IllegalArgumentException(
                        "El departamento no existe o está inactivo."
                );
            }
        }

        if (usuarioId != null) {

            if (usuarioId <= 0 ||
                    !usuarioRepositorio.existsById(usuarioId)) {

                throw new IllegalArgumentException(
                        "El usuario asociado no existe."
                );
            }

            boolean usuarioAsignado = empleadoExcluir == null
                    ? empleadoRepositorio.existsByIdUsuario(usuarioId)
                    : empleadoRepositorio.existsByIdUsuarioAndIdEmpleadoNot(
                    usuarioId,
                    empleadoExcluir
            );

            if (usuarioAsignado) {
                throw new IllegalArgumentException(
                        "El usuario ya está asociado a otro empleado."
                );
            }
        }
    }

    private void validarPersona(
            String dui,
            String telefono,
            Integer personaExcluir) {

        String duiNormalizado = normalizar(dui);
        String telefonoNormalizado = normalizar(telefono);

        if (duiNormalizado != null) {

            boolean existe = personaExcluir == null
                    ? personaRepositorio.existsByDui(duiNormalizado)
                    : personaRepositorio.existsByDuiAndIdPersonaNot(
                    duiNormalizado,
                    personaExcluir
            );

            if (existe) {
                throw new IllegalArgumentException(
                        "El DUI ya está registrado."
                );
            }
        }

        if (telefonoNormalizado != null) {

            boolean existe = personaExcluir == null
                    ? personaRepositorio.existsByTelefono(
                    telefonoNormalizado
            )
                    : personaRepositorio.existsByTelefonoAndIdPersonaNot(
                    telefonoNormalizado,
                    personaExcluir
            );

            if (existe) {
                throw new IllegalArgumentException(
                        "El número de teléfono ya está registrado."
                );
            }
        }
    }

    private void validarEstadoFiltro(Integer estado) {

        if (estado != null &&
                estado != ACTIVO &&
                estado != INACTIVO) {

            throw new IllegalArgumentException(
                    "El estado debe ser 1 (activo) o 2 (inactivo)."
            );
        }
    }

    private void validarId(Integer id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "El identificador del empleado no es válido."
            );
        }
    }

    private String normalizar(String valor) {

        return valor == null || valor.isBlank()
                ? null
                : valor.trim();
    }

    private EmpleadoSalida convertir(EmpleadoFila fila) {

        return new EmpleadoSalida(
                fila.getIdEmpleado(),
                fila.getCodigoEmpleado(),
                fila.getFechaContratacion(),
                fila.getSalario(),
                fila.getIdDepartamento(),
                fila.getNombreDepartamento(),
                fila.getIdUsuario(),
                fila.getNombreUsuario(),
                fila.getIdPersona(),
                fila.getNombre(),
                fila.getApellido(),
                fila.getDireccion(),
                fila.getTelefono(),
                fila.getDui(),
                fila.getIdEstado()
        );
    }
}
