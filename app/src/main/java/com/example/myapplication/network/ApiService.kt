package com.example.myapplication.network

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("api/prueba/")
    fun probarConexion(): Call<RespuestaApi>

    @POST("api/ubicaciones/")
    fun enviarUbicacion(@Body ubicacion: UbicacionRequest): Call<UbicacionResponse>

    @POST("api/evaluaciones/")
    fun enviarEvaluacion(@Body evaluacion: EvaluacionRequest): Call<EvaluacionResponse>
}