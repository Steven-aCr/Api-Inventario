package org.Api_Inventario.Seguridad.Modelos;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UsuarioSeguridadTest {

    @Test
    void usuarioActivoConRolActivoDebeEstarHabilitado() {

        Rol rol = Rol.builder()
                .idEstado(1)
                .build();

        Usuario usuario = Usuario.builder()
                .idEstado(3)
                .rol(rol)
                .build();

        assertTrue(usuario.isEnabled());
    }

    @Test
    void usuarioInactivoNoDebeEstarHabilitado() {

        Rol rol = Rol.builder()
                .idEstado(1)
                .build();

        Usuario usuario = Usuario.builder()
                .idEstado(4)
                .rol(rol)
                .build();

        assertFalse(usuario.isEnabled());
    }

    @Test
    void usuarioConRolInactivoNoDebeEstarHabilitado() {

        Rol rol = Rol.builder()
                .idEstado(2)
                .build();

        Usuario usuario = Usuario.builder()
                .idEstado(3)
                .rol(rol)
                .build();

        assertFalse(usuario.isEnabled());
    }

    @Test
    void usuarioSinRolNoDebeEstarHabilitado() {

        Usuario usuario = Usuario.builder()
                .idEstado(3)
                .rol(null)
                .build();

        assertFalse(usuario.isEnabled());
    }
}
