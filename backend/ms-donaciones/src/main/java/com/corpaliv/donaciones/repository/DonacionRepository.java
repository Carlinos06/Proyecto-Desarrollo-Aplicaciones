package com.corpaliv.donaciones.repository;

import com.corpaliv.donaciones.model.Donacion;
import com.corpaliv.donaciones.model.EstadoDonacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface DonacionRepository extends JpaRepository<Donacion, Long> {

    List<Donacion> findByUserIdOrderByFechaCreacionDesc(Long userId);

    List<Donacion> findAllByOrderByFechaCreacionDesc();

    List<Donacion> findByEstadoOrderByFechaCreacionDesc(EstadoDonacion estado);

    Optional<Donacion> findByExternalId(String externalId);

    long countByEstado(EstadoDonacion estado);

    @Query("select coalesce(sum(d.monto), 0) from Donacion d where d.estado = :estado")
    BigDecimal sumMontoByEstado(@Param("estado") EstadoDonacion estado);
}
