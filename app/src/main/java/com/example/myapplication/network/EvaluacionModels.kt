package com.example.myapplication.network

data class EvaluacionRequest(
    val usuario: String,
    val profesional: String,
    val estado_afectivo: String,
    val nivel_riesgo: String,
    val necesidades: String,
    val observaciones: String,
    val recomendaciones: String
)

data class EvaluacionResponse(
    val id: Int,
    val usuario: String,
    val profesional: String,
    val estado_afectivo: String,
    val nivel_riesgo: String,
    val necesidades: String?,
    val observaciones: String?,
    val recomendaciones: String?,
    val fecha: String
)