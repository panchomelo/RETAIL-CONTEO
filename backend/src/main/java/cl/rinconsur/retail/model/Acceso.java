package cl.rinconsur.retail.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

/** Acceso físico de la tienda (Acceso 1 a Acceso 4). */
@Entity
@Table(name = "accesos")
public class Acceso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotBlank(message = "El nombre del acceso es obligatorio")
    @Column(nullable = false)
    private String nombre;

    public Acceso() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}
