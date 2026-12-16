package com.example.corpalivapp.data.remote.dto

data class DonacionRequest(
    val nombreDonante: String,
    val email: String,
    val rut: String,
    val monto: Long,
    val medioPago: String,
    val mensaje: String? = null,
    val aceptaTerminos: Boolean = true
)

data class DonacionResponse(
    val id: Long? = null,
    val userId: Long? = null,
    val estado: String? = null,
    val monto: Double? = null,
    val medioPago: String? = null,
    val fechaCreacion: String? = null
)
