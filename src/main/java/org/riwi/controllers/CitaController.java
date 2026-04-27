package org.riwi.controllers;

import org.riwi.services.CitaService;
import org.riwi.services.MascotaService;
import org.riwi.services.MedicoService;
import org.riwi.models.Cita;
import org.riwi.models.Mascota;
import org.riwi.models.Medico;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador para Cita - Maneja agendamiento y gestión de citas
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Usa CitaService para lógica de negocio de citas
 * - VALIDACIÓN CRÍTICA: Previene conflictos de agenda
 * - Se conecta con MedicService para validar disponibilidad de médicos
 * - Se conecta con MascotaService para validar mascotas
 * - Implementa Gestión de Citas (una de las especificaciones principales)
 * - Después de completar cita, se conecta con HistorialService
 */
public class CitaController {
    private CitaService citaService;
    private MedicoService medicoService;
    private MascotaService mascotaService;

    public CitaController(CitaService citaService, MedicoService medicoService, MascotaService mascotaService) {
        this.citaService = citaService;
        this.medicoService = medicoService;
        this.mascotaService = mascotaService;
    }

    /**
     * Agenda una nueva cita con validaciones
     * CRÍTICO: Valida no solapamiento de citas
     * @param mascotaId ID de la mascota a atender
     * @param medicoId ID del médico que atenderá
     * @param fechaHora Fecha y hora de la cita
     * @param motivo Motivo de la consulta
     * @param duracionMinutos Duración estimada
     * @return Cita creada
     */
    public Cita agendarCita(Long mascotaId, Long medicoId, LocalDateTime fechaHora, 
                            String motivo, Long duracionMinutos) {
        try {
            // VALIDACIÓN: Mostrar información de la cita a agendar
            System.out.println("\n--- AGENDAMIENTO DE CITA ---");
            System.out.println("Mascota: " + mascotaService.obtenerPorId(mascotaId).getNombre());
            System.out.println("Médico: " + medicoService.obtenerPorId(medicoId).getNombre());
            System.out.println("Fecha y Hora: " + fechaHora);
            System.out.println("Motivo: " + motivo);
            
            // CREAR CITA: CitaService valida conflictos
            Cita cita = new Cita();
            cita.setMascotaId(mascotaId);
            cita.setMedicoId(medicoId);
            cita.setFechaHora(fechaHora);
            cita.setMotivo(motivo);
            cita.setDuracionMinutos(duracionMinutos);
            
            Cita citaCreada = citaService.crear(cita);
            System.out.println("✓ Cita agendada exitosamente. ID: " + citaCreada.getId());
            return citaCreada;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error al agendar cita: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene todas las citas pendientes de un médico
     * @param medicoId ID del médico
     * @return Lista de citas pendientes
     */
    public List<Cita> obtenerCitasPendientesMedico(Long medicoId) {
        return citaService.obtenerPendientesMedico(medicoId);
    }

    /**
     * Obtiene todas las citas de una mascota
     * @param mascotaId ID de la mascota
     * @return Lista de citas de la mascota
     */
    public List<Cita> obtenerCitasMascota(Long mascotaId) {
        return citaService.obtenerPorMascota(mascotaId);
    }

    /**
     * Obtiene citas próximas (próximos N días)
     * @param dias Cantidad de días a considerar
     * @return Lista de citas próximas
     */
    public List<Cita> obtenerCitasProximas(int dias) {
        return citaService.obtenerProximas(dias);
    }

    /**
     * Confirma una cita que estaba pendiente
     * @param citaId ID de la cita
     * @return Cita confirmada
     */
    public Cita confirmarCita(Long citaId) {
        try {
            Cita cita = citaService.confirmar(citaId);
            System.out.println("✓ Cita confirmada");
            return cita;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Marca una cita como completada (ya se realizó la consulta)
     * CONEXIÓN: Después de esto, HistorialService crea el registro médico
     * @param citaId ID de la cita
     * @param observaciones Observaciones de la consulta
     * @return Cita completada
     */
    public Cita completarCita(Long citaId, String observaciones) {
        try {
            Cita cita = citaService.completar(citaId, observaciones);
            System.out.println("✓ Cita completada. Se creará registro en el Historial");
            // CONEXIÓN: Aquí se llamaría a HistorialService para crear historial
            return cita;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Cancela una cita
     * @param citaId ID de la cita
     * @return true si se canceló exitosamente
     */
    public boolean cancelarCita(Long citaId) {
        try {
            boolean cancelada = citaService.eliminar(citaId);
            if (cancelada) {
                System.out.println("✓ Cita cancelada");
            }
            return cancelada;
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            return false;
        }
    }

    /**
     * Obtiene médicos disponibles en una fecha/hora específica
     * @param fechaHora Fecha y hora deseada
     * @param duracionMinutos Duración de la cita
     * @return Lista de médicos disponibles
     */
    public List<Medico> obtenerMedicosDisponibles(LocalDateTime fechaHora, Long duracionMinutos) {
        List<Medico> medicosActivos = medicoService.obtenerActivos();
        
        // Filtrar médicos que no tienen conflicto en ese horario
        return medicosActivos.stream()
                .filter(medico -> !citaService.citaDao.existeConflictoHorario(
                    medico.getId(), fechaHora, duracionMinutos))
                .toList();
    }
}

