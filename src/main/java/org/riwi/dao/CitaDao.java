package org.riwi.dao;

import org.riwi.models.Cita;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaz DAO específica para Cita
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende IDao<Cita> para heredar operaciones CRUD básicas
 * - Define operaciones críticas para gestión de citas
 * - Se utiliza en CitaService para validaciones de conflictos de agenda
 * - Se conecta con MedicoService para verificar disponibilidad
 * - Se conecta con HistorialService para crear históricos
 * - VALIDACIÓN CRÍTICA: Verifica no solapamiento de citas
 * - Conecta directamente con la tabla "citas" de la BD
 */
public interface CitaDao extends IDao<Cita> {
    
    /**
     * Obtiene todas las citas de una mascota
     * CONEXIÓN: Se usa para ver historial de citas de una mascota
     * @param mascotaId ID de la mascota
     * @return Lista de citas de la mascota
     */
    List<Cita> findByMascotaId(Long mascotaId);
    
    /**
     * Obtiene todas las citas de un médico en un rango de fechas
     * CRÍTICO: Se usa para validar disponibilidad del médico
     * CONEXIÓN: Previene solapamiento de citas
     * @param medicoId ID del médico
     * @param fechaInicio Fecha inicio del rango
     * @param fechaFin Fecha fin del rango
     * @return Lista de citas del médico en ese período
     */
    List<Cita> findByMedicoIdAndFechaHoraBetween(Long medicoId, LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    /**
     * Obtiene todas las citas con un estado específico
     * CONEXIÓN: Se usa para filtrar por estado (PENDIENTE, CONFIRMADA, etc.)
     * @param estado Estado de la cita
     * @return Lista de citas con ese estado
     */
    List<Cita> findByEstado(String estado);
    
    /**
     * Valida si existe una cita conflictiva
     * CRÍTICO - VALIDACIÓN: Verifica que el médico no tenga otra cita en ese horario
     * @param medicoId ID del médico
     * @param fechaHora Fecha y hora solicitada
     * @param duracionMinutos Duración de la cita en minutos
     * @return true si hay conflicto, false si no hay
     */
    boolean existeConflictoHorario(Long medicoId, LocalDateTime fechaHora, Long duracionMinutos);
    
    /**
     * Obtiene citas pendientes de un médico
     * @param medicoId ID del médico
     * @return Lista de citas pendientes
     */
    List<Cita> findPendientesByMedicoId(Long medicoId);
    
    /**
     * Obtiene citas próximas en los próximos N días
     * CONEXIÓN: Se usa para mostrar citas próximas en el dashboard
     * @param dias Cantidad de días a considerar desde hoy
     * @return Lista de citas próximas
     */
    List<Cita> findProximas(int dias);
}

