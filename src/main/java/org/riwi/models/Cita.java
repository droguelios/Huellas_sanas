package org.riwi.models;

import java.time.LocalDateTime;

/**
 * Clase ENTIDAD: Cita - Representa una cita en la clínica veterinaria
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Se relaciona con MASCOTA (una Cita es para una Mascota específica)
 * - Se relaciona con MEDICO (una Cita es atendida por un Medico)
 * - Se relaciona con HISTORIAL (una Cita genera un Historial)
 * - VALIDACIÓN CRÍTICA: Verificar que no haya solapamiento de citas
 * - TRANSACCIONALIDAD: Los cambios en Cita deben actualizarse en Historial (ACID)
 * - Los datos se guardan en la tabla "citas" de BD
 * - Se accede a través de CitaDAO o CitaService
 */
public class Cita {
    private Long id;
    private Long mascotaId;      // Referencia a la mascota
    private Long medicoId;       // Referencia al médico
    private LocalDateTime fechaHora;
    private String estado;       // PENDIENTE, CONFIRMADA, CANCELADA, COMPLETADA
    private String motivo;       // Razón de la consulta
    private Long duracionMinutos; // Duración estimada
    private String observaciones;
    private LocalDateTime fechaCreacion;

    public Cita() {
    }

    public Cita(Long mascotaId, Long medicoId, LocalDateTime fechaHora, String motivo, Long duracionMinutos) {
        this.mascotaId = mascotaId;
        this.medicoId = medicoId;
        this.fechaHora = fechaHora;
        this.motivo = motivo;
        this.duracionMinutos = duracionMinutos;
        this.estado = "PENDIENTE";
        this.fechaCreacion = LocalDateTime.now();
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getMascotaId() {
        return mascotaId;
    }

    public void setMascotaId(Long mascotaId) {
        this.mascotaId = mascotaId;
    }

    public Long getMedicoId() {
        return medicoId;
    }

    public void setMedicoId(Long medicoId) {
        this.medicoId = medicoId;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public Long getDuracionMinutos() {
        return duracionMinutos;
    }

    public void setDuracionMinutos(Long duracionMinutos) {
        this.duracionMinutos = duracionMinutos;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    @Override
    public String toString() {
        return "Cita{" +
                "id=" + id +
                ", mascotaId=" + mascotaId +
                ", medicoId=" + medicoId +
                ", fechaHora=" + fechaHora +
                ", estado='" + estado + '\'' +
                ", motivo='" + motivo + '\'' +
                '}';
    }
}

