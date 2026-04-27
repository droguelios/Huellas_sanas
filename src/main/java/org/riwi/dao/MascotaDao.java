package org.riwi.dao;

import org.riwi.models.Mascota;
import java.util.List;

/**
 * Interfaz DAO específica para Mascota
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende IDao<Mascota> para heredar operaciones CRUD básicas
 * - Define operaciones específicas para búsqueda de mascotas
 * - Se utiliza en MascotaService para gestionar mascotas
 * - Se conecta con CitaService cuando se agenda una cita
 * - Conecta directamente con la tabla "mascotas" de la BD
 */
public interface MascotaDao extends IDao<Mascota> {
    
    /**
     * Encuentra todas las mascotas de un paciente específico
     * CONEXIÓN: Se usa al consultar mascotas de un cliente
     * @param pacienteId ID del paciente propietario
     * @return Lista de mascotas del paciente
     */
    List<Mascota> findByPacienteId(Long pacienteId);
    
    /**
     * Busca una mascota por su microchip (identificador único)
     * @param microchip Número de microchip
     * @return Mascota encontrada o null
     */
    Mascota findByMicrochip(String microchip);
    
    /**
     * Obtiene todas las mascotas de una especie específica
     * @param especie Tipo de animal (Perro, Gato, etc.)
     * @return Lista de mascotas de esa especie
     */
    List<Mascota> findByEspecie(String especie);
    
    /**
     * Obtiene todas las mascotas activas
     * CONEXIÓN: Se usa al mostrar mascotas disponibles para cita
     * @return Lista de todas las mascotas activas
     */
    List<Mascota> findAllActivas();
    
    /**
     * Cuenta cuántas mascotas pertenecen a un paciente
     * @param pacienteId ID del paciente
     * @return Cantidad de mascotas
     */
    long contarPorPaciente(Long pacienteId);
}

