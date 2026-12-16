package com.corpaliv.vinculacion.repository;

import com.corpaliv.vinculacion.model.HistorialSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialSolicitudRepository extends JpaRepository<HistorialSolicitud, Long> {

    List<HistorialSolicitud> findBySolicitudIdOrderByFechaCambioAsc(Long solicitudId);

    void deleteBySolicitudId(Long solicitudId);
}
