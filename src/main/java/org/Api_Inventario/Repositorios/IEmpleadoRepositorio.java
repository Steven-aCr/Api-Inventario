
package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Empleado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IEmpleadoRepositorio extends JpaRepository<Empleado, Integer> {

    boolean existsByCodigoEmpleado(String codigoEmpleado);

    boolean existsByCodigoEmpleadoAndIdEmpleadoNot(
            String codigoEmpleado,
            Integer idEmpleado
    );

    boolean existsByIdPersona(Integer idPersona);

    boolean existsByIdUsuario(Integer idUsuario);

    Optional<Empleado> findByIdPersona(Integer idPersona);

    Optional<Empleado> findByIdUsuario(Integer idUsuario);
}
