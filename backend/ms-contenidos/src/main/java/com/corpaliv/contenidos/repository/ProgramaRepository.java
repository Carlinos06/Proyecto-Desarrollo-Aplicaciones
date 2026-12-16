package com.corpaliv.contenidos.repository;

import com.corpaliv.contenidos.model.EstadoPublicacion;
import com.corpaliv.contenidos.model.Programa;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProgramaRepository extends JpaRepository<Programa, Long> {

    @EntityGraph(attributePaths = "categoria")
    List<Programa> findByEstadoPublicacionOrderByFechaCreacionDesc(EstadoPublicacion estado);

    @EntityGraph(attributePaths = "categoria")
    Optional<Programa> findByIdAndEstadoPublicacion(Long id, EstadoPublicacion estado);

    @EntityGraph(attributePaths = "categoria")
    List<Programa> findAllByOrderByFechaCreacionDesc();
}
