package cl.rinconsur.retail.model;

/** Respuesta del login: datos del usuario + nombre del rol. */
public record LoginResponse(
        Integer id,
        String name,
        String email,
        String profileImageUri,
        Integer rolId,
        Boolean activo,
        String rolNombre
) {
}
