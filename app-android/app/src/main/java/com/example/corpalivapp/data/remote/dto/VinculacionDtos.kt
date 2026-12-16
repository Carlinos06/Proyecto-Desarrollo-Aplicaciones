package com.example.corpalivapp.data.remote.dto

data class TipoColaboracionDto(
    val id: Long? = null,
    val codigo: String? = null,
    val nombre: String? = null,
    val descripcion: String? = null
)

data class SolicitudRequest(
    val nombreContacto: String,
    val organizacion: String? = null,
    val email: String = "",
    val telefono: String? = null,
    val tipoColaboracionId: Long,
    val mensaje: String,
    val aceptaPrivacidad: Boolean = true
)

data class SolicitudResponse(
    val id: Long? = null,
    val userId: Long? = null,
    val nombreContacto: String? = null,
    val organizacion: String? = null,
    val email: String? = null,
    val telefono: String? = null,
    val tipoColaboracion: TipoColaboracionDto? = null,
    val programaId: Long? = null,
    val productoId: Long? = null,
    val mensaje: String? = null,
    val aceptaPrivacidad: Boolean? = null,
    val estado: String? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

/** Entrada del historial de cambios de estado de una solicitud. */
data class HistorialDto(
    val id: Long? = null,
    val estadoAnterior: String? = null,
    val estadoNuevo: String? = null,
    val observacion: String? = null,
    val usuarioGestorId: Long? = null,
    val usuarioGestorEmail: String? = null,
    val fechaCambio: String? = null
)

/** Estados permitidos por el backend (EstadoSolicitud). */
object EstadoSolicitud {
    const val RECIBIDA = "RECIBIDA"
    const val EN_REVISION = "EN_REVISION"
    const val CONTACTADO = "CONTACTADO"
    const val CONCRETADO = "CONCRETADO"
    const val DESCARTADO = "DESCARTADO"
    const val CANCELADA = "CANCELADA"

    val todos = listOf(RECIBIDA, EN_REVISION, CONTACTADO, CONCRETADO, DESCARTADO, CANCELADA)

    fun etiqueta(estado: String?): String = when (estado) {
        RECIBIDA -> "Recibida"
        EN_REVISION -> "En revisión"
        CONTACTADO -> "Contactado"
        CONCRETADO -> "Concretado"
        DESCARTADO -> "Descartado"
        CANCELADA -> "Cancelada"
        else -> estado ?: "Sin estado"
    }
}

data class EstadoRequest(
    val estado: String,
    val observacion: String? = null
)
