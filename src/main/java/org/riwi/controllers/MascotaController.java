package org.riwi.controllers;

import org.riwi.services.MascotaService;
import org.riwi.services.PacienteService;
import org.riwi.models.Mascota;
import org.riwi.models.Paciente;
import java.time.LocalDate;
import java.util.List;

/**
 * Controlador para Mascota - Gestiona registro y datos de mascotas
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Usa MascotaService para lógica de negocio
 * - Se conecta con PacienteService: cada mascota tiene un dueño
 * - Se conecta con CitaService: mascotas pueden agendar citas
 * - Se conecta con HistorialService: mascotas tienen historial médico
 * - Implementa parte de la especificación: Dominios y POO (Modelado del Negocio)
 */
public class MascotaController {
    private MascotaService mascotaService;
    private PacienteService pacienteService;

    public MascotaController(MascotaService mascotaService, PacienteService pacienteService) {
        this.mascotaService = mascotaService;
        this.pacienteService = pacienteService;
    }

    /**
     * Registra una nueva mascota en el sistema
     * @param pacienteId ID del dueño (paciente)
     * @param nombre Nombre de la mascota
     * @param especie Especie del animal (Perro, Gato, etc.)
     * @param raza Raza del animal
     * @param fechaNacimiento Fecha de nacimiento
     * @param peso Peso en kg
     * @param genero Género (M o H)
     * @return Mascota creada
     */
    public Mascota registrarMascota(Long pacienteId, String nombre, String especie, String raza,
                                   LocalDate fechaNacimiento, Double peso, String genero) {
        try {
            System.out.println("\n--- REGISTRO DE MASCOTA ---");
            System.out.println("Nombre: " + nombre);
            System.out.println("Especie: " + especie);
            System.out.println("Raza: " + raza);
            
            Mascota mascota = new Mascota(pacienteId, nombre, especie, raza, 
                                         fechaNacimiento, peso, "", genero);
            
            Mascota mascotaCreada = mascotaService.crear(mascota);
            
            // CONEXIÓN: Incrementar el contador de mascotas del paciente
            pacienteService.incrementarMascotas(pacienteId);
            
            System.out.println("✓ Mascota registrada exitosamente. ID: " + mascotaCreada.getId());
            return mascotaCreada;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene todas las mascotas de un paciente
     * CONEXIÓN: Se usa al verificar mascotas del cliente para agendar cita
     * @param pacienteId ID del paciente propietario
     * @return Lista de mascotas del paciente
     */
    public List<Mascota> obtenerMascotasPaciente(Long pacienteId) {
        return mascotaService.obtenerPorPaciente(pacienteId);
    }

    /**
     * Obtiene una mascota específica por su ID
     * @param mascotaId ID de la mascota
     * @return Datos de la mascota
     */
    public Mascota obtenerMascota(Long mascotaId) {
        try {
            return mascotaService.obtenerPorId(mascotaId);
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene mascotas de una especie específica
     * @param especie Tipo de animal (Perro, Gato, etc.)
     * @return Lista de mascotas de esa especie
     */
    public List<Mascota> obtenerPorEspecie(String especie) {
        return mascotaService.obtenerPorEspecie(especie);
    }

    /**
     * Actualiza información de una mascota
     * @param mascota Mascota con datos actualizados
     * @return Mascota actualizada
     */
    public Mascota actualizarMascota(Mascota mascota) {
        try {
            Mascota actualizada = mascotaService.actualizar(mascota);
            System.out.println("✓ Mascota actualizada");
            return actualizada;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene todas las mascotas activas en el sistema
     * @return Lista de mascotas activas
     */
    public List<Mascota> obtenerMascotasActivas() {
        return mascotaService.obtenerActivas();
    }

    /**
     * Inactiva una mascota
     * @param mascotaId ID de la mascota
     * @return true si se inactivó
     */
    public boolean inactivarMascota(Long mascotaId) {
        try {
            boolean inactivada = mascotaService.eliminar(mascotaId);
            if (inactivada) {
                // CONEXIÓN: Decrementar contador en paciente
                Mascota mascota = mascotaService.obtenerPorId(mascotaId);
                pacienteService.decrementarMascotas(mascota.getPacienteId());
                System.out.println("✓ Mascota inactivada");
            }
            return inactivada;
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            return false;
        }
    }
}

