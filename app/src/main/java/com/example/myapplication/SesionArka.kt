package com.example.myapplication

object SesionArka {

    var token: String? = null

    fun cerrarSesion() {
        token = null
    }
}