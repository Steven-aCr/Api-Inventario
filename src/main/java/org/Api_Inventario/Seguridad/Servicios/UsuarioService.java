
package org.Api_Inventario.Seguridad.Servicios;

import org.Api_Inventario.Modelos.Cliente;
import org.Api_Inventario.Repositorios.IClienteRepositorio;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Modelos.Rol;
import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.Api_Inventario.Seguridad.Repositorio.PersonaRepositorio;
import org.Api_Inventario.Seguridad.Repositorio.UsuarioRepositorio;
import org.Api_Inventario.Seguridad.dtos.UsuarioLogin;
import org.Api_Inventario.Seguridad.dtos.UsuarioRegistro;
import org.Api_Inventario.Seguridad.dtos.UsuarioToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UsuarioService {

    private static final Integer ESTADO_PERSONA_ACTIVO = 1;
    private static final Integer ESTADO_USUARIO_ACTIVO = 3;

    @Autowired
    private UsuarioRepositorio userRepository;

    @Autowired
    private PersonaRepositorio personaRepositorio;

    @Autowired
    private IClienteRepositorio clienteRepositorio;

    @Autowired
    private RolService rolService;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;


    public UsuarioToken login(UsuarioLogin loginRequest) {

        String identificador = loginRequest.getIdentificador().trim();

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        identificador,
                        loginRequest.getPassword()
                )
        );

        Usuario usuario = userRepository.findByLoginIgnoreCase(identificador)
                .or(() -> userRepository.findByEmailIgnoreCase(identificador))
                .orElseThrow();

        return UsuarioToken.builder()
                .token(jwtService.getToken(usuario))
                .tipoToken("Bearer")
                .email(usuario.getEmail())
                .build();
    }

    @Transactional
    public UsuarioToken registro(UsuarioRegistro registroRequest) {

        String username = registroRequest.getUsername().trim();
        String email = registroRequest.getEmail().trim().toLowerCase();

        // Evitar duplicados y conflictos entre UserName y Email.
        if (userRepository.existeConflictoDeIdentificadores(username, email)) {
            throw new DataIntegrityViolationException(
                    "El nombre de usuario o el correo electrónico ya está registrado"
            );
        }

        // El registro público siempre utiliza el rol Cliente.
        Rol rol = rolService.obtenerRolCliente();

        // Crear los datos personales.
        Persona persona = Persona.builder()
                .nombre(registroRequest.getNombre().trim())
                .apellido(registroRequest.getApellido().trim())
                .direccion(registroRequest.getDireccion().trim())
                .dui(registroRequest.getDui())
                .telefono(registroRequest.getTelefono().trim())
                .fechaCreacion(LocalDateTime.now())
                .idEstado(ESTADO_PERSONA_ACTIVO)
                .build();

        Persona personaGuardada = personaRepositorio.save(persona);

        // Crear la ficha de cliente asociada a la persona.
        Cliente cliente = new Cliente();
        cliente.setIdPersona(personaGuardada.getIdPersona());
        clienteRepositorio.save(cliente);

        // Crear la cuenta del usuario.
        Usuario usuario = Usuario.builder()
                .login(username)
                .email(email)
                .clave(passwordEncoder.encode(registroRequest.getPassword()))
                .fechaCreacion(LocalDateTime.now())
                .rol(rol)
                .idPersona(personaGuardada.getIdPersona())
                .idEstado(ESTADO_USUARIO_ACTIVO)
                .build();

        Usuario usuarioGuardado = userRepository.save(usuario);

        return UsuarioToken.builder()
                .token(jwtService.getToken(usuarioGuardado))
                .tipoToken("Bearer")
                .email(usuarioGuardado.getEmail())
                .build();
    }
}
