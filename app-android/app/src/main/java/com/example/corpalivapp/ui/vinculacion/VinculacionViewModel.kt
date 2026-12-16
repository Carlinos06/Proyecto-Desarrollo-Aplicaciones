package com.example.corpalivapp.ui.vinculacion

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.model.Roles
import com.example.corpalivapp.data.remote.TokenStore
import com.example.corpalivapp.data.remote.dto.PostDto
import com.example.corpalivapp.data.remote.dto.SolicitudRequest
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import com.example.corpalivapp.data.remote.dto.TipoColaboracionDto
import com.example.corpalivapp.data.repository.ExternalApiRepository
import com.example.corpalivapp.data.repository.VinculacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VinculacionUiState(
    val nombre: String = "",
    val email: String = "",
    val mensaje: String = "",
    val tipoId: Long? = null,
    val tipos: List<TipoColaboracionDto> = emptyList(),
    val misSolicitudes: List<SolicitudResponse> = emptyList(),
    val todasSolicitudes: List<SolicitudResponse> = emptyList(),
    val postsExternos: List<PostDto> = emptyList(),
    val rol: String = Roles.USER,
    val cargando: Boolean = false,
    val enviando: Boolean = false,
    val actualizando: Boolean = false,
    val error: String? = null,
    val exito: String? = null,
    // Edicion de estado (GESTOR / ADMIN)
    val solicitudEditando: SolicitudResponse? = null,
    val estadoNuevo: String = "",
    val observacion: String = "",
    // Confirmacion de eliminacion (ADMIN)
    val solicitudEliminando: SolicitudResponse? = null
) {
    val esGestor: Boolean get() = Roles.esGestor(rol)
    val esAdmin: Boolean get() = Roles.esAdmin(rol)
    val esAuditor: Boolean get() = Roles.esAuditor(rol)
    val esStaff: Boolean get() = Roles.esStaff(rol)
}

