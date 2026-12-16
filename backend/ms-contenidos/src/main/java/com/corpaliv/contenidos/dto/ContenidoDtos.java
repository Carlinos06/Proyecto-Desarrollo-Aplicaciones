package com.corpaliv.contenidos.dto;

import com.corpaliv.contenidos.model.EstadoPublicacion;
import com.corpaliv.contenidos.model.HistoriaImpacto;
import com.corpaliv.contenidos.model.IndicadorImpacto;
import com.corpaliv.contenidos.model.Programa;
import com.corpaliv.contenidos.model.ProductoServicio;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;

public final class ContenidoDtos {

    private ContenidoDtos() {
    }

    public record CategoriaRequest(
            @NotBlank(message = "El nombre de la categoria es obligatorio.")
            @Size(max = 120)
            String nombre,

            @Size(max = 500)
            String descripcion,

            @NotBlank(message = "El tipo de categoria es obligatorio.")
            @Size(max = 40)
            String tipo
    ) {
    }

    public record ProgramaRequest(
            @NotBlank(message = "El nombre del programa es obligatorio.")
            @Size(max = 180)
            String nombre,

            @Size(max = 700)
            String resumen,

            @NotBlank(message = "La descripcion del programa es obligatoria.")
            @Size(max = 20000)
            String descripcion,

            Long categoriaId,

            @Size(max = 700)
            String imagenUrl,

            @NotNull(message = "El estado de publicacion es obligatorio.")
            EstadoPublicacion estadoPublicacion
    ) {
    }

    public record HistoriaRequest(
            @NotBlank(message = "El titulo es obligatorio.")
            @Size(max = 180)
            String titulo,

            @Size(max = 700)
            String resumen,

            @NotBlank(message = "El contenido es obligatorio.")
            @Size(max = 20000)
            String contenido,

            @Size(max = 700)
            String imagenUrl,

            boolean autorizada,
            boolean anonimizada,

            @NotNull(message = "El estado de publicacion es obligatorio.")
            EstadoPublicacion estadoPublicacion,

            Instant fechaPublicacion
    ) {
    }

    public record IndicadorRequest(
            @NotBlank(message = "El nombre del indicador es obligatorio.")
            @Size(max = 160)
            String nombre,

            @Size(max = 700)
            String descripcion,

            @NotBlank(message = "El valor del indicador es obligatorio.")
            @Size(max = 60)
            String valor,

            @Size(max = 40)
            String unidad,

            @Size(max = 80)
            String periodo,

            @Size(max = 200)
            String fuente,

            boolean publicado
    ) {
    }

    public record ProductoRequest(
            Long categoriaId,

            @NotBlank(message = "El nombre del producto o servicio es obligatorio.")
            @Size(max = 180)
            String nombre,

            @NotBlank(message = "La descripcion es obligatoria.")
            @Size(max = 700)
            String descripcion,

            @Size(max = 700)
            String imagenUrl,

            @Size(max = 120)
            String modalidadConsulta,

            boolean disponible,
            boolean publicado
    ) {
    }

    public record InicioResponse(
            List<Programa> programas,
            List<HistoriaImpacto> historias,
            List<IndicadorImpacto> indicadores,
            List<ProductoServicio> productos
    ) {
    }
}
