package cl.rinconsur.conteoaccesos.repository

import cl.rinconsur.conteoaccesos.network.ApiService
import cl.rinconsur.conteoaccesos.network.dto.RegistroDto
import cl.rinconsur.conteoaccesos.network.toDto
import cl.rinconsur.conteoaccesos.repository.data.RegistroDao
import cl.rinconsur.conteoaccesos.repository.models.Registro
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.runBlocking
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response

/**
 * Unit test puro de la regla outbox: envía los pendientes y solo elimina
 * la fila local cuando el backend responde 2xx.
 */
class OutboxSyncTest {

    private val dao = mockk<RegistroDao>()
    private val api = mockk<ApiService>()

    private val registro = Registro(
        id = 1,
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

    @Test
    fun `envia y borra cuando la respuesta es exitosa`() = runBlocking {
        val enviado = slot<RegistroDto>()

        coEvery { dao.getAllOnce() } returns listOf(registro)
        coEvery { dao.delete(registro) } just Runs
        coEvery { api.crearRegistro(capture(enviado)) } returns
            Response.success(registro.toDto(id = 9))

        val resultado = BackendRepository(dao, api).sincronizarRegistros()

        assertEquals(BackendRepository.SyncResult(1, 1, 0), resultado)
        assertEquals(registro.accesoId, enviado.captured.accesoId)
        assertEquals(registro.grupoId, enviado.captured.grupoId)
        assertNull(enviado.captured.id)
        coVerify(exactly = 1) { dao.delete(registro) }
    }

    @Test
    fun `no borra cuando la respuesta es un error`() = runBlocking {
        coEvery { dao.getAllOnce() } returns listOf(registro)
        coEvery { api.crearRegistro(any()) } returns Response.error(
            409,
            """{"message":"Duplicado"}""".toResponseBody("application/json".toMediaType())
        )

        val resultado = BackendRepository(dao, api).sincronizarRegistros()

        assertEquals(BackendRepository.SyncResult(1, 0, 1), resultado)
        coVerify(exactly = 0) { dao.delete(any()) }
    }
}
