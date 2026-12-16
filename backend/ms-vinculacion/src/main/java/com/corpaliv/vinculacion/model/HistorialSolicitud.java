package com.corpaliv.vinculacion.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "historial_solicitudes")
public class HistorialSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "solicitud_id", nullable = false)
    private SolicitudColaboracion solicitud;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private EstadoSolicitud estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoSolicitud estadoNuevo;

    @Column(length = 1500)
    private String observacion;

    private Long usuarioGestorId;

    @Column(length = 180)
    private String usuarioGestorEmail;

    @Column(nullable = false, updatable = false)
    private Instant fechaCambio;

    @PrePersist
    void prePersist() {
        fechaCambio = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public SolicitudColaboracion getSolicitud() {
        return solicitud;
    }

    public void setSolicitud(SolicitudColaboracion solicitud) {
        this.solicitud = solicitud;
    }

    public EstadoSolicitud getEstadoAnterior() {
        return estadoAnterior;
    }

    public void setEstadoAnterior(EstadoSolicitud estadoAnterior) {
        this.estadoAnterior = estadoAnterior;
    }

    public EstadoSolicitud getEstadoNuevo() {
        return estadoNuevo;
    }

    public void setEstadoNuevo(EstadoSolicitud estadoNuevo) {
        this.estadoNuevo = estadoNuevo;
    }

    public String getObservacion() {
        return observacion;
    }

    public void setObservacion(String observacion) {
        this.observacion = observacion;
    }

    public Long getUsuarioGestorId() {
        return usuarioGestorId;
    }

    public void setUsuarioGestorId(Long usuarioGestorId) {
        this.usuarioGestorId = usuarioGestorId;
    }

    public String getUsuarioGestorEmail() {
        return usuarioGestorEmail;
    }

    public void setUsuarioGestorEmail(String usuarioGestorEmail) {
        this.usuarioGestorEmail = usuarioGestorEmail;
    }

    public Instant getFechaCambio() {
        return fechaCambio;
    }

    public void setFechaCambio(Instant fechaCambio) {
        this.fechaCambio = fechaCambio;
    }
}
