package org.riwi.dao;

import org.riwi.models.Medico;
import java.util.List;

/**
 * Interfaz DAO específica para Medico
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende IDao<Medico> para heredar operaciones CRUD básicas
 * - Define operaciones específicas para búsqueda de médicos
 * - Se utiliza en MedicoService para gestionar médicos
 * - Se conecta con CitaService cuando se agenda una cita
 * - Conecta directamente con la tabla "medicos" de la BD
 */
public interface MedicoDao extends IDao<Medico> {
    
    /**
     * Busca médicos por especialidad
     * CONEXIÓN: Se usa al buscar especialista para mascota
     * @param especialidad Tipo de especialidad (Cirugía, Odontología, etc.)
     * @return Lista de médicos con esa especialidad
     */
    List<Medico> findByEspecialidad(String especialidad);
    
    /**
     * Busca un médico por su licencia veterinaria (identificador único)
     * @param licencia Número de licencia
     * @return Médico encontrado o null
     */
    Medico findByLicencia(String licencia);
    
    /**
     * Obtiene todos los médicos activos
     * CONEXIÓN: Se usa al agendar citas para mostrar médicos disponibles
     * @return Lista de médicos activos
     */
    List<Medico> findAllActivos();
    
    /**
     * Obtiene médicos activos de una especialidad específica
     * @param especialidad Tipo de especialidad
     * @return Lista de médicos activos en esa especialidad
     */
    List<Medico> findByEspecialidadAndActivo(String especialidad, Boolean activo);
}

