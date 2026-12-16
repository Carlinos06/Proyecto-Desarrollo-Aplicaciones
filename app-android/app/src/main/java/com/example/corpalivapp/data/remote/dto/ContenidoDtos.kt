package com.example.corpalivapp.data.remote.dto

/**
 * DTOs del microservicio de contenidos (ms-contenidos).
 * Los nombres coinciden con los campos que expone la API publica.
 */

data class CategoriaDto(
    val id: Long? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val tipo: String? = null
)

data class ProgramaDto(
    val id: Long? = null,
    val nombre: String? = null,
    val resumen: String? = null,
    val descripcion: String? = null,
    val imagenUrl: String? = null,
    val categoria: CategoriaDto? = null,
    val estadoPublicacion: String? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

data class HistoriaDto(
    val id: Long? = null,
    val titulo: String? = null,
    val resumen: String? = null,
    val contenido: String? = null,
    val imagenUrl: String? = null,
    val autorizada: Boolean? = null,
    val anonimizada: Boolean? = null,
    val estadoPublicacion: String? = null,
    val fechaPublicacion: String? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

data class ProductoDto(
    val id: Long? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val imagenUrl: String? = null,
    val modalidadConsulta: String? = null,
    val disponible: Boolean? = null,
    val publicado: Boolean? = null,
    val categoria: CategoriaDto? = null,
    val fechaCreacion: String? = null,
    val fechaActualizacion: String? = null
)

data class IndicadorDto(
    val id: Long? = null,
    val nombre: String? = null,
    val descripcion: String? = null,
    val valor: String? = null,
    val unidad: String? = null,
    val periodo: String? = null,
    val fuente: String? = null,
    val publicado: Boolean? = null,
    val fechaActualizacion: String? = null
)

/** Respuesta agregada de GET /contenidos/public/inicio. */
data class InicioDto(
    val programas: List<ProgramaDto> = emptyList(),
    val historias: List<HistoriaDto> = emptyList(),
    val indicadores: List<IndicadorDto> = emptyList(),
    val productos: List<ProductoDto> = emptyList()
)