class VinculacionViewModel @JvmOverloads constructor(
    application: Application,
    private val repo: VinculacionRepository = VinculacionRepository(application),
    private val externalRepo: ExternalApiRepository = ExternalApiRepository(),
    private val rolProvider: () -> String = { TokenStore(application).getRol() }
) : AndroidViewModel(application) {

    private val _estado = MutableStateFlow(VinculacionUiState(rol = rolProvider()))
    val estado: StateFlow<VinculacionUiState> = _estado.asStateFlow()

    init {
        // El rol se vuelve a leer al abrir la pantalla para reflejar el usuario autenticado.
        _estado.update { it.copy(rol = rolProvider()) }
        cargar()
    }

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v) }
    fun onEmail(v: String) = _estado.update { it.copy(email = v) }
    fun onMensaje(v: String) = _estado.update { it.copy(mensaje = v) }
    fun onTipo(id: Long) = _estado.update { it.copy(tipoId = id) }
    fun limpiarMensaje() = _estado.update { it.copy(error = null, exito = null) }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            val rol = rolProvider()
            val tipos = repo.tipos().getOrElse { emptyList() }
            val solicitudes = repo.misSolicitudes().getOrElse { emptyList() }
            val posts = externalRepo.getPosts().getOrElse { emptyList() }
            var todas = emptyList<SolicitudResponse>()
            var errorTodas: String? = null
            if (Roles.esStaff(rol)) {
                repo.todasSolicitudes().onSuccess { todas = it }.onFailure { errorTodas = it.message }
            }
            _estado.update {
                it.copy(
                    cargando = false,
                    rol = rol,
                    tipos = tipos,
                    misSolicitudes = solicitudes,
                    todasSolicitudes = todas,
                    postsExternos = posts,
                    tipoId = it.tipoId ?: tipos.firstOrNull()?.id,
                    error = errorTodas ?: it.error
                )
            }
        }
    }

    fun enviar() {
        val s = _estado.value
        val tipoId = s.tipoId ?: return _estado.update { it.copy(error = "Selecciona un tipo de colaboración.") }
        if (s.nombre.isBlank() || s.email.isBlank() || s.mensaje.isBlank()) {
            return _estado.update { it.copy(error = "Completa nombre, email y mensaje.") }
        }
        viewModelScope.launch {
            _estado.update { it.copy(enviando = true, error = null, exito = null) }
            val result = repo.crear(
                SolicitudRequest(
                    nombreContacto = s.nombre.trim(),
                    email = s.email.trim(),
                    tipoColaboracionId = tipoId,
                    mensaje = s.mensaje.trim(),
                    aceptaPrivacidad = true
                )
            )
            result.onSuccess { resp ->
                _estado.update { state ->
                    state.copy(
                        enviando = false,
                        exito = "Solicitud enviada (ID ${resp.id}).",
                        mensaje = ""
                    )
                }
                cargar()
            }.onFailure { e ->
                _estado.update { it.copy(enviando = false, error = e.message ?: "Error al enviar solicitud.") }
            }
        }
    }

    // ------------------------------------------------------------------
    // Actualizar estado (PATCH /vinculaciones/solicitudes/{id}/estado)
    // Permitido a GESTOR y ADMIN; el backend rechaza con 403 a USER/AUDITOR.
    // ------------------------------------------------------------------

    fun abrirEdicion(solicitud: SolicitudResponse) {
        if (!Roles.esGestor(_estado.value.rol)) {
            _estado.update { it.copy(error = "No tienes permisos para cambiar el estado de solicitudes.") }
            return
        }
        _estado.update {
            it.copy(
                solicitudEditando = solicitud,
                estadoNuevo = "",
                observacion = "",
                error = null,
                exito = null
            )
        }
    }

    fun cerrarEdicion() = _estado.update {
        it.copy(solicitudEditando = null, estadoNuevo = "", observacion = "")
    }

    fun onEstadoNuevo(valor: String) = _estado.update { it.copy(estadoNuevo = valor, error = null) }

    fun onObservacion(valor: String) = _estado.update { it.copy(observacion = valor) }

    fun guardarEstado() {
        val s = _estado.value
        val solicitud = s.solicitudEditando ?: return
        val id = solicitud.id ?: return
        if (!Roles.esGestor(s.rol)) {
            _estado.update { it.copy(error = "No tienes permisos para cambiar el estado de solicitudes.") }
            return
        }
        if (s.estadoNuevo.isBlank()) {
            _estado.update { it.copy(error = "Selecciona el nuevo estado.") }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(actualizando = true, error = null, exito = null) }
            repo.cambiarEstado(id, s.estadoNuevo, s.observacion)
                .onSuccess { actualizada ->
                    _estado.update {
                        it.copy(
                            actualizando = false,
                            solicitudEditando = null,
                            estadoNuevo = "",
                            observacion = "",
                            exito = "Solicitud #${actualizada.id} actualizada a ${actualizada.estado}."
                        )
                    }
                    refrescarListas()
                }
                .onFailure { e ->
                    _estado.update {
                        it.copy(actualizando = false, error = e.message ?: "No se pudo actualizar la solicitud.")
                    }
                }
        }
    }

    // ------------------------------------------------------------------
    // Eliminar solicitud (DELETE /vinculaciones/solicitudes/{id})
    // Solo ADMIN, con confirmacion previa.
    // ------------------------------------------------------------------

    fun pedirEliminar(solicitud: SolicitudResponse) {
        if (!Roles.esAdmin(_estado.value.rol)) {
            _estado.update { it.copy(error = "Solo un administrador puede eliminar solicitudes.") }
            return
        }
        _estado.update { it.copy(solicitudEliminando = solicitud, error = null, exito = null) }
    }

    fun cancelarEliminar() = _estado.update { it.copy(solicitudEliminando = null) }

    fun confirmarEliminar() {
        val s = _estado.value
        val solicitud = s.solicitudEliminando ?: return
        val id = solicitud.id ?: return
        if (!Roles.esAdmin(s.rol)) {
            _estado.update {
                it.copy(solicitudEliminando = null, error = "Solo un administrador puede eliminar solicitudes.")
            }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(actualizando = true, error = null, exito = null) }
            repo.eliminar(id)
                .onSuccess {
                    _estado.update {
                        it.copy(
                            actualizando = false,
                            solicitudEliminando = null,
                            exito = "Solicitud #$id eliminada."
                        )
                    }
                    refrescarListas()
                }
                .onFailure { e ->
                    _estado.update {
                        it.copy(
                            actualizando = false,
                            solicitudEliminando = null,
                            error = e.message ?: "No se pudo eliminar la solicitud."
                        )
                    }
                }
        }
    }

    private suspend fun refrescarListas() {
        val rol = rolProvider()
        val mias = repo.misSolicitudes().getOrElse { _estado.value.misSolicitudes }
        val todas = if (Roles.esStaff(rol)) {
            repo.todasSolicitudes().getOrElse { _estado.value.todasSolicitudes }
        } else emptyList()
        _estado.update { it.copy(rol = rol, misSolicitudes = mias, todasSolicitudes = todas) }
    }
}
