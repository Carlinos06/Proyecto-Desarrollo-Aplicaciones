package com.corpaliv.contenidos.service;

import com.corpaliv.common.web.ApiException;
import com.corpaliv.contenidos.dto.ContenidoDtos.CategoriaRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.HistoriaRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.IndicadorRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.InicioResponse;
import com.corpaliv.contenidos.dto.ContenidoDtos.ProductoRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.ProgramaRequest;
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
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ContenidoService {

    private final CategoriaRepository categorias;
    private final ProgramaRepository programas;
    private final HistoriaImpactoRepository historias;
    private final IndicadorImpactoRepository indicadores;
    private final ProductoServicioRepository productos;

    public ContenidoService(CategoriaRepository categorias,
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

    @Transactional(readOnly = true)
    public List<Categoria> listarCategorias() {
        return categorias.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Programa> listarProgramasPublicos() {
        return programas.findByEstadoPublicacionOrderByFechaCreacionDesc(EstadoPublicacion.PUBLICADO);
    }

    @Transactional(readOnly = true)
    public Programa obtenerProgramaPublico(Long id) {
        return programas.findByIdAndEstadoPublicacion(id, EstadoPublicacion.PUBLICADO)
                .orElseThrow(() -> ApiException.notFound("El programa no existe o no esta publicado."));
    }

    @Transactional(readOnly = true)
    public List<HistoriaImpacto> listarHistoriasPublicas() {
        return historias.findByEstadoPublicacionAndAutorizadaTrueOrderByFechaPublicacionDesc(
                EstadoPublicacion.PUBLICADO);
    }

    @Transactional(readOnly = true)
    public HistoriaImpacto obtenerHistoriaPublica(Long id) {
        return historias.findByIdAndEstadoPublicacionAndAutorizadaTrue(id, EstadoPublicacion.PUBLICADO)
                .orElseThrow(() -> ApiException.notFound("La historia no existe, no esta autorizada o no esta publicada."));
    }

    @Transactional(readOnly = true)
    public List<IndicadorImpacto> listarIndicadoresPublicos() {
        return indicadores.findByPublicadoTrueOrderByFechaActualizacionDesc();
    }

    @Transactional(readOnly = true)
    public List<ProductoServicio> listarProductosPublicos() {
        return productos.findByPublicadoTrueOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public ProductoServicio obtenerProductoPublico(Long id) {
        return productos.findByIdAndPublicadoTrue(id)
                .orElseThrow(() -> ApiException.notFound("El producto o servicio no existe o no esta publicado."));
    }

    @Transactional(readOnly = true)
    public InicioResponse inicio() {
        return new InicioResponse(
                listarProgramasPublicos(),
                listarHistoriasPublicas(),
                listarIndicadoresPublicos(),
                listarProductosPublicos()
        );
    }

    @Transactional(readOnly = true)
    public List<Programa> listarProgramasAdmin() {
        return programas.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional
    public Programa crearPrograma(ProgramaRequest request) {
        Programa programa = new Programa();
        apply(programa, request);
        return programas.save(programa);
    }

    @Transactional
    public Programa actualizarPrograma(Long id, ProgramaRequest request) {
        Programa programa = programas.findById(id)
                .orElseThrow(() -> ApiException.notFound("El programa no existe."));
        apply(programa, request);
        return programas.save(programa);
    }

    @Transactional
    public void eliminarPrograma(Long id) {
        if (!programas.existsById(id)) {
            throw ApiException.notFound("El programa no existe.");
        }
        programas.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<HistoriaImpacto> listarHistoriasAdmin() {
        return historias.findAllByOrderByFechaCreacionDesc();
    }

    @Transactional
    public HistoriaImpacto crearHistoria(HistoriaRequest request) {
        HistoriaImpacto historia = new HistoriaImpacto();
        apply(historia, request);
        return historias.save(historia);
    }

    @Transactional
    public HistoriaImpacto actualizarHistoria(Long id, HistoriaRequest request) {
        HistoriaImpacto historia = historias.findById(id)
                .orElseThrow(() -> ApiException.notFound("La historia no existe."));
        apply(historia, request);
        return historias.save(historia);
    }

    @Transactional
    public void eliminarHistoria(Long id) {
        if (!historias.existsById(id)) {
            throw ApiException.notFound("La historia no existe.");
        }
        historias.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<IndicadorImpacto> listarIndicadoresAdmin() {
        return indicadores.findAllByOrderByFechaActualizacionDesc();
    }

    @Transactional
    public IndicadorImpacto crearIndicador(IndicadorRequest request) {
        IndicadorImpacto indicador = new IndicadorImpacto();
        apply(indicador, request);
        return indicadores.save(indicador);
    }

    @Transactional
    public IndicadorImpacto actualizarIndicador(Long id, IndicadorRequest request) {
        IndicadorImpacto indicador = indicadores.findById(id)
                .orElseThrow(() -> ApiException.notFound("El indicador no existe."));
        apply(indicador, request);
        return indicadores.save(indicador);
    }

    @Transactional
    public void eliminarIndicador(Long id) {
        if (!indicadores.existsById(id)) {
            throw ApiException.notFound("El indicador no existe.");
        }
        indicadores.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<ProductoServicio> listarProductosAdmin() {
        return productos.findAllByOrderByNombreAsc();
    }

    @Transactional
    public ProductoServicio crearProducto(ProductoRequest request) {
        ProductoServicio producto = new ProductoServicio();
        apply(producto, request);
        return productos.save(producto);
    }

    @Transactional
    public ProductoServicio actualizarProducto(Long id, ProductoRequest request) {
        ProductoServicio producto = productos.findById(id)
                .orElseThrow(() -> ApiException.notFound("El producto o servicio no existe."));
        apply(producto, request);
        return productos.save(producto);
    }

    @Transactional
    public void eliminarProducto(Long id) {
        if (!productos.existsById(id)) {
            throw ApiException.notFound("El producto o servicio no existe.");
        }
        productos.deleteById(id);
    }

    @Transactional
    public Categoria crearCategoria(CategoriaRequest request) {
        Categoria categoria = new Categoria();
        apply(categoria, request);
        return categorias.save(categoria);
    }

    @Transactional
    public Categoria actualizarCategoria(Long id, CategoriaRequest request) {
        Categoria categoria = categorias.findById(id)
                .orElseThrow(() -> ApiException.notFound("La categoria no existe."));
        apply(categoria, request);
        return categorias.save(categoria);
    }

    @Transactional
    public void eliminarCategoria(Long id) {
        if (!categorias.existsById(id)) {
            throw ApiException.notFound("La categoria no existe.");
        }
        try {
            categorias.deleteById(id);
        } catch (DataIntegrityViolationException ex) {
            throw ApiException.conflict("No puedes eliminar una categoria que tiene programas o productos asociados.");
        }
    }

    private void apply(Programa programa, ProgramaRequest request) {
        programa.setNombre(request.nombre().trim());
        programa.setResumen(request.resumen());
        programa.setDescripcion(request.descripcion());
        programa.setCategoria(categoria(request.categoriaId()));
        programa.setImagenUrl(request.imagenUrl());
        programa.setEstadoPublicacion(request.estadoPublicacion());
    }

    private void apply(HistoriaImpacto historia, HistoriaRequest request) {
        historia.setTitulo(request.titulo().trim());
        historia.setResumen(request.resumen());
        historia.setContenido(request.contenido());
        historia.setImagenUrl(request.imagenUrl());
        historia.setAutorizada(request.autorizada());
        historia.setAnonimizada(request.anonimizada());
        historia.setEstadoPublicacion(request.estadoPublicacion());
        if (request.fechaPublicacion() != null) {
            historia.setFechaPublicacion(request.fechaPublicacion());
        }
    }

    private void apply(IndicadorImpacto indicador, IndicadorRequest request) {
        indicador.setNombre(request.nombre().trim());
        indicador.setDescripcion(request.descripcion());
        indicador.setValor(request.valor());
        indicador.setUnidad(request.unidad());
        indicador.setPeriodo(request.periodo());
        indicador.setFuente(request.fuente());
        indicador.setPublicado(request.publicado());
    }

    private void apply(ProductoServicio producto, ProductoRequest request) {
        producto.setCategoria(categoria(request.categoriaId()));
        producto.setNombre(request.nombre().trim());
        producto.setDescripcion(request.descripcion());
        producto.setImagenUrl(request.imagenUrl());
        producto.setModalidadConsulta(request.modalidadConsulta());
        producto.setDisponible(request.disponible());
        producto.setPublicado(request.publicado());
    }

    private void apply(Categoria categoria, CategoriaRequest request) {
        categoria.setNombre(request.nombre().trim());
        categoria.setDescripcion(request.descripcion());
        categoria.setTipo(request.tipo());
    }

    private Categoria categoria(Long id) {
        if (id == null) {
            return null;
        }
        return categorias.findById(id)
                .orElseThrow(() -> ApiException.badRequest("La categoria indicada no existe."));
    }
}
