package org.riwi.models;

/**
 * Clase ENTIDAD: Medico - Representa un médico veterinario del sistema
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Hereda de Usuario (es un tipo especial de usuario)
 * - Contiene información específica del médico (licencia, especialidad)
 * - Se relaciona con CITA (un Medico atiende múltiples Citas)
 * - Se relaciona con HISTORIAL (un Medico genera Historiales)
 * - Los datos se guardan en la tabla "medicos" de BD
 * - Se accede a través de MedicoDAO o MedicoService
 */
public class Medico extends Usuario {
    private String licenciaVeterinaria;
    private String especialidad;
    private String horaInicio; // Hora de inicio de consultas
    private String horaFin;    // Hora de fin de consultas

    public Medico() {
        super();
    }

    public Medico(String cedula, String nombre, String apellido, String email, 
                  String telefono, String direccion, String username, String password,
                  String licenciaVeterinaria, String especialidad, String horaInicio, String horaFin) {
        super(cedula, nombre, apellido, email, telefono, direccion, username, password, "MEDICO");
        this.licenciaVeterinaria = licenciaVeterinaria;
        this.especialidad = especialidad;
        this.horaInicio = horaInicio;
        this.horaFin = horaFin;
    }

    // Getters y Setters
    public String getLicenciaVeterinaria() {
        return licenciaVeterinaria;
    }

    public void setLicenciaVeterinaria(String licenciaVeterinaria) {
        this.licenciaVeterinaria = licenciaVeterinaria;
    }

    public String getEspecialidad() {
        return especialidad;
    }

    public void setEspecialidad(String especialidad) {
        this.especialidad = especialidad;
    }

    public String getHoraInicio() {
        return horaInicio;
    }

    public void setHoraInicio(String horaInicio) {
        this.horaInicio = horaInicio;
    }

    public String getHoraFin() {
        return horaFin;
    }

    public void setHoraFin(String horaFin) {
        this.horaFin = horaFin;
    }

    @Override
    public String toString() {
        return "Medico{" +
                "licenciaVeterinaria='" + licenciaVeterinaria + '\'' +
                ", especialidad='" + especialidad + '\'' +
                ", horaInicio='" + horaInicio + '\'' +
                ", horaFin='" + horaFin + '\'' +
                ", " + super.toString() +
                '}';
    }
}

