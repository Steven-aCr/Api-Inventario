
package org.Api_Inventario.Servicios.Implementaciones;

import jakarta.persistence.EntityNotFoundException;
import org.Api_Inventario.Modelos.Proveedor;
import org.Api_Inventario.Repositorios.IProveedorRepositorio;
import org.Api_Inventario.Seguridad.Modelos.Persona;
import org.Api_Inventario.Seguridad.Repositorio.PersonaRepositorio;
import org.Api_Inventario.Servicios.Interfaces.IProveedorServicios;
import org.Api_Inventario.dtos.Proveedor.*;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.Api_Inventario.dtos.Paginacion.PaginacionUtil;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProveedorServicios implements IProveedorServicios {

    private static final int PROVEEDOR_ACTIVO = 1;
    private static final int PROVEEDOR_INACTIVO = 2;

    private static final int PERSONA_ACTIVA = 1;
    private static final int PERSONA_INACTIVA = 2;

    private final IProveedorRepositorio proveedorRepositorio;
    private final PersonaRepositorio personaRepositorio;

    public ProveedorServicios(
            IProveedorRepositorio proveedorRepositorio,
            PersonaRepositorio personaRepositorio) {

        this.proveedorRepositorio = proveedorRepositorio;
        this.personaRepositorio = personaRepositorio;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProveedorSalida> obtenerTodos(Integer estado, int page, int size) {

        validarFiltroEstado(estado);

        return proveedorRepositorio.buscarTodos(estado, PaginacionUtil.crear(
                page, size, Sort.by(Sort.Direction.ASC, "nombreEmpresa")
                        .and(Sort.by(Sort.Direction.ASC, "idProveedor"))
        )).map(this::convertir);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProveedorSalida> obtenerPorId(Integer id) {

        return proveedorRepositorio.buscarPorId(id)
                .map(this::convertir);
    }

    @Override
    @Transactional
    public ProveedorSalida guardar(ProveedorGuardar dto) {

        validarPersona(dto.dui(), dto.telefono(), null);
        validarNitNrc(dto.nit(), dto.nrc(), null);

        Persona persona = crearPersona(
                dto.nombre(),
                dto.apellido(),
                dto.direccion(),
                dto.telefono(),
                dto.dui()
        );

        Persona guardada = personaRepositorio.save(persona);

        Proveedor proveedor = new Proveedor();

        proveedor.setIdPersona(guardada.getIdPersona());
        proveedor.setPersona(guardada);

        proveedor.setNombreEmpresa(dto.nombreEmpresa().trim());
        proveedor.setNit(dto.nit().trim());
        proveedor.setNrc(dto.nrc().trim());
        proveedor.setDescripcion(normalizar(dto.descripcion()));

        proveedor.setIdEstado(PROVEEDOR_ACTIVO);

        return convertir(proveedorRepositorio.save(proveedor));
    }

    @Override
    @Transactional
    public ProveedorSalida modificar(ProveedorModificar dto) {

        Proveedor proveedor = proveedorRepositorio
                .buscarPorId(dto.idProveedor())
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El proveedor no existe."
                        )
                );

        validarEstadoProveedor(dto.idEstado());

        Persona persona = proveedor.getPersona();

        validarPersona(
                dto.dui(),
                dto.telefono(),
                persona.getIdPersona()
        );

        validarNitNrc(
                dto.nit(),
                dto.nrc(),
                proveedor.getIdProveedor()
        );

        persona.setNombre(dto.nombre().trim());
        persona.setApellido(dto.apellido().trim());
        persona.setDireccion(dto.direccion().trim());
        persona.setTelefono(dto.telefono().trim());
        persona.setDui(normalizar(dto.dui()));

        personaRepositorio.save(persona);

        proveedor.setNombreEmpresa(dto.nombreEmpresa().trim());
        proveedor.setNit(dto.nit().trim());
        proveedor.setNrc(dto.nrc().trim());
        proveedor.setDescripcion(normalizar(dto.descripcion()));

        // Se modifica solamente el estado propio del proveedor.
        proveedor.setIdEstado(dto.idEstado());

        return convertir(proveedorRepositorio.save(proveedor));
    }

    @Override
    @Transactional
    public void desactivar(Integer id) {

        Proveedor proveedor = proveedorRepositorio.findById(id)
                .orElseThrow(() ->
                        new EntityNotFoundException(
                                "El proveedor no existe."
                        )
                );

        // No se modifica automáticamente el estado de Person.
        proveedor.setIdEstado(PROVEEDOR_INACTIVO);

        proveedorRepositorio.save(proveedor);
    }

    private Persona crearPersona(
            String nombre,
            String apellido,
            String direccion,
            String telefono,
            String dui) {

        Persona persona = new Persona();

        persona.setNombre(nombre.trim());
        persona.setApellido(apellido.trim());
        persona.setDireccion(direccion.trim());
        persona.setTelefono(telefono.trim());
        persona.setDui(normalizar(dui));

        persona.setIdEstado(PERSONA_ACTIVA);

        return persona;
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

    private void validarNitNrc(
            String nit,
            String nrc,
            Integer idExcluir) {

        boolean nitExiste = idExcluir == null
                ? proveedorRepositorio.existsByNit(nit.trim())
                : proveedorRepositorio.existsByNitAndIdProveedorNot(
                nit.trim(),
                idExcluir
        );

        boolean nrcExiste = idExcluir == null
                ? proveedorRepositorio.existsByNrc(nrc.trim())
                : proveedorRepositorio.existsByNrcAndIdProveedorNot(
                nrc.trim(),
                idExcluir
        );

        if (nitExiste) {
            throw new IllegalArgumentException(
                    "El NIT ya está registrado."
            );
        }

        if (nrcExiste) {
            throw new IllegalArgumentException(
                    "El NRC ya está registrado."
            );
        }
    }

    private void validarFiltroEstado(Integer estado) {

        if (estado != null &&
                estado != PROVEEDOR_ACTIVO &&
                estado != PROVEEDOR_INACTIVO) {

            throw new IllegalArgumentException(
                    "El estado debe ser 1 (activo) o 2 (inactivo)."
            );
        }
    }

    private void validarEstadoProveedor(Integer estado) {

        if (estado != PROVEEDOR_ACTIVO &&
                estado != PROVEEDOR_INACTIVO) {

            throw new IllegalArgumentException(
                    "El estado del proveedor debe ser 1 o 2."
            );
        }
    }

    private String normalizar(String valor) {

        return valor == null || valor.isBlank()
                ? null
                : valor.trim();
    }

    private ProveedorSalida convertir(Proveedor proveedor) {

        Persona persona = proveedor.getPersona();

        return new ProveedorSalida(
                proveedor.getIdProveedor(),
                persona.getIdPersona(),
                persona.getNombre(),
                persona.getApellido(),
                persona.getDireccion(),
                persona.getTelefono(),
                persona.getDui(),
                persona.getFechaCreacion(),
                proveedor.getNombreEmpresa(),
                proveedor.getNit(),
                proveedor.getNrc(),
                proveedor.getDescripcion(),
                proveedor.getIdEstado()
        );
    }
}
