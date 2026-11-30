package com.example.myapplication.network

import com.example.myapplication.model.Viaje
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

data class CambioEstadoRequest(
    val estado: String
)

data class TrasladoDto(
    val id: Long? = null,
    val nombrePasajero: String,
    val fecha: String,
    val hora: String,
    val direccionOrigen: String,
    val direccionDestino: String,
    val latitudOrigen: Double = 0.0,
    val longitudOrigen: Double = 0.0,
    val latitudDestino: Double = 0.0,
    val longitudDestino: Double = 0.0,
    val numeroVuelo: String? = null,
    val fotoRefUri: String? = null,
    val estado: String = "Pendiente"
)

interface ApiService {

    @GET("api/traslados")
    suspend fun obtenerTraslados(): List<TrasladoDto>

    @POST("api/traslados")
    suspend fun crearTraslado(@Body traslado: TrasladoDto): TrasladoDto

    @PUT("api/traslados/{id}")
    suspend fun actualizarTraslado(
        @Path("id") id: Long,
        @Body traslado: TrasladoDto
    ): Response<TrasladoDto>

    @PUT("api/traslados/{id}/estado")
    suspend fun actualizarEstadoTraslado(
        @Path("id") id: Long,
        @Query("estado") estado: String
    ): Response<TrasladoDto>

    @DELETE("api/traslados/{id}")
    suspend fun eliminarTraslado(@Path("id") id: Long): Response<Unit>


    @GET("api/traslados")
    suspend fun obtenerViajesConductor(): List<Viaje>

    @POST("api/traslados")
    suspend fun enviarSolicitud(@Body viaje: Viaje): Viaje

    @PUT("api/traslados/{id}/estado")
    suspend fun actualizarEstadoViaje(
        @Path("id") id: String,
        @Body request: CambioEstadoRequest
    ): Viaje
}