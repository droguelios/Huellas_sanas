package org.riwi.dao;

import org.riwi.models.Historial;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaz DAO específica para Historial
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende IDao<Historial> para heredar operaciones CRUD básicas
 * - Define operaciones para acceder al historial médico
 * - Se utiliza en HistorialService para gestionar registros médicos
 * - Se conecta con CitaService después de completar una cita
 * - TRANSACCIONALIDAD: Garantiza integridad de registros médicos
 * - PERSISTENCIA: Evita pérdida de diagnósticos o tratamientos
 * - Conecta directamente con la tabla "historiales" de la BD
 */
public interface HistorialDao extends IDao<Historial> {
    
    /**
     * Obtiene todo el historial médico de una mascota
     * CRÍTICO: Se usa para ver diagnósticos anteriores
     * @param mascotaId ID de la mascota
     * @return Lista de historiales de la mascota (cronológico)
     */
    List<Historial> findByMascotaId(Long mascotaId);
    
    /**
     * Obtiene historiales registrados por un médico específico
     * @param medicoId ID del médico
     * @return Lista de historiales creados por ese médico
     */
    List<Historial> findByMedicoId(Long medicoId);
    
    /**
     * Obtiene el historial correspondiente a una cita específica
     * CONEXIÓN: Vincula cita con su registro médico
     * @param citaId ID de la cita
     * @return Historial de esa cita o null
     */
    Historial findByCitaId(Long citaId);
    
    /**
     * Obtiene historiales en un rango de fechas
     * CONEXIÓN: Se usa para reportes y auditoría
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de historiales en ese período
     */
    List<Historial> findByFechaConsultaBetween(LocalDateTime fechaInicio, LocalDateTime fechaFin);
    
    /**
     * Obtiene historiales con estado específico
     * @param estadoRegistro Estado del registro (COMPLETO, PENDIENTE_REVISION, ARCHIVADO)
     * @return Lista de historiales con ese estado
     */
    List<Historial> findByEstadoRegistro(String estadoRegistro);
    
    /**
     * Obtiene el último historial de una mascota
     * CONEXIÓN: Útil para ver la última consulta de la mascota
     * @param mascotaId ID de la mascota
     * @return Último historial registrado o null
     */
    Historial findUltimoByMascotaId(Long mascotaId);
    
    /**
     * Obtiene historiales pendientes de revisión
     * CONEXIÓN: Verificar registros que deben ser completados por médicos
     * @return Lista de historiales pendientes de revisión
     */
    List<Historial> findPendientesRevision();
}

