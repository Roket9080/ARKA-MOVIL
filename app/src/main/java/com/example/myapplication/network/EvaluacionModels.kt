package com.example.myapplication.network

import com.google.gson.annotations.SerializedName

data class EvaluacionRequest(

    val usuario: String,

    val profesional: String,

    val estado_afectivo: String,

    val nivel_riesgo: String,

    @SerializedName("necesidades_detectadas")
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

    @SerializedName("necesidades_detectadas")
    val necesidades: String?,

    val observaciones: String?,

    val recomendaciones: String?,

    @SerializedName("fecha_registro")
    val fecha: String

)