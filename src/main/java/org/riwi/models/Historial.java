package org.riwi.models;

import java.time.LocalDateTime;

/**
 * Clase ENTIDAD: Historial - Registro médico de cada mascota
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Se relaciona con MASCOTA (un Historial pertenece a una Mascota)
 * - Se relaciona con MEDICO (un Medico registra en el Historial)
 * - Se relaciona con CITA (cada Cita completada genera un Historial)
 * - TRANSACCIONALIDAD: Los datos del Historial reflejan cambios de Cita (ACID)
 * - PERSISTENCIA: Garantiza que no se pierdan diagnósticos ni tratamientos
 * - Los datos se guardan en la tabla "historiales" de BD
 * - Se accede a través de HistorialDAO o HistorialService
 */
public class Historial {
    private Long id;
    private Long mascotaId;      // Referencia a la mascota
    private Long medicoId;       // Médico que realizó la consulta
    private Long citaId;         // Referencia a la cita que origina el historial
    private LocalDateTime fechaConsulta;
    private String diagnostico;
    private String tratamiento;
    private String medicamentos;
    private Double temperatura;  // En grados Celsius
    private Double peso;         // Peso actual en la consulta
    private String observaciones;
    private LocalDateTime proxSeguimiento; // Proxima fecha de seguimiento
    private LocalDateTime fechaCreacion;
    private String estadoRegistro; // COMPLETO, PENDIENTE_REVISION, ARCHIVADO

    public Historial() {
    }

    public Historial(Long mascotaId, Long medicoId, Long citaId, LocalDateTime fechaConsulta) {
        this.mascotaId = mascotaId;
        this.medicoId = medicoId;
        this.citaId = citaId;
        this.fechaConsulta = fechaConsulta;
        this.fechaCreacion = LocalDateTime.now();
        this.estadoRegistro = "PENDIENTE_REVISION";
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

    public Long getCitaId() {
        return citaId;
    }

    public void setCitaId(Long citaId) {
        this.citaId = citaId;
    }

    public LocalDateTime getFechaConsulta() {
        return fechaConsulta;
    }

    public void setFechaConsulta(LocalDateTime fechaConsulta) {
        this.fechaConsulta = fechaConsulta;
    }

    public String getDiagnostico() {
        return diagnostico;
    }

    public void setDiagnostico(String diagnostico) {
        this.diagnostico = diagnostico;
    }

    public String getTratamiento() {
        return tratamiento;
    }

    public void setTratamiento(String tratamiento) {
        this.tratamiento = tratamiento;
    }

    public String getMedicamentos() {
        return medicamentos;
    }

    public void setMedicamentos(String medicamentos) {
        this.medicamentos = medicamentos;
    }

    public Double getTemperatura() {
        return temperatura;
    }

    public void setTemperatura(Double temperatura) {
        this.temperatura = temperatura;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public LocalDateTime getProxSeguimiento() {
        return proxSeguimiento;
    }

    public void setProxSeguimiento(LocalDateTime proxSeguimiento) {
        this.proxSeguimiento = proxSeguimiento;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public String getEstadoRegistro() {
        return estadoRegistro;
    }

    public void setEstadoRegistro(String estadoRegistro) {
        this.estadoRegistro = estadoRegistro;
    }

    @Override
    public String toString() {
        return "Historial{" +
                "id=" + id +
                ", mascotaId=" + mascotaId +
                ", medicoId=" + medicoId +
                ", fechaConsulta=" + fechaConsulta +
                ", diagnostico='" + diagnostico + '\'' +
                '}';
    }
}

