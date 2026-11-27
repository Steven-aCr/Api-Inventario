
package org.Api_Inventario.Servicios.Implementaciones;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Modelos.Cliente;
import org.Api_Inventario.Repositorios.IClienteRepositorio;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Repositorio.PersonaRepositorio;
import org.Api_Inventario.Servicios.Interfaces.IClienteServicios;
import org.Api_Inventario.dtos.Cliente.*;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ClienteServicios implements IClienteServicios {

    // Los clientes administran su estado mediante Person.
    // Person utiliza el tipo General.
    private static final int PERSONA_ACTIVA = 1;
    private static final int PERSONA_INACTIVA = 2;

    private final IClienteRepositorio clienteRepositorio;
    private final PersonaRepositorio personaRepositorio;

    public ClienteServicios(
            IClienteRepositorio clienteRepositorio,
            PersonaRepositorio personaRepositorio) {

        this.clienteRepositorio = clienteRepositorio;
        this.personaRepositorio = personaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClienteSalida> obtenerTodos(Integer estado, int page, int size) {

        validarFiltroEstado(estado);

        return clienteRepositorio.buscarTodos(estado, PaginacionUtil.crear(
                page, size, Sort.by(Sort.Direction.ASC, "persona.apellido")
                        .and(Sort.by(Sort.Direction.ASC, "persona.nombre"))
                        .and(Sort.by(Sort.Direction.ASC, "idCliente"))
        )).map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ClienteSalida> obtenerPorId(Integer id) {

        return clienteRepositorio.buscarPorId(id)
                .map(this::convertir);
    }

    @Override
    @Transactional
    public ClienteSalida guardar(ClienteGuardar dto) {

        validarPersona(dto.dui(), dto.telefono(), null);

        Persona persona = new Persona();

        persona.setNombre(dto.nombre().trim());
        persona.setApellido(dto.apellido().trim());
        persona.setDireccion(dto.direccion().trim());
        persona.setTelefono(dto.telefono().trim());
        persona.setDui(normalizar(dto.dui()));

        // Una persona sin cuenta también utiliza el estado General.
        persona.setIdEstado(PERSONA_ACTIVA);

        Persona guardada = personaRepositorio.save(persona);

        Cliente cliente = new Cliente();

        cliente.setIdPersona(guardada.getIdPersona());
        cliente.setPersona(guardada);

        Cliente clienteGuardado = clienteRepositorio.save(cliente);

        return convertir(clienteGuardado);
    }

    @Override
    @Transactional
    public ClienteSalida modificar(ClienteModificar dto) {

        Cliente cliente = clienteRepositorio
                .buscarPorId(dto.idCliente())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El cliente no existe."
                        )
                );

        Persona persona = cliente.getPersona();

        validarPersona(
                dto.dui(),
                dto.telefono(),
                persona.getIdPersona()
        );

        validarEstadoPersona(dto.idEstado());

        persona.setNombre(dto.nombre().trim());
        persona.setApellido(dto.apellido().trim());
        persona.setDireccion(dto.direccion().trim());
        persona.setTelefono(dto.telefono().trim());
        persona.setDui(normalizar(dto.dui()));
        persona.setIdEstado(dto.idEstado());

        personaRepositorio.save(persona);

        return convertir(cliente);
    }

    @Override
    @Transactional
    public void desactivar(Integer id) {

        Cliente cliente = clienteRepositorio
                .buscarPorId(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El cliente no existe."
                        )
                );

        // La desactivación se realiza sobre Person.
        cliente.getPersona().setIdEstado(PERSONA_INACTIVA);

        personaRepositorio.save(cliente.getPersona());
    }

    private void validarPersona(
            String dui,
            String telefono,
            Integer idExcluir) {

        int excluir = idExcluir == null ? 0 : idExcluir;

        String duiNormalizado = normalizar(dui);

        String telefonoNormalizado =
                telefono == null ? null : telefono.trim();

        if (duiNormalizado != null &&
                personaRepositorio.existsByDuiAndIdPersonaNot(
                        duiNormalizado,
                        excluir)) {

            throw new IllegalArgumentException(
                    "El DUI ya está registrado."
            );
        }

        if (telefonoNormalizado != null &&
                personaRepositorio.existsByTelefonoAndIdPersonaNot(
                        telefonoNormalizado,
                        excluir)) {

            throw new IllegalArgumentException(
                    "El número de teléfono ya está registrado."
            );
        }
    }

    private void validarFiltroEstado(Integer estado) {

        if (estado != null &&
                estado != PERSONA_ACTIVA &&
                estado != PERSONA_INACTIVA) {

            throw new IllegalArgumentException(
                    "El estado debe ser 1 (activo) o 2 (inactivo)."
            );
        }
    }

    private void validarEstadoPersona(Integer estado) {

        if (estado != PERSONA_ACTIVA &&
                estado != PERSONA_INACTIVA) {

            throw new IllegalArgumentException(
                    "El estado de la persona debe ser 1 (activo) o 2 (inactivo)."
            );
        }
    }

    private String normalizar(String valor) {

        return valor == null || valor.isBlank()
                ? null
                : valor.trim();
    }

    private ClienteSalida convertir(Cliente cliente) {

        Persona persona = cliente.getPersona();

        return new ClienteSalida(
                cliente.getIdCliente(),
                persona.getIdPersona(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getDireccion(),
                persona.getTelefono(),
                persona.getDui(),
                persona.getFechaCreacion(),
                persona.getIdEstado()
        );
    }
}
