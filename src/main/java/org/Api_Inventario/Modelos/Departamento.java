package org.Api_Inventario.Modelos;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "Department")
@Getter
@Setter
@NoArgsConstructor
public class Departamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DepartmentId")
    private Integer idDepartamento;

    @Column(name = "Name", nullable = false, length = 100)
    private String nombre;

    @Column(name = "Description", length = 255)
    private String descripcion;

    @Column(name = "CreatedAt", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "StatusId", nullable = false)
    private Integer idEstado;

    @PrePersist
    public void asignarFechaCreacion() {
        if (fechaCreacion == null) {
            fechaCreacion = LocalDateTime.now();
        }
    }
}