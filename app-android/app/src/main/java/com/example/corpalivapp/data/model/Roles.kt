package com.example.corpalivapp.data.model

/**
 * Roles de la plataforma (espejo de com.corpaliv.auth.model.Role).
 * - USER: usuario final.
 * - GESTOR: revisa todas las solicitudes y cambia su estado.
 * - AUDITOR (cuarto rol): solo lectura de solicitudes y donaciones.
 * - ADMIN: administracion total, incluida la eliminacion de solicitudes.
 */
object Roles {
    const val USER = "USER"
    const val GESTOR = "GESTOR"
    const val AUDITOR = "AUDITOR"
    const val ADMIN = "ADMIN"

    fun etiqueta(rol: String?): String = when (rol?.uppercase()) {
        GESTOR -> "Gestor de vinculación"
        AUDITOR -> "Auditor (solo lectura)"
        ADMIN -> "Administrador"
        else -> "Usuario"
    }

    fun esGestor(rol: String?): Boolean = rol.equals(GESTOR, ignoreCase = true) || esAdmin(rol)
    fun esAdmin(rol: String?): Boolean = rol.equals(ADMIN, ignoreCase = true)
    fun esAuditor(rol: String?): Boolean = rol.equals(AUDITOR, ignoreCase = true)
    fun esStaff(rol: String?): Boolean = esGestor(rol) || esAuditor(rol)
}
