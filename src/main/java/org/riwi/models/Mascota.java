package org.riwi.models;

import java.time.LocalDate;

/**
 * Clase ENTIDAD: Mascota - Representa un animal paciente de la clínica
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Se relaciona con PACIENTE (un Paciente es el dueño de una Mascota)
 * - Se relaciona con CITA (una Mascota tiene múltiples Citas)
 * - Se relaciona con HISTORIAL (una Mascota tiene Historial médico)
 * - Los datos se guardan en la tabla "mascotas" de BD
 * - Se accede a través de MascotaDAO o MascotaService
 */
public class Mascota {
    private Long id;
    private Long pacienteId; // Referencia al dueño (paciente)
    private String nombre;
    private String especie;    // Perro, Gato, Ave, etc.
    private String raza;
    private LocalDate fechaNacimiento;
    private Double peso;       // en kg
    private String color;
    private String genero;     // M, H
    private String numerMicrochip; // Identificador único del animal
    private Boolean activo;

    public Mascota() {
    }

    public Mascota(Long pacienteId, String nombre, String especie, String raza, 
                   LocalDate fechaNacimiento, Double peso, String color, String genero) {
        this.pacienteId = pacienteId;
        this.nombre = nombre;
        this.especie = especie;
        this.raza = raza;
        this.fechaNacimiento = fechaNacimiento;
        this.peso = peso;
        this.color = color;
        this.genero = genero;
        this.activo = true;
    }

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getPacienteId() {
        return pacienteId;
    }

    public void setPacienteId(Long pacienteId) {
        this.pacienteId = pacienteId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaza() {
        return raza;
    }

    public void setRaza(String raza) {
        this.raza = raza;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(Double peso) {
        this.peso = peso;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getNumerMicrochip() {
        return numerMicrochip;
    }

    public void setNumerMicrochip(String numerMicrochip) {
        this.numerMicrochip = numerMicrochip;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Mascota{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", especie='" + especie + '\'' +
                ", raza='" + raza + '\'' +
                ", peso=" + peso +
                ", genero='" + genero + '\'' +
                '}';
    }
}

