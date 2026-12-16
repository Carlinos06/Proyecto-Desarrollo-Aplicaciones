package com.corpaliv.contenidos.service;

import com.corpaliv.contenidos.model.Categoria;
import com.corpaliv.contenidos.model.EstadoPublicacion;
import com.corpaliv.contenidos.model.HistoriaImpacto;
import com.corpaliv.contenidos.model.IndicadorImpacto;
import com.corpaliv.contenidos.model.Programa;
import com.corpaliv.contenidos.model.ProductoServicio;
import com.corpaliv.contenidos.repository.CategoriaRepository;
import com.corpaliv.contenidos.repository.HistoriaImpactoRepository;
import com.corpaliv.contenidos.repository.IndicadorImpactoRepository;
import com.corpaliv.contenidos.repository.ProgramaRepository;
import com.corpaliv.contenidos.repository.ProductoServicioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Component
public class ContenidoSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(ContenidoSeeder.class);

    private final CategoriaRepository categorias;
    private final ProgramaRepository programas;
    private final HistoriaImpactoRepository historias;
    private final IndicadorImpactoRepository indicadores;
    private final ProductoServicioRepository productos;

    @Value("${app.seed.enabled:true}")
    private boolean enabled;

    public ContenidoSeeder(CategoriaRepository categorias,
                           ProgramaRepository programas,
                           HistoriaImpactoRepository historias,
                           IndicadorImpactoRepository indicadores,
                           ProductoServicioRepository productos) {
        this.categorias = categorias;
        this.programas = programas;
        this.historias = historias;
        this.indicadores = indicadores;
        this.productos = productos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled) {
            return;
        }
        List<Categoria> cats = seedCategorias();
        Categoria formacion = cats.get(0);
        Categoria empleo = cats.get(1);
        Categoria productosCat = cats.get(2);

        if (programas.count() == 0) {
            programas.save(programa("Escuela Especial Jan Van Dijk",
                    "Formacion integral para ninos y jovenes con discapacidad multiple.",
                    "Acompanamos el desarrollo de habilidades academicas, sociales y de autonomia mediante un proyecto educativo inclusivo y centrado en la persona.",
                    formacion, "https://placehold.co/1200x800/6A1B9A/FFFFFF?text=Escuela+Jan+Van+Dijk"));
            programas.save(programa("Red Sociolaboral Alba Lab",
                    "Preparacion para el empleo y vinculacion con empresas.",
                    "Alba Lab articula formacion laboral, acompanamiento y oportunidades reales de trabajo para jovenes con discapacidad.",
                    empleo, "https://placehold.co/1200x800/4A148C/FFFFFF?text=Alba+Lab"));
            programas.save(programa("Productos con Impacto",
                    "Productos y servicios elaborados por participantes de CORPALIV.",
                    "Cada compra apoya procesos de formacion, produccion y autonomia. El catalogo se coordina directamente con el equipo de CORPALIV.",
                    productosCat, "https://placehold.co/1200x800/7B1FA2/FFFFFF?text=Productos+con+Impacto"));
        }

        if (historias.count() == 0) {
            historias.save(historia("Un primer empleo, una nueva etapa",
                    "La experiencia de un joven que encontro su lugar en una empresa colaboradora.",
                    "Gracias al acompanamiento de Alba Lab y a una empresa que decidio abrir sus puertas, un participante pudo demostrar sus habilidades y consolidar un empleo formal. La historia se publica de forma anonimizada para proteger su identidad.",
                    "https://placehold.co/1200x800/6A1B9A/FFFFFF?text=Historia+de+Impacto"));
            historias.save(historia("Aprender haciendo",
                    "Un taller que transformo la forma de participar en el aula.",
                    "Docentes y familias observaron avances significativos en autonomia, comunicacion y trabajo en equipo a partir de actividades practicas y apoyos personalizados.",
                    "https://placehold.co/1200x800/4A148C/FFFFFF?text=Aprender+Haciendo"));
        }

        if (indicadores.count() == 0) {
            indicadores.save(indicador("Participantes acompanados", "Personas que participaron en programas durante el periodo.",
                    "120", "personas", "2025", "Registro interno CORPALIV"));
            indicadores.save(indicador("Empresas vinculadas", "Organizaciones que colaboraron en procesos de inclusion laboral.",
                    "18", "empresas", "2025", "Red Alba Lab"));
            indicadores.save(indicador("Horas de formacion", "Horas de talleres y acompanamiento realizadas.",
                    "2.400", "horas", "2025", "Registro interno CORPALIV"));
        }

        if (productos.count() == 0) {
            productos.save(producto(productosCat, "Cafe de especialidad",
                    "Cafe preparado por participantes del taller de gastronomia. Disponible para empresas y eventos.",
                    "Pedido por correo o WhatsApp", true));
            productos.save(producto(productosCat, "Kit de regalo corporativo",
                    "Productos artesanales y de elaboracion propia para fechas especiales.",
                    "Cotizacion corporativa", true));
            productos.save(producto(productosCat, "Servicio de catering inclusivo",
                    "Servicio de coffee break y catering con equipo de apoyo sociolaboral.",
                    "Cotizacion segun requerimiento", true));
        }

        log.info("Contenidos de demostracion verificados.");
    }

    private List<Categoria> seedCategorias() {
        Categoria formacion = ensureCategoria("Formacion y educacion",
                "Programas educativos y de desarrollo de habilidades.", "PROGRAMA");
        Categoria empleo = ensureCategoria("Inclusion laboral",
                "Preparacion para el empleo y vinculacion con empresas.", "PROGRAMA");
        Categoria productosCat = ensureCategoria("Productos y servicios",
                "Catalogo con impacto social.", "PRODUCTO");
        return List.of(formacion, empleo, productosCat);
    }

    private Categoria ensureCategoria(String nombre, String descripcion, String tipo) {
        return categorias.findByNombreIgnoreCase(nombre).orElseGet(() -> {
            Categoria categoria = new Categoria();
            categoria.setNombre(nombre);
            categoria.setDescripcion(descripcion);
            categoria.setTipo(tipo);
            return categorias.save(categoria);
        });
    }

    private Programa programa(String nombre, String resumen, String descripcion, Categoria categoria, String imagen) {
        Programa programa = new Programa();
        programa.setNombre(nombre);
        programa.setResumen(resumen);
        programa.setDescripcion(descripcion);
        programa.setCategoria(categoria);
        programa.setImagenUrl(imagen);
        programa.setEstadoPublicacion(EstadoPublicacion.PUBLICADO);
        return programa;
    }

    private HistoriaImpacto historia(String titulo, String resumen, String contenido, String imagen) {
        HistoriaImpacto historia = new HistoriaImpacto();
        historia.setTitulo(titulo);
        historia.setResumen(resumen);
        historia.setContenido(contenido);
        historia.setImagenUrl(imagen);
        historia.setAutorizada(true);
        historia.setAnonimizada(true);
        historia.setEstadoPublicacion(EstadoPublicacion.PUBLICADO);
        historia.setFechaPublicacion(Instant.now());
        return historia;
    }

    private IndicadorImpacto indicador(String nombre, String descripcion, String valor, String unidad,
                                        String periodo, String fuente) {
        IndicadorImpacto indicador = new IndicadorImpacto();
        indicador.setNombre(nombre);
        indicador.setDescripcion(descripcion);
        indicador.setValor(valor);
        indicador.setUnidad(unidad);
        indicador.setPeriodo(periodo);
        indicador.setFuente(fuente);
        indicador.setPublicado(true);
        return indicador;
    }

    private ProductoServicio producto(Categoria categoria, String nombre, String descripcion,
                                      String modalidad, boolean disponible) {
        ProductoServicio producto = new ProductoServicio();
        producto.setCategoria(categoria);
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setImagenUrl("https://placehold.co/900x600/6A1B9A/FFFFFF?text="
                + nombre.replace(" ", "+"));
        producto.setModalidadConsulta(modalidad);
        producto.setDisponible(disponible);
        producto.setPublicado(true);
        return producto;
    }
}
