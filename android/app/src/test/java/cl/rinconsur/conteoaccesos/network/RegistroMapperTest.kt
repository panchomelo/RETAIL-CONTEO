package cl.rinconsur.conteoaccesos.network

import cl.rinconsur.conteoaccesos.repository.models.Registro
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Unit test puro del mapeo entre la entidad local y el DTO que viaja al backend.
 * No usa Room, ni base de datos, ni red.
 */
class RegistroMapperTest {

    @Test
    fun `un ingreso nuevo conserva sus datos al mapearse`() {
        val original = Registro(
            id = 7,
            accesoId = 3,
            fechaHora = 1_700_000_000_000L,
            tipo = Registro.TIPO_TRANSITO,
            sexo = Registro.SEXO_MUJER,
            rangoEtario = "18-29",
            usuarioId = 5,
            creadoPor = "Ana Rojas",
            grupoId = "grupo-1",
            esPrincipal = true
        )

        val dto = original.toDto(id = null)

        assertNull(dto.id)
        assertEquals(original.accesoId, dto.accesoId)
        assertEquals(original.fechaHora, dto.fechaHora)
        assertEquals(original.tipo, dto.tipo)
        assertEquals(original.sexo, dto.sexo)
        assertEquals(original.rangoEtario, dto.rangoEtario)
        assertEquals(original.usuarioId, dto.usuarioId)
        assertEquals(original.creadoPor, dto.creadoPor)
        assertEquals(original.grupoId, dto.grupoId)
        assertEquals(original.esPrincipal, dto.esPrincipal)

        // Al volver del backend, la entidad recupera los mismos datos.
        assertEquals(original.copy(id = 0), dto.toRegistro())

        // Un ingreso sin usuario asociado conserva el null.
        val sinUsuario = original.copy(usuarioId = null)
        assertNull(sinUsuario.toDto(id = null).usuarioId)
    }
}
