package com.example.myapplication.network

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Header

interface ApiService {

    // Prueba anterior de conexión

    @GET("api/prueba/")
    fun probarConexion(): Call<RespuestaApi>


    // Enviar ubicación del paciente

    @POST("api/ubicaciones/")
    fun enviarUbicacion(
        @Body ubicacion: UbicacionRequest
    ): Call<UbicacionResponse>


    // Consultar todas las evaluaciones

    @GET("api/evaluaciones/")
    fun obtenerEvaluaciones(
        @Header("Authorization") token: String
    ): Call<List<EvaluacionResponse>>


    // Registrar evaluación

    @POST("api/evaluaciones/")
    fun enviarEvaluacion(
        @Body evaluacion: EvaluacionRequest,
        @Header("Authorization") token: String
    ): Call<EvaluacionResponse>


    // Iniciar sesión

    @POST("api/token/")
    fun iniciarSesion(
        @Body credenciales: LoginRequest
    ): Call<TokenResponse>

}