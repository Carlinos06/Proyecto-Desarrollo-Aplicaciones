package com.corpaliv.contenidos.controller;

import com.corpaliv.contenidos.dto.ContenidoDtos.InicioResponse;
import com.corpaliv.contenidos.model.Categoria;
import com.corpaliv.contenidos.model.HistoriaImpacto;
import com.corpaliv.contenidos.model.IndicadorImpacto;
import com.corpaliv.contenidos.model.Programa;
import com.corpaliv.contenidos.model.ProductoServicio;
import com.corpaliv.contenidos.service.ContenidoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/contenidos/public")
public class ContenidoPublicoController {

    private final ContenidoService service;

    public ContenidoPublicoController(ContenidoService service) {
        this.service = service;
    }

    @GetMapping("/inicio")
    public InicioResponse inicio() {
        return service.inicio();
    }

    @GetMapping("/categorias")
    public List<Categoria> categorias() {
        return service.listarCategorias();
    }

    @GetMapping("/programas")
    public List<Programa> programas() {
        return service.listarProgramasPublicos();
    }

    @GetMapping("/programas/{id}")
    public Programa programa(@PathVariable Long id) {
        return service.obtenerProgramaPublico(id);
    }

    @GetMapping("/historias")
    public List<HistoriaImpacto> historias() {
        return service.listarHistoriasPublicas();
    }

    @GetMapping("/historias/{id}")
    public HistoriaImpacto historia(@PathVariable Long id) {
        return service.obtenerHistoriaPublica(id);
    }

    @GetMapping("/indicadores")
    public List<IndicadorImpacto> indicadores() {
        return service.listarIndicadoresPublicos();
    }

    @GetMapping("/productos")
    public List<ProductoServicio> productos() {
        return service.listarProductosPublicos();
    }

    @GetMapping("/productos/{id}")
    public ProductoServicio producto(@PathVariable Long id) {
        return service.obtenerProductoPublico(id);
    }
}
