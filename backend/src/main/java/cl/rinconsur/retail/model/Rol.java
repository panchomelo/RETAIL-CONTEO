package cl.rinconsur.retail.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/** Rol del personal: Operador o Supervisor. */
@Entity
@Table(name = "roles")
public class Rol {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre del rol es obligatorio")
    @Column(name = "rol", nullable = false, unique = true)
    private String rol;

    public Rol() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }
}
