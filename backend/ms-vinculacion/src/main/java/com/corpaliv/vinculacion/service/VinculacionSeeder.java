package com.corpaliv.vinculacion.service;

import com.corpaliv.vinculacion.model.TipoColaboracion;
import com.corpaliv.vinculacion.repository.TipoColaboracionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class VinculacionSeeder implements CommandLineRunner {

    private final TipoColaboracionRepository tipos;

    @Value("${app.seed.enabled:true}")
    private boolean enabled;

    public VinculacionSeeder(TipoColaboracionRepository tipos) {
        this.tipos = tipos;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || tipos.count() > 0) {
            return;
        }
        tipos.saveAll(List.of(
                tipo("DONACION", "Donacion", "Aporte economico para los programas de CORPALIV."),
                tipo("ALIANZA_RSE", "Alianza RSE", "Vinculacion con empresas y responsabilidad social."),
                tipo("VOLUNTARIADO", "Voluntariado", "Participacion directa en actividades y talleres."),
                tipo("COMPRA", "Compra de productos", "Compra de productos o servicios con impacto social."),
                tipo("CAPACITACION", "Capacitacion", "Talleres, charlas o formacion para equipos."),
                tipo("OTRO", "Otro", "Otra forma de colaborar.")
        ));
    }

    private TipoColaboracion tipo(String codigo, String nombre, String descripcion) {
        TipoColaboracion tipo = new TipoColaboracion();
        tipo.setCodigo(codigo);
        tipo.setNombre(nombre);
        tipo.setDescripcion(descripcion);
        tipo.setActivo(true);
        return tipo;
    }
}
