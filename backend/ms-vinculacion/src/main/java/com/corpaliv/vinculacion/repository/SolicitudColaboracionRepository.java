package com.corpaliv.vinculacion.repository;

import com.corpaliv.vinculacion.model.EstadoSolicitud;
import com.corpaliv.vinculacion.model.SolicitudColaboracion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SolicitudColaboracionRepository extends JpaRepository<SolicitudColaboracion, Long> {

    List<SolicitudColaboracion> findByUserIdOrderByFechaCreacionDesc(Long userId);

    List<SolicitudColaboracion> findAllByOrderByFechaCreacionDesc();

    List<SolicitudColaboracion> findByEstadoOrderByFechaCreacionDesc(EstadoSolicitud estado);
}
