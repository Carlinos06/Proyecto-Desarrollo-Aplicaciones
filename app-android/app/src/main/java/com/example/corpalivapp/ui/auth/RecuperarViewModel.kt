package com.example.corpalivapp.ui.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.local.UserPreferences
import com.example.corpalivapp.data.repository.AuthRepository
import com.example.corpalivapp.domain.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PasoRecuperacion { SOLICITAR, RESTABLECER, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.SOLICITAR,
    val email: String = "",
    val emailError: String? = null,
    val token: String = "",
    val tokenError: String? = null,
    val password: String = "",
    val passwordError: String? = null,
    val confirmar: String = "",
    val confirmarError: String? = null,
    val cargando: Boolean = false,
    val error: String? = null,
    val mensaje: String? = null,
    /** Solo llega con valor cuando el backend corre en modo demo (EXPOSE_RESET_TOKEN=true). */
    val tokenDemo: String? = null
)

/**
 * ViewModel del flujo de recuperacion de contraseña:
 * 1) POST /auth/forgot-password con el correo.
 * 2) POST /auth/reset-password con el token recibido y la nueva contraseña.
 */
class RecuperarViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: AuthRepository = AuthRepository(UserPreferences(application), application)
) : AndroidViewModel(application) {

    private val _estado = MutableStateFlow(RecuperarUiState())
    val estado: StateFlow<RecuperarUiState> = _estado.asStateFlow()

    fun onEmailChange(valor: String) = _estado.update {
        it.copy(
            email = valor,
            emailError = if (it.emailError != null) Validaciones.email(valor) else null,
            error = null
        )
    }

    fun onTokenChange(valor: String) = _estado.update {
        it.copy(token = valor.trim(), tokenError = null, error = null)
    }

    fun onPasswordChange(valor: String) = _estado.update {
        it.copy(
            password = valor,
            passwordError = if (it.passwordError != null) Validaciones.password(valor) else null,
            confirmarError = if (it.confirmarError != null) {
                Validaciones.confirmarPassword(valor, it.confirmar)
            } else null,
            error = null
        )
    }

    fun onConfirmarChange(valor: String) = _estado.update {
        it.copy(
            confirmar = valor,
            confirmarError = if (it.confirmarError != null) {
                Validaciones.confirmarPassword(it.password, valor)
            } else null,
            error = null
        )
    }

    fun solicitar() {
        val actual = _estado.value
        if (actual.cargando) return
        val emailError = Validaciones.email(actual.email)
        if (emailError != null) {
            _estado.update { it.copy(emailError = emailError) }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, mensaje = null) }
            repository.solicitarRecuperacion(actual.email)
                .onSuccess { respuesta ->
                    val token = respuesta.resetToken?.takeIf { it.isNotBlank() }
                    _estado.update {
                        it.copy(
                            paso = PasoRecuperacion.RESTABLECER,
                            cargando = false,
                            error = null,
                            tokenDemo = token,
                            token = token.orEmpty(),
                            mensaje = respuesta.message
                                ?: "Si el correo está registrado, recibirás un enlace o token de recuperación."
                        )
                    }
                }
                .onFailure { error ->
                    _estado.update {
                        it.copy(cargando = false, error = error.message ?: "No se pudo solicitar la recuperación.")
                    }
                }
        }
    }

    fun restablecer() {
        val actual = _estado.value
        if (actual.cargando) return
        val tokenError = if (actual.token.isBlank()) "El token de recuperación es obligatorio." else null
        val passwordError = Validaciones.password(actual.password)
        val confirmarError = Validaciones.confirmarPassword(actual.password, actual.confirmar)
        if (tokenError != null || passwordError != null || confirmarError != null) {
            _estado.update {
                it.copy(tokenError = tokenError, passwordError = passwordError, confirmarError = confirmarError)
            }
            return
        }
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null, mensaje = null) }
            repository.restablecerPassword(actual.token, actual.password)
                .onSuccess { mensaje ->
                    _estado.update {
                        it.copy(
                            paso = PasoRecuperacion.LISTO,
                            cargando = false,
                            error = null,
                            mensaje = mensaje,
                            password = "",
                            confirmar = "",
                            tokenDemo = null
                        )
                    }
                }
                .onFailure { error ->
                    // Token expirado, inválido o ya usado: se muestra el mensaje del backend.
                    _estado.update {
                        it.copy(cargando = false, error = error.message ?: "No se pudo restablecer la contraseña.")
                    }
                }
        }
    }

    fun volverASolicitar() {
        _estado.update {
            RecuperarUiState(email = it.email, error = null, mensaje = null)
        }
    }

    fun limpiar() {
        _estado.value = RecuperarUiState()
    }
}
