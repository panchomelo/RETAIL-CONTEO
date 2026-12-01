package cl.rinconsur.conteoaccesos.network

import cl.rinconsur.conteoaccesos.network.dto.AccesoDto
import cl.rinconsur.conteoaccesos.network.dto.ActivoRequestDto
import cl.rinconsur.conteoaccesos.network.dto.LoginRequestDto
import cl.rinconsur.conteoaccesos.network.dto.LoginResponseDto
import cl.rinconsur.conteoaccesos.network.dto.RegistroDto
import cl.rinconsur.conteoaccesos.network.dto.RolDto
import cl.rinconsur.conteoaccesos.network.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // Registros (ingresos)
    @GET("api/registros")
    suspend fun getRegistros(): Response<List<RegistroDto>>

    @GET("api/registros/{id}")
    suspend fun getRegistro(@Path("id") id: Int): Response<RegistroDto>

    @POST("api/registros")
    suspend fun crearRegistro(@Body dto: RegistroDto): Response<RegistroDto>

    @PUT("api/registros/{id}")
    suspend fun actualizarRegistro(@Path("id") id: Int, @Body dto: RegistroDto): Response<RegistroDto>

    @DELETE("api/registros/{id}")
    suspend fun eliminarRegistro(@Path("id") id: Int): Response<Unit>

    // Usuarios
    @GET("api/users")
    suspend fun getUsers(): Response<List<UserDto>>

    @GET("api/users/{id}")
    suspend fun getUser(@Path("id") id: Int): Response<UserDto>

    @POST("api/users")
    suspend fun crearUsuario(@Body dto: UserDto): Response<UserDto>

    @PUT("api/users/{id}")
    suspend fun actualizarUsuario(@Path("id") id: Int, @Body dto: UserDto): Response<UserDto>

    @DELETE("api/users/{id}")
    suspend fun eliminarUsuario(@Path("id") id: Int): Response<Unit>

    @PATCH("api/users/{id}/activo")
    suspend fun cambiarActivo(@Path("id") id: Int, @Body dto: ActivoRequestDto): Response<UserDto>

    @POST("api/users/login")
    suspend fun login(@Body dto: LoginRequestDto): Response<LoginResponseDto>

    // Catálogos fijos
    @GET("api/roles")
    suspend fun getRoles(): Response<List<RolDto>>

    @GET("api/accesos")
    suspend fun getAccesos(): Response<List<AccesoDto>>
}
