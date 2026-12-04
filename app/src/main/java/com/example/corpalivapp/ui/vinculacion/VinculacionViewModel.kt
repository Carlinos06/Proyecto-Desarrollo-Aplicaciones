package com.example.corpalivapp.ui.vinculacion

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.remote.dto.SolicitudRequest
import com.example.corpalivapp.data.remote.dto.SolicitudResponse
import com.example.corpalivapp.data.remote.dto.TipoColaboracionDto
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
    val cargando: Boolean = false,
    val enviando: Boolean = false,
    val error: String? = null,
    val exito: String? = null
)

class VinculacionViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = VinculacionRepository(application)
    private val _estado = MutableStateFlow(VinculacionUiState())
    val estado: StateFlow<VinculacionUiState> = _estado.asStateFlow()

    init { cargar() }

    fun onNombre(v: String) = _estado.update { it.copy(nombre = v) }
    fun onEmail(v: String) = _estado.update { it.copy(email = v) }
    fun onMensaje(v: String) = _estado.update { it.copy(mensaje = v) }
    fun onTipo(id: Long) = _estado.update { it.copy(tipoId = id) }
    fun limpiarMensaje() = _estado.update { it.copy(error = null, exito = null) }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            val tipos = repo.tipos().getOrElse { emptyList() }
            val solicitudes = repo.misSolicitudes().getOrElse { emptyList() }
            _estado.update {
                it.copy(
                    cargando = false,
                    tipos = tipos,
                    misSolicitudes = solicitudes,
                    tipoId = it.tipoId ?: tipos.firstOrNull()?.id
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
                        exito = "Solicitud enviada correctamente (ID ${resp.id}).",
                        mensaje = ""
                    )
                }
                cargar()
            }.onFailure { e ->
                _estado.update { it.copy(enviando = false, error = e.message ?: "Error al enviar solicitud.") }
            }
        }
    }
}
