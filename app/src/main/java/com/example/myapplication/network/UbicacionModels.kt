package com.example.myapplication.network

data class UbicacionResponse(
    val id: Int,
    val paciente: String,
    val latitud: Double,
    val longitud: Double,
    val estado: String,
    val fecha: String
)

data class UbicacionRequest(
    val paciente: String,
    val latitud: Double,
    val longitud: Double,
    val estado: String
)

