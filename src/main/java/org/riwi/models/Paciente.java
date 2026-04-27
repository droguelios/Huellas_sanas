package org.riwi.models;

import java.time.LocalDateTime;

/**
 * Clase ENTIDAD: Paciente - Representa el propietario/cliente de la clínica
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Hereda de Persona (es un tipo especial de persona)
 * - Se relaciona con MASCOTA (un Paciente puede tener múltiples Mascotas)
 * - Se relaciona con CITA (a través de sus Mascotas)
 * - Se relaciona con HISTORIAL (a través de sus Mascotas)
 * - Los datos se guardan en la tabla "pacientes" de BD
 * - Se accede a través de PacienteDAO o PacienteService
 */
public class Paciente extends Persona {
    private String tipoDocumento;  // CC, CE, Pasaporte, etc.
    private Long numeroMascotas;
    private LocalDateTime fechaRegistro;
    private Boolean activo;

    public Paciente() {
        super();
    }

    public Paciente(String cedula, String nombre, String apellido, String email,
                    String telefono, String direccion, String tipoDocumento) {
        super(cedula, nombre, apellido, email, telefono, direccion);
        this.tipoDocumento = tipoDocumento;
        this.numeroMascotas = 0L;
        this.fechaRegistro = LocalDateTime.now();
        this.activo = true;
    }

    // Getters y Setters
    public String getTipoDocumento() {
        return tipoDocumento;
    }

    public void setTipoDocumento(String tipoDocumento) {
        this.tipoDocumento = tipoDocumento;
    }

    public Long getNumeroMascotas() {
        return numeroMascotas;
    }

    public void setNumeroMascotas(Long numeroMascotas) {
        this.numeroMascotas = numeroMascotas;
    }

    public LocalDateTime getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(LocalDateTime fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Paciente{" +
                "tipoDocumento='" + tipoDocumento + '\'' +
                ", numeroMascotas=" + numeroMascotas +
                ", activo=" + activo +
                ", " + super.toString() +
                '}';
    }
}

