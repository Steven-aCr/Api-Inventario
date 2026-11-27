package org.Api_Inventario.Seguridad.Modelos;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

@Getter
@Setter
@Builder
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(
        name = "Users",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "UserName"),
                @UniqueConstraint(columnNames = "Email"),
                @UniqueConstraint(columnNames = "PersonId")
        }
)
public class Usuario implements UserDetails {

    private static final Integer ESTADO_USUARIO_ACTIVO = 3;
    private static final Integer ESTADO_ROL_ACTIVO = 1;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserId")
    private Integer idUsuario;

    @Column(name = "UserName", nullable = false, length = 50)
    private String login;

    @Column(name = "Email", nullable = false, length = 255)
    private String email;

    @Column(name = "PasswordHash", nullable = false, length = 255)
    private String clave;

    @Column(name = "CreatedAt", nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "TempPasswordHash", length = 255)
    private String claveTemporal;

    @Column(name = "TempPasswordExpiry")
    private LocalDateTime expiracionClaveTemporal;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "RolId", nullable = false)
    private Rol rol;

    @Column(name = "PersonId", nullable = false)
    private Integer idPersona;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {

        List<GrantedAuthority> authorities = new ArrayList<>();

        if (rol != null && rol.getNombre() != null) {
            authorities.add(
                    new SimpleGrantedAuthority(
                            "ROLE_" + rol.getNombre()
                                    .trim()
                                    .toUpperCase(Locale.ROOT)
                    )
            );
        }

        if (rol != null && rol.getPermisosAsignados() != null) {

            rol.getPermisosAsignados().forEach(asignacion -> {

                if (Boolean.TRUE.equals(asignacion.getActivo())
                        && asignacion.getPermiso() != null
                        && Boolean.TRUE.equals(
                        asignacion.getPermiso().getActivo()
                )
                        && asignacion.getPermiso().getNombre() != null) {

                    authorities.add(
                            new SimpleGrantedAuthority(
                                    asignacion.getPermiso()
                                            .getNombre()
                                            .trim()
                                            .toUpperCase(Locale.ROOT)
                            )
                    );
                }
            });
        }

        return authorities;
    }

    @Override
    public String getPassword() {
        return clave;
    }

    @Override
    public String getUsername() {
        return login;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * La cuenta solo puede autenticarse si tanto el usuario como su rol
     * permanecen activos. El filtro JWT vuelve a cargar el usuario desde
     * la base de datos en cada solicitud, por lo que desactivar un rol
     * invalida también los tokens que ya se habían emitido.
     */
    @Override
    public boolean isEnabled() {
        return idEstado != null
                && ESTADO_USUARIO_ACTIVO.equals(idEstado)
                && rol != null
                && rol.getIdEstado() != null
                && ESTADO_ROL_ACTIVO.equals(rol.getIdEstado());
    }
}
