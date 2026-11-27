
package org.Api_Inventario.Seguridad.Repositorio;

import org.Api_Inventario.Seguridad.Modelos.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepositorio extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByLogin(String username);

    Optional<Usuario> findByEmail(String email);

    Optional<Usuario> findByLoginIgnoreCase(String username);

    Optional<Usuario> findByEmailIgnoreCase(String email);

    boolean existsByLogin(String login);

    boolean existsByEmail(String email);

    boolean existsByLoginAndIdUsuarioNot(String login, Integer idUsuario);

    boolean existsByEmailAndIdUsuarioNot(String email, Integer idUsuario);

    @Query("""
        SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END
        FROM Usuario u
        WHERE LOWER(u.login) = LOWER(:username)
           OR LOWER(u.email) = LOWER(:username)
           OR LOWER(u.login) = LOWER(:email)
           OR LOWER(u.email) = LOWER(:email)
    """)
    boolean existeConflictoDeIdentificadores(
            @Param("username") String username,
            @Param("email") String email
    );

    @Query("""
        SELECT CASE WHEN COUNT(u) > 0 THEN TRUE ELSE FALSE END
        FROM Usuario u
        WHERE u.idUsuario <> :idUsuario
          AND (
                LOWER(u.login) = LOWER(:username)
             OR LOWER(u.email) = LOWER(:username)
             OR LOWER(u.login) = LOWER(:email)
             OR LOWER(u.email) = LOWER(:email)
          )
    """)
    boolean existeConflictoDeIdentificadoresExceptoUsuario(
            @Param("username") String username,
            @Param("email") String email,
            @Param("idUsuario") Integer idUsuario
    );
}
