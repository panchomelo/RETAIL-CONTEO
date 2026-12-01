package cl.rinconsur.retail.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Equivalente a la entidad Room "registros".
 * Un ingreso corresponde a una persona; un grupo comparte grupoId y solo
 * la primera fila lleva esPrincipal = true.
 */
@Entity
@Table(name = "registros")
public class Registro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @NotNull(message = "El acceso es obligatorio")
    @Column(name = "acceso_id", nullable = false)
    private Integer accesoId;

    @NotNull(message = "La fecha y hora son obligatorias")
    @Column(name = "fecha_hora", nullable = false)
    private Long fechaHora;

    @NotBlank(message = "El tipo de ingreso es obligatorio")
    @Column(nullable = false, length = 50)
    private String tipo;

    @NotBlank(message = "El sexo es obligatorio")
    @Column(nullable = false, length = 30)
    private String sexo;

    @NotBlank(message = "El rango etario es obligatorio")
    @Column(name = "rango_etario", nullable = false, length = 30)
    private String rangoEtario;

    /** FK -> users.id. Puede ser null si el usuario fue eliminado. */
    @Column(name = "usuario_id")
    private Integer usuarioId;

    @NotBlank(message = "El nombre de quien creo el registro es obligatorio")
    @Column(name = "creado_por", nullable = false)
    private String creadoPor;

    @NotBlank(message = "El grupo es obligatorio")
    @Column(name = "grupo_id", nullable = false, length = 36)
    private String grupoId;

    @Column(name = "es_principal", nullable = false)
    private Boolean esPrincipal = false;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "acceso_id", insertable = false, updatable = false)
    private Acceso acceso;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", insertable = false, updatable = false)
    private User usuario;

    public Registro() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getAccesoId() {
        return accesoId;
    }

    public void setAccesoId(Integer accesoId) {
        this.accesoId = accesoId;
    }

    public Long getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(Long fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getRangoEtario() {
        return rangoEtario;
    }

    public void setRangoEtario(String rangoEtario) {
        this.rangoEtario = rangoEtario;
    }

    public Integer getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Integer usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getCreadoPor() {
        return creadoPor;
    }

    public void setCreadoPor(String creadoPor) {
        this.creadoPor = creadoPor;
    }

    public String getGrupoId() {
        return grupoId;
    }

    public void setGrupoId(String grupoId) {
        this.grupoId = grupoId;
    }

    public Boolean getEsPrincipal() {
        return esPrincipal;
    }

    public void setEsPrincipal(Boolean esPrincipal) {
        this.esPrincipal = esPrincipal;
    }

    public Acceso getAcceso() {
        return acceso;
    }

    public User getUsuario() {
        return usuario;
    }
}
