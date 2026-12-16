package com.corpaliv.contenidos.repository;

import com.corpaliv.contenidos.model.ProductoServicio;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoServicioRepository extends JpaRepository<ProductoServicio, Long> {

    @EntityGraph(attributePaths = "categoria")
    List<ProductoServicio> findByPublicadoTrueOrderByNombreAsc();

    @EntityGraph(attributePaths = "categoria")
    Optional<ProductoServicio> findByIdAndPublicadoTrue(Long id);

    @EntityGraph(attributePaths = "categoria")
    List<ProductoServicio> findAllByOrderByNombreAsc();
}
