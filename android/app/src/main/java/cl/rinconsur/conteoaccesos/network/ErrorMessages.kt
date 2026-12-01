package cl.rinconsur.conteoaccesos.network

/** Mensaje corto para acciones puntuales (guardar, eliminar, activar). */
fun ApiResult<*>.mensajeError(): String = when (this) {
    is ApiResult.HttpError -> message
    is ApiResult.NetworkError -> "Sin conexión, no se pudo conectar con el servidor"
    is ApiResult.Ok -> ""
}

/** Mensaje para pantallas que cargan una lista desde el backend. */
fun ApiResult<*>.mensajeLista(): String = when (this) {
    is ApiResult.HttpError -> "Sin conexión, no se pudo cargar la lista"
    is ApiResult.NetworkError -> "Sin conexión, no se pudo cargar la lista"
    is ApiResult.Ok -> ""
}
