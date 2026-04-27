package org.riwi.dao;

import java.util.List;

/**
 * Interfaz GENÉRICA DAO<T> - Patrón DAO para abstracción de acceso a datos
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Define operaciones CRUD comunes para todas las entidades
 * - Implementa el patrón DAO (Data Access Object)
 * - Permite cambiar la implementación de BD sin afectar los Services
 * - Se utiliza en todos los Services para persistencia
 * - Cada entidad tiene su propio DAO que implementa esta interfaz
 */
public interface IDao<T> {
    
    /**
     * Guarda una entidad nueva en la BD
     * @param entity Entidad a guardar
     * @return La entidad guardada con ID asignado
     */
    T save(T entity);
    
    /**
     * Busca una entidad por su ID
     * @param id Identificador único
     * @return Entidad encontrada o null
     */
    T findById(Long id);
    
    /**
     * Obtiene todas las entidades de la tabla
     * @return Lista de todas las entidades
     */
    List<T> findAll();
    
    /**
     * Actualiza una entidad existente
     * @param entity Entidad con datos actualizados
     * @return Entidad actualizada
     */
    T update(T entity);
    
    /**
     * Elimina una entidad de la BD
     * @param id Identificador de la entidad a eliminar
     * @return true si se eliminó, false si no existe
     */
    boolean delete(Long id);
    
    /**
     * Obtiene el conteo total de entidades
     * @return Número de entidades en la tabla
     */
    long count();
}

