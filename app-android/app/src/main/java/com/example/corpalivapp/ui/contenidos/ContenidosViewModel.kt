package com.example.corpalivapp.ui.contenidos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.corpalivapp.data.remote.dto.HistoriaDto
import com.example.corpalivapp.data.remote.dto.IndicadorDto
import com.example.corpalivapp.data.remote.dto.ProductoDto
import com.example.corpalivapp.data.remote.dto.ProgramaDto
import com.example.corpalivapp.data.repository.ContenidoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Estado de los contenidos publicos cargados desde ms-contenidos.
 * Expone explicitamente los tres estados de la tarjeta:
 * - cargando: peticion en curso.
 * - error: el backend no responde o devuelve error (se puede reintentar).
 * - vacio: el backend respondio OK pero no hay elementos publicados.
 */
data class ContenidosUiState(
    val cargando: Boolean = true,
    val error: String? = null,
    val programas: List<ProgramaDto> = emptyList(),
    val historias: List<HistoriaDto> = emptyList(),
    val indicadores: List<IndicadorDto> = emptyList(),
    val productos: List<ProductoDto> = emptyList()
) {
    val vacio: Boolean
        get() = !cargando && error == null && programas.isEmpty() && historias.isEmpty() &&
                indicadores.isEmpty() && productos.isEmpty()
}

class ContenidosViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ContenidoRepository = ContenidoRepository(application)
) : AndroidViewModel(application) {

    private val _estado = MutableStateFlow(ContenidosUiState())
    val estado: StateFlow<ContenidosUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            repository.inicio()
                .onSuccess { inicio ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            error = null,
                            programas = inicio.programas,
                            historias = inicio.historias,
                            indicadores = inicio.indicadores,
                            productos = inicio.productos
                        )
                    }
                }
                .onFailure { error ->
                    _estado.update {
                        it.copy(
                            cargando = false,
                            error = error.message ?: "No se pudo conectar con el servicio de contenidos."
                        )
                    }
                }
        }
    }
}
