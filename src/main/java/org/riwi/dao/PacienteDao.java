package org.riwi.dao;

import org.riwi.models.Paciente;
import java.util.List;

/**
 * Interfaz DAO específica para Paciente
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende IDao<Paciente> para heredar operaciones CRUD básicas
 * - Define operaciones específicas para búsqueda de pacientes
 * - Se utiliza en PacienteService para gestionar clientes
 * - Se conecta con MascotaService para acceder a mascotas del paciente
 * - Conecta directamente con la tabla "pacientes" de la BD
 */
public interface PacienteDao extends IDao<Paciente> {
    
    /**
     * Busca un paciente por su cédula
     * CONEXIÓN: Se usa para validar que cédula sea única
     * @param cedula Número de documento de identidad
     * @return Paciente encontrado o null
     */
    Paciente findByCedula(String cedula);
    
    /**
     * Busca un paciente por su email
     * CONEXIÓN: Se usa para contactar al cliente
     * @param email Email del paciente
     * @return Paciente encontrado o null
     */
    Paciente findByEmail(String email);
    
    /**
     * Obtiene todos los pacientes activos
     * CONEXIÓN: Se usa para listar clientes disponibles del sistema
     * @return Lista de pacientes activos
     */
    List<Paciente> findAllActivos();
    
    /**
     * Busca pacientes por tipo de documento
     * @param tipoDocumento Tipo de documento (CC, CE, Pasaporte, etc.)
     * @return Lista de pacientes con ese tipo de documento
     */
    List<Paciente> findByTipoDocumento(String tipoDocumento);
}

