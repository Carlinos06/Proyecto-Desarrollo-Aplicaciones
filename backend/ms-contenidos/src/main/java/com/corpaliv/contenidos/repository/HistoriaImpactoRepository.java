package com.corpaliv.contenidos.repository;

import com.corpaliv.contenidos.model.EstadoPublicacion;
import com.corpaliv.contenidos.model.HistoriaImpacto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface HistoriaImpactoRepository extends JpaRepository<HistoriaImpacto, Long> {

    List<HistoriaImpacto> findByEstadoPublicacionAndAutorizadaTrueOrderByFechaPublicacionDesc(
            EstadoPublicacion estado);

    Optional<HistoriaImpacto> findByIdAndEstadoPublicacionAndAutorizadaTrue(
            Long id, EstadoPublicacion estado);

    List<HistoriaImpacto> findAllByOrderByFechaCreacionDesc();
}
