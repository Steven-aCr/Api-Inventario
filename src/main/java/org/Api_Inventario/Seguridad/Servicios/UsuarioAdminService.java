
package org.Api_Inventario.Seguridad.Servicios;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Modelos.Cliente;
import org.Api_Inventario.Modelos.Empleado;
import org.Api_Inventario.Repositorios.IClienteRepositorio;
import org.Api_Inventario.Repositorios.IEmpleadoRepositorio;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Modelos.Rol;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Seguridad.Repositorio.PersonaRepositorio;
import org.Api_Inventario.Seguridad.Repositorio.UsuarioRepositorio;
import org.Api_Inventario.Seguridad.dtos.RolRespuesta;
import org.Api_Inventario.Seguridad.dtos.UsuarioActualizar;
import org.Api_Inventario.Seguridad.dtos.UsuarioCrear;
import org.Api_Inventario.Seguridad.dtos.UsuarioEstado;
import org.Api_Inventario.Seguridad.dtos.UsuarioRespuesta;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioAdminService {

    private static final Integer PERSONA_ACTIVA = 1;

    private static final Integer USUARIO_ACTIVO = 3;
    private static final Integer USUARIO_INACTIVO = 4;

    private static final Integer EMPLEADO_ACTIVO = 1;

    private static final String ROL_ADMINISTRADOR = "Administrador";
    private static final String ROL_CLIENTE = "Cliente";
    private static final String ROL_EMPLEADO = "Empleado";

    private final UsuarioRepositorio usuarioRepositorio;
    private final PersonaRepositorio personaRepositorio;
    private final IClienteRepositorio clienteRepositorio;
    private final IEmpleadoRepositorio empleadoRepositorio;
    private final RolService rolService;
    private final PasswordEncoder passwordEncoder;

    public UsuarioAdminService(
            UsuarioRepositorio usuarioRepositorio,
            PersonaRepositorio personaRepositorio,
            IClienteRepositorio clienteRepositorio,
            IEmpleadoRepositorio empleadoRepositorio,
            RolService rolService,
            PasswordEncoder passwordEncoder
    ) {
        this.usuarioRepositorio = usuarioRepositorio;
        this.personaRepositorio = personaRepositorio;
        this.clienteRepositorio = clienteRepositorio;
        this.empleadoRepositorio = empleadoRepositorio;
        this.rolService = rolService;
        this.passwordEncoder = passwordEncoder;
    }

    // =========================================================
    // LISTAR USUARIOS
    // =========================================================

    @Transactional(readOnly = true)
    public Page<UsuarioRespuesta> obtenerTodos(int page, int size) {

        return usuarioRepositorio.findAll(PaginacionUtil.crear(
                page, size, Sort.by(Sort.Direction.ASC, "idUsuario")
        )).map(this::convertir);
    }

    // =========================================================
    // CONSULTAR USUARIO POR ID
    // =========================================================

    @Transactional(readOnly = true)
    public UsuarioRespuesta obtenerPorId(Integer id) {

        Usuario usuario = obtenerUsuario(id);

        return convertir(usuario);
    }

    // =========================================================
    // CREAR USUARIO
    // =========================================================

    @Transactional
    public UsuarioRespuesta crear(UsuarioCrear dto) {

        String username = normalizarObligatorio(dto.getUsername());
        String email = normalizarObligatorio(dto.getEmail())
                .toLowerCase(Locale.ROOT);

        validarIdentificadores(username, email);

        Rol rol = rolService.obtenerPorId(dto.getRolId());

        validarRolPermitido(rol);

        validarDatosPersonales(
                dto.getDui(),
                dto.getTelefono(),
                null
        );

        boolean esEmpleado = esRol(rol, ROL_EMPLEADO);

        if (esEmpleado) {
            validarDatosEmpleado(
                    dto.getCodigoEmpleado(),
                    dto.getFechaContratacion(),
                    dto.getSalario()
            );

            if (empleadoRepositorio.existsByCodigoEmpleado(
                    dto.getCodigoEmpleado().trim()
            )) {
                throw new IllegalArgumentException(
                        "El código de empleado ya está registrado."
                );
            }
        }

        // Crear persona
        Persona persona = Persona.builder()
                .nombre(dto.getNombre().trim())
                .apellido(dto.getApellido().trim())
                .direccion(dto.getDireccion().trim())
                .telefono(dto.getTelefono().trim())
                .dui(normalizarOpcional(dto.getDui()))
                .idEstado(PERSONA_ACTIVA)
                .build();

        Persona personaGuardada = personaRepositorio.save(persona);

        // Crear cuenta
        Usuario usuario = Usuario.builder()
                .login(username)
                .email(email)
                .clave(passwordEncoder.encode(dto.getPassword()))
                .fechaCreacion(LocalDateTime.now())
                .rol(rol)
                .idPersona(personaGuardada.getIdPersona())
                .idEstado(USUARIO_ACTIVO)
                .build();

        Usuario usuarioGuardado = usuarioRepositorio.save(usuario);

        // Crear entidad relacionada según el rol
        if (esRol(rol, ROL_CLIENTE)) {

            Cliente cliente = new Cliente();
            cliente.setIdPersona(personaGuardada.getIdPersona());

            clienteRepositorio.save(cliente);

        } else if (esEmpleado) {

            Empleado empleado = Empleado.builder()
                    .codigoEmpleado(dto.getCodigoEmpleado().trim())
                    .fechaContratacion(dto.getFechaContratacion())
                    .salario(dto.getSalario())
                    .idDepartamento(dto.getIdDepartamento())
                    .idUsuario(usuarioGuardado.getIdUsuario())
                    .idPersona(personaGuardada.getIdPersona())
                    .idEstado(EMPLEADO_ACTIVO)
                    .build();

            empleadoRepositorio.save(empleado);
        }

        return convertir(usuarioGuardado);
    }

    // =========================================================
    // ACTUALIZAR USUARIO
    // =========================================================

    @Transactional
    public UsuarioRespuesta actualizar(Integer id, UsuarioActualizar dto) {

        Usuario usuario = obtenerUsuario(id);

        Persona persona = personaRepositorio.findById(usuario.getIdPersona())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se encontraron los datos personales del usuario."
                        )
                );

        Rol rolActual = usuario.getRol();

        Rol rolSolicitado = rolService.obtenerPorId(dto.getRolId());

        // No permitimos cambiar el rol mediante una actualización normal.
        if (!rolActual.getIdRol().equals(rolSolicitado.getIdRol())) {
            throw new IllegalArgumentException(
                    "No se permite cambiar el rol de una cuenta existente mediante esta operación."
            );
        }

        String username = normalizarObligatorio(dto.getUsername());
        String email = normalizarObligatorio(dto.getEmail())
                .toLowerCase(Locale.ROOT);

        validarIdentificadores(username, email, id);

        validarDatosPersonales(
                dto.getDui(),
                dto.getTelefono(),
                persona.getIdPersona()
        );

        boolean esEmpleado = esRol(rolActual, ROL_EMPLEADO);

        Empleado empleado = null;

        if (esEmpleado) {

            validarDatosEmpleado(
                    dto.getCodigoEmpleado(),
                    dto.getFechaContratacion(),
                    dto.getSalario()
            );

            empleado = empleadoRepositorio.findByIdUsuario(id)
                    .orElseThrow(() ->
                            new EntityNotFoundException(
                                    "No se encontró el registro laboral del empleado."
                            )
                    );

            String codigo = dto.getCodigoEmpleado().trim();

            if (empleadoRepositorio.existsByCodigoEmpleadoAndIdEmpleadoNot(
                    codigo,
                    empleado.getIdEmpleado()
            )) {
                throw new IllegalArgumentException(
                        "El código de empleado ya está registrado."
                );
            }
        }

        // Actualizar persona
        persona.setNombre(dto.getNombre().trim());
        persona.setApellido(dto.getApellido().trim());
        persona.setDireccion(dto.getDireccion().trim());
        persona.setTelefono(dto.getTelefono().trim());
        persona.setDui(normalizarOpcional(dto.getDui()));

        personaRepositorio.save(persona);

        // Actualizar cuenta
        usuario.setLogin(username);
        usuario.setEmail(email);

        Usuario usuarioActualizado = usuarioRepositorio.save(usuario);

        // Actualizar información laboral
        if (empleado != null) {

            empleado.setCodigoEmpleado(dto.getCodigoEmpleado().trim());
            empleado.setFechaContratacion(dto.getFechaContratacion());
            empleado.setSalario(dto.getSalario());
            empleado.setIdDepartamento(dto.getIdDepartamento());

            empleadoRepositorio.save(empleado);
        }

        return convertir(usuarioActualizado);
    }

    // =========================================================
    // CAMBIAR ESTADO DE LA CUENTA
    // =========================================================

    @Transactional
    public UsuarioRespuesta cambiarEstado(Integer id, UsuarioEstado dto) {

        Usuario usuario = obtenerUsuario(id);

        Integer nuevoEstado = Boolean.TRUE.equals(dto.getActivo())
                ? USUARIO_ACTIVO
                : USUARIO_INACTIVO;

        usuario.setIdEstado(nuevoEstado);

        Usuario actualizado = usuarioRepositorio.save(usuario);

        return convertir(actualizado);
    }

    // =========================================================
    // CONSULTAR ROLES
    // =========================================================

    @Transactional(readOnly = true)
    public List<RolRespuesta> obtenerRoles() {

        return rolService.obtenerRoles()
                .stream()
                .map(rol -> RolRespuesta.builder()
                        .rolId(rol.getIdRol())
                        .nombre(rol.getNombre())
                        .descripcion(rol.getDescripcion())
                        .build()
                )
                .toList();
    }

    // =========================================================
    // VALIDACIONES
    // =========================================================

    private Usuario obtenerUsuario(Integer id) {

        return usuarioRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No existe un usuario con el identificador " + id
                        )
                );
    }

    private void validarIdentificadores(String username, String email) {

        if (usuarioRepositorio.existeConflictoDeIdentificadores(
                username,
                email
        )) {
            throw new DataIntegrityViolationException(
                    "El nombre de usuario o el correo electrónico ya está registrado."
            );
        }
    }

    private void validarIdentificadores(
            String username,
            String email,
            Integer idUsuario
    ) {

        if (usuarioRepositorio.existeConflictoDeIdentificadoresExceptoUsuario(
                username,
                email,
                idUsuario
        )) {
            throw new DataIntegrityViolationException(
                    "El nombre de usuario o el correo electrónico ya está registrado."
            );
        }
    }

    private void validarDatosPersonales(
            String dui,
            String telefono,
            Integer idPersona
    ) {

        String duiNormalizado = normalizarOpcional(dui);
        String telefonoNormalizado = normalizarObligatorio(telefono);

        Integer excluir = idPersona == null ? 0 : idPersona;

        if (duiNormalizado != null &&
                personaRepositorio.existsByDuiAndIdPersonaNot(
                        duiNormalizado,
                        excluir
                )) {

            throw new DataIntegrityViolationException(
                    "El DUI ya está registrado."
            );
        }

        if (personaRepositorio.existsByTelefonoAndIdPersonaNot(
                telefonoNormalizado,
                excluir
        )) {
            throw new DataIntegrityViolationException(
                    "El número de teléfono ya está registrado."
            );
        }
    }

    private void validarDatosEmpleado(
            String codigo,
            LocalDateTime fechaContratacion,
            BigDecimal salario
    ) {

        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException(
                    "El código de empleado es obligatorio."
            );
        }

        if (codigo.trim().length() > 50) {
            throw new IllegalArgumentException(
                    "El código de empleado no puede superar 50 caracteres."
            );
        }

        if (fechaContratacion == null) {
            throw new IllegalArgumentException(
                    "La fecha de contratación es obligatoria para los empleados."
            );
        }

        if (salario == null || salario.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException(
                    "Debe proporcionar un salario válido para el empleado."
            );
        }
    }

    private void validarRolPermitido(Rol rol) {

        if (!esRol(rol, ROL_ADMINISTRADOR)
                && !esRol(rol, ROL_CLIENTE)
                && !esRol(rol, ROL_EMPLEADO)) {

            throw new IllegalArgumentException(
                    "El rol seleccionado no está permitido para las cuentas de usuario."
            );
        }
    }

    private boolean esRol(Rol rol, String nombre) {

        return rol.getNombre() != null
                && rol.getNombre().equalsIgnoreCase(nombre);
    }

    private String normalizarObligatorio(String valor) {

        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    "Hay un campo obligatorio vacío."
            );
        }

        return valor.trim();
    }

    private String normalizarOpcional(String valor) {

        return valor == null || valor.isBlank()
                ? null
                : valor.trim();
    }

    // =========================================================
    // CONVERSIÓN A DTO DE RESPUESTA
    // =========================================================

    private UsuarioRespuesta convertir(Usuario usuario) {

        Persona persona = personaRepositorio.findById(usuario.getIdPersona())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "No se encontraron los datos personales del usuario."
                        )
                );

        Integer estado = usuario.getIdEstado();

        UsuarioRespuesta.UsuarioRespuestaBuilder respuesta =
                UsuarioRespuesta.builder()
                        .usuarioId(usuario.getIdUsuario())
                        .username(usuario.getLogin())
                        .email(usuario.getEmail())
                        .fechaCreacion(usuario.getFechaCreacion())

                        .personaId(persona.getIdPersona())
                        .nombre(persona.getNombre())
                        .apellido(persona.getApellido())
                        .direccion(persona.getDireccion())
                        .telefono(persona.getTelefono())
                        .dui(persona.getDui())

                        .rolId(usuario.getRol().getIdRol())
                        .nombreRol(usuario.getRol().getNombre())

                        .estadoId(estado)
                        .nombreEstado(
                                estado != null && estado.equals(USUARIO_ACTIVO)
                                        ? "Activo"
                                        : "Inactivo"
                        )
                        .activo(
                                estado != null && estado.equals(USUARIO_ACTIVO)
                        );

        if (esRol(usuario.getRol(), ROL_EMPLEADO)) {

            empleadoRepositorio.findByIdUsuario(usuario.getIdUsuario())
                    .ifPresent(empleado -> {

                        respuesta.empleadoId(empleado.getIdEmpleado());
                        respuesta.codigoEmpleado(empleado.getCodigoEmpleado());
                        respuesta.fechaContratacion(empleado.getFechaContratacion());
                        respuesta.salario(empleado.getSalario());
                        respuesta.idDepartamento(empleado.getIdDepartamento());
                    });
        }

        return respuesta.build();
    }
}
