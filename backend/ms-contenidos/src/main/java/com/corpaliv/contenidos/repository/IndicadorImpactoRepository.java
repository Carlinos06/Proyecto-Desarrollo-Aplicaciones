package com.corpaliv.contenidos.repository;

import com.corpaliv.contenidos.model.IndicadorImpacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IndicadorImpactoRepository extends JpaRepository<IndicadorImpacto, Long> {

    List<IndicadorImpacto> findByPublicadoTrueOrderByFechaActualizacionDesc();

    List<IndicadorImpacto> findAllByOrderByFechaActualizacionDesc();
}
