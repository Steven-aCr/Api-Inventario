package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.*;
import org.Api_Inventario.Seguridad.Modelos.Persona;

@Entity
@Table(name = "Client")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Cliente {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ClientId")
    private Integer idCliente;

    @Column(name = "PersonId", nullable = false, unique = true)
    private Integer idPersona;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PersonId", insertable = false, updatable = false)
    private Persona persona;
}
