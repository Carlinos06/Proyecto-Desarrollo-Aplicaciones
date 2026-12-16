package com.example.corpalivapp.data.model

/**
 * Datos del usuario que se muestran en la aplicación.
 * El rol proviene del backend (USER, GESTOR, AUDITOR o ADMIN).
 */
data class Usuario(
    val nombre: String,
    val email: String,
    val telefono: String = "",
    val fechaNacimiento: String = "", // Formato dd/MM/yyyy
    val notificaciones: Boolean = true,
    val rol: String = "USER"
)

/**
 * Representación interna de una cuenta guardada localmente.
 */
data class Cuenta(
    val usuario: Usuario,
    val passwordHash: String,
    val salt: String
)
