package org.Api_Inventario.Repositorios;

import org.Api_Inventario.Modelos.Empleado;
import org.Api_Inventario.dtos.Empleado.EmpleadoFila;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IEmpleadoRepositorio
        extends JpaRepository<Empleado, Integer> {

    boolean existsByCodigoEmpleado(String codigoEmpleado);

    boolean existsByCodigoEmpleadoAndIdEmpleadoNot(
            String codigoEmpleado,
            Integer idEmpleado
    );

    boolean existsByIdPersona(Integer idPersona);

    boolean existsByIdUsuario(Integer idUsuario);

    boolean existsByIdUsuarioAndIdEmpleadoNot(
            Integer idUsuario,
            Integer idEmpleado
    );

    Optional<Empleado> findByIdPersona(Integer idPersona);

    Optional<Empleado> findByIdUsuario(Integer idUsuario);

    @Query(
            value = """
                    SELECT
                        e.idEmpleado AS idEmpleado,
                        e.codigoEmpleado AS codigoEmpleado,
                        e.fechaContratacion AS fechaContratacion,
                        e.salario AS salario,
                        e.idDepartamento AS idDepartamento,
                        d.nombre AS nombreDepartamento,
                        e.idUsuario AS idUsuario,
                        u.login AS nombreUsuario,
                        e.idPersona AS idPersona,
                        p.nombre AS nombre,
                        p.apellido AS apellido,
                        p.direccion AS direccion,
                        p.telefono AS telefono,
                        p.dui AS dui,
                        e.idEstado AS idEstado
                    FROM Empleado e
                    JOIN e.persona p
                    LEFT JOIN e.departamento d
                    LEFT JOIN e.usuario u
                    WHERE
                        (:estado IS NULL OR e.idEstado = :estado)
                        AND (
                            :departamentoId IS NULL
                            OR e.idDepartamento = :departamentoId
                        )
                        AND (
                            :busqueda IS NULL
                            OR LOWER(e.codigoEmpleado)
                                LIKE LOWER(CONCAT('%', :busqueda, '%'))
                            OR LOWER(p.nombre)
                                LIKE LOWER(CONCAT('%', :busqueda, '%'))
                            OR LOWER(p.apellido)
                                LIKE LOWER(CONCAT('%', :busqueda, '%'))
                            OR LOWER(
                                CONCAT(p.nombre, ' ', p.apellido)
                            ) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                        )
                    ORDER BY e.codigoEmpleado ASC, e.idEmpleado ASC
                    """,
            countQuery = """
                    SELECT COUNT(e)
                    FROM Empleado e
                    JOIN e.persona p
                    WHERE
                        (:estado IS NULL OR e.idEstado = :estado)
                        AND (
                            :departamentoId IS NULL
                            OR e.idDepartamento = :departamentoId
                        )
                        AND (
                            :busqueda IS NULL
                            OR LOWER(e.codigoEmpleado)
                                LIKE LOWER(CONCAT('%', :busqueda, '%'))
                            OR LOWER(p.nombre)
                                LIKE LOWER(CONCAT('%', :busqueda, '%'))
                            OR LOWER(p.apellido)
                                LIKE LOWER(CONCAT('%', :busqueda, '%'))
                            OR LOWER(
                                CONCAT(p.nombre, ' ', p.apellido)
                            ) LIKE LOWER(CONCAT('%', :busqueda, '%'))
                        )
                    """
    )
    Page<EmpleadoFila> buscarTodos(
            @Param("busqueda") String busqueda,
            @Param("estado") Integer estado,
            @Param("departamentoId") Integer departamentoId,
            Pageable pageable
    );

    @Query("""
            SELECT
                e.idEmpleado AS idEmpleado,
                e.codigoEmpleado AS codigoEmpleado,
                e.fechaContratacion AS fechaContratacion,
                e.salario AS salario,
                e.idDepartamento AS idDepartamento,
                d.nombre AS nombreDepartamento,
                e.idUsuario AS idUsuario,
                u.login AS nombreUsuario,
                e.idPersona AS idPersona,
                p.nombre AS nombre,
                p.apellido AS apellido,
                p.direccion AS direccion,
                p.telefono AS telefono,
                p.dui AS dui,
                e.idEstado AS idEstado
            FROM Empleado e
            JOIN e.persona p
            LEFT JOIN e.departamento d
            LEFT JOIN e.usuario u
            WHERE e.idEmpleado = :id
            """)
    Optional<EmpleadoFila> buscarPorId(@Param("id") Integer id);
}