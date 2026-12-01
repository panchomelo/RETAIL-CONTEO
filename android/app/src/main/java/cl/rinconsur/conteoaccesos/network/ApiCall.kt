package cl.rinconsur.conteoaccesos.network

import android.util.Log
import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

private const val DEFAULT_NETWORK_ERROR = "Sin conexión"

private fun parseErrorMessage(raw: String?): String {
    if (raw.isNullOrBlank()) return "Error del servidor"
    return runCatching {
        JsonParser().parse(raw).asJsonObject.get("message")?.asString
    }.getOrNull() ?: raw
}

private fun logHttpError(tag: String, response: Response<*>, raw: String?) {
    Log.e(tag, "HTTP ${response.code()} -> $raw")
}

private fun networkError(tag: String, e: Exception): ApiResult.NetworkError {
    Log.e(tag, "Error de red: ${e.javaClass.simpleName}: ${e.message}", e)
    return ApiResult.NetworkError(DEFAULT_NETWORK_ERROR)
}

/** Para endpoints que devuelven un cuerpo JSON. */
suspend fun <T> safeApiCall(
    tag: String,
    call: suspend () -> Response<T>
): ApiResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body != null) {
                ApiResult.Ok(body)
            } else {
                ApiResult.HttpError(response.code(), "Respuesta vacía del servidor")
            }
        } else {
            val raw = response.errorBody()?.string()
            logHttpError(tag, response, raw)
            ApiResult.HttpError(response.code(), parseErrorMessage(raw))
        }
    } catch (e: UnknownHostException) {
        networkError(tag, e)
    } catch (e: SocketTimeoutException) {
        networkError(tag, e)
    } catch (e: IOException) {
        networkError(tag, e)
    } catch (e: Exception) {
        networkError(tag, e)
    }
}

/** Para endpoints DELETE que responden 204 sin cuerpo. */
suspend fun safeDeleteCall(
    tag: String,
    call: suspend () -> Response<Unit>
): ApiResult<Unit> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            ApiResult.Ok(Unit)
        } else {
            val raw = response.errorBody()?.string()
            logHttpError(tag, response, raw)
            ApiResult.HttpError(response.code(), parseErrorMessage(raw))
        }
    } catch (e: UnknownHostException) {
        networkError(tag, e)
    } catch (e: SocketTimeoutException) {
        networkError(tag, e)
    } catch (e: IOException) {
        networkError(tag, e)
    } catch (e: Exception) {
        networkError(tag, e)
    }
}
