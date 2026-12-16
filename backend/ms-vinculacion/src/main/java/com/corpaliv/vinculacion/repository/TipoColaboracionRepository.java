package com.corpaliv.vinculacion.repository;

import com.corpaliv.vinculacion.model.TipoColaboracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TipoColaboracionRepository extends JpaRepository<TipoColaboracion, Long> {

    List<TipoColaboracion> findByActivoTrueOrderByNombreAsc();

    Optional<TipoColaboracion> findByCodigoIgnoreCase(String codigo);
}
