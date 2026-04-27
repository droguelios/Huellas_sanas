package org.riwi.controllers;

import org.riwi.services.HistorialService;
import org.riwi.services.CitaService;
import org.riwi.models.Historial;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Controlador para Historial - Gestiona registros médicos de mascotas
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Usa HistorialService para lógica de negocio
 * - CRÍTICO: Garantiza PERSISTENCIA de diagnósticos y tratamientos
 * - Se conecta con CitaService: al completar cita se crea historial
 * - Implementa "Gestión de Citas e Historial" (especificación principal)
 * - Evita PÉRDIDA DE DATOS: Los registros médicos se guardan permanentemente
 * - Los datos se persistirán en la tabla "historiales" de la BD
 */
public class HistorialController {
    private HistorialService historialService;
    private CitaService citaService;

    public HistorialController(HistorialService historialService, CitaService citaService) {
        this.historialService = historialService;
        this.citaService = citaService;
    }

    /**
     * Obtiene todo el historial médico de una mascota
     * CONEXIÓN: Se usa para ver diagnósticos y tratamientos anteriores
     * @param mascotaId ID de la mascota
     * @return Lista cronológica de registros médicos
     */
    public List<Historial> obtenerHistorialMascota(Long mascotaId) {
        try {
            List<Historial> historial = historialService.obtenerHistorialMascota(mascotaId);
            if (historial.isEmpty()) {
                System.out.println("No hay historial registrado para esta mascota");
            }
            return historial;
        } catch (Exception e) {
            System.out.println("✗ Error al obtener historial: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene el último historial (última consulta) de una mascota
     * @param mascotaId ID de la mascota
     * @return Último historial registrado
     */
    public Historial obtenerUltimaConsulta(Long mascotaId) {
        return historialService.obtenerUltimoHistorial(mascotaId);
    }

    /**
     * Registra un nuevo diagnóstico y tratamiento para una cita completada
     * CONEXIÓN: Se llama después de completar una cita
     * @param citaId ID de la cita completada
     * @param diagnóstico Diagnóstico establecido
     * @param tratamiento Tratamiento recomendado
     * @param medicamentos Medicamentos prescritos
     * @param proxSeguimiento Próxima fecha de seguimiento
     * @return Historial creado
     */
    public Historial registrarDiagnostico(Long citaId, String diagnóstico, String tratamiento,
                                         String medicamentos, LocalDateTime proxSeguimiento) {
        try {
            System.out.println("\n--- REGISTRO DE DIAGNÓSTICO ---");
            System.out.println("Diagnóstico: " + diagnóstico);
            System.out.println("Tratamiento: " + tratamiento);
            
            // Obtener datos de la cita
            // TODO: Se necesitaría acceso a CitaService para obtener detalles
            
            Historial historial = new Historial();
            historial.setCitaId(citaId);
            historial.setFechaConsulta(LocalDateTime.now());
            
            return historialService.crear(historial);
        } catch (Exception e) {
            System.out.println("✗ Error al registrar diagnóstico: " + e.getMessage());
            return null;
        }
    }

    /**
     * Actualiza el diagnóstico y tratamiento de un historial existente
     * @param historialId ID del historial
     * @param diagnóstico Nuevo diagnóstico
     * @param tratamiento Nuevo tratamiento
     * @return Historial actualizado
     */
    public Historial actualizarDiagnostico(Long historialId, String diagnóstico, String tratamiento) {
        try {
            Historial historial = historialService.obtenerPorId(historialId);
            historial.setDiagnostico(diagnóstico);
            historial.setTratamiento(tratamiento);
            
            Historial actualizado = historialService.actualizar(historial);
            System.out.println("✓ Diagnóstico actualizado");
            return actualizado;
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene historiales pendientes de revisión
     * @return Lista de historiales sin completar
     */
    public List<Historial> obtenerHistorialesPendientes() {
        return historialService.obtenerPendientesRevision();
    }

    /**
     * Obtiene historiales registrados en un período de tiempo
     * CONEXIÓN: Se usa para auditoría y reportes
     * @param fechaInicio Fecha inicio
     * @param fechaFin Fecha fin
     * @return Lista de historiales en ese período
     */
    public List<Historial> obtenerHistorialesEnRango(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return historialService.obtenerEnRango(fechaInicio, fechaFin);
    }

    /**
     * Obtiene historiales registrados por un médico específico
     * @param medicoId ID del médico
     * @return Lista de registros del médico
     */
    public List<Historial> obtenerHistorialesMedico(Long medicoId) {
        return historialService.obtenerPorMedico(medicoId);
    }

    /**
     * Archiva un historial (soft delete)
     * IMPORTANTE: Los historiales NO se eliminan, se archivan
     * @param historialId ID del historial
     * @return true si se archivó
     */
    public boolean archivarHistorial(Long historialId) {
        try {
            boolean archivado = historialService.eliminar(historialId);
            if (archivado) {
                System.out.println("✓ Historial archivado");
            }
            return archivado;
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            return false;
        }
    }
}

