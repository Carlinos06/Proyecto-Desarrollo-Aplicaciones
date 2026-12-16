package com.corpaliv.contenidos.controller;

import com.corpaliv.contenidos.dto.ContenidoDtos.CategoriaRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.HistoriaRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.IndicadorRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.ProductoRequest;
import com.corpaliv.contenidos.dto.ContenidoDtos.ProgramaRequest;
import com.corpaliv.contenidos.model.Categoria;
import com.corpaliv.contenidos.model.HistoriaImpacto;
import com.corpaliv.contenidos.model.IndicadorImpacto;
import com.corpaliv.contenidos.model.Programa;
import com.corpaliv.contenidos.model.ProductoServicio;
import com.corpaliv.contenidos.service.ContenidoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/contenidos/admin")
public class ContenidoAdminController {

    private final ContenidoService service;

    public ContenidoAdminController(ContenidoService service) {
        this.service = service;
    }

    @GetMapping("/programas")
    public List<Programa> programas() {
        return service.listarProgramasAdmin();
    }

    @PostMapping("/programas")
    @ResponseStatus(HttpStatus.CREATED)
    public Programa crearPrograma(@Valid @RequestBody ProgramaRequest request) {
        return service.crearPrograma(request);
    }

    @PutMapping("/programas/{id}")
    public Programa actualizarPrograma(@PathVariable Long id,
                                       @Valid @RequestBody ProgramaRequest request) {
        return service.actualizarPrograma(id, request);
    }

    @DeleteMapping("/programas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarPrograma(@PathVariable Long id) {
        service.eliminarPrograma(id);
    }

    @GetMapping("/historias")
    public List<HistoriaImpacto> historias() {
        return service.listarHistoriasAdmin();
    }

    @PostMapping("/historias")
    @ResponseStatus(HttpStatus.CREATED)
    public HistoriaImpacto crearHistoria(@Valid @RequestBody HistoriaRequest request) {
        return service.crearHistoria(request);
    }

    @PutMapping("/historias/{id}")
    public HistoriaImpacto actualizarHistoria(@PathVariable Long id,
                                              @Valid @RequestBody HistoriaRequest request) {
        return service.actualizarHistoria(id, request);
    }

    @DeleteMapping("/historias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarHistoria(@PathVariable Long id) {
        service.eliminarHistoria(id);
    }

    @GetMapping("/indicadores")
    public List<IndicadorImpacto> indicadores() {
        return service.listarIndicadoresAdmin();
    }

    @PostMapping("/indicadores")
    @ResponseStatus(HttpStatus.CREATED)
    public IndicadorImpacto crearIndicador(@Valid @RequestBody IndicadorRequest request) {
        return service.crearIndicador(request);
    }

    @PutMapping("/indicadores/{id}")
    public IndicadorImpacto actualizarIndicador(@PathVariable Long id,
                                                @Valid @RequestBody IndicadorRequest request) {
        return service.actualizarIndicador(id, request);
    }

    @DeleteMapping("/indicadores/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarIndicador(@PathVariable Long id) {
        service.eliminarIndicador(id);
    }

    @GetMapping("/productos")
    public List<ProductoServicio> productos() {
        return service.listarProductosAdmin();
    }

    @PostMapping("/productos")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductoServicio crearProducto(@Valid @RequestBody ProductoRequest request) {
        return service.crearProducto(request);
    }

    @PutMapping("/productos/{id}")
    public ProductoServicio actualizarProducto(@PathVariable Long id,
                                               @Valid @RequestBody ProductoRequest request) {
        return service.actualizarProducto(id, request);
    }

    @DeleteMapping("/productos/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarProducto(@PathVariable Long id) {
        service.eliminarProducto(id);
    }

    @GetMapping("/categorias")
    public List<Categoria> categorias() {
        return service.listarCategorias();
    }

    @PostMapping("/categorias")
    @ResponseStatus(HttpStatus.CREATED)
    public Categoria crearCategoria(@Valid @RequestBody CategoriaRequest request) {
        return service.crearCategoria(request);
    }

    @PutMapping("/categorias/{id}")
    public Categoria actualizarCategoria(@PathVariable Long id,
                                         @Valid @RequestBody CategoriaRequest request) {
        return service.actualizarCategoria(id, request);
    }

    @DeleteMapping("/categorias/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminarCategoria(@PathVariable Long id) {
        service.eliminarCategoria(id);
    }
}
