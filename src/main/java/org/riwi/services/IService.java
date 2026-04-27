package org.riwi.services;

import java.util.List;

/**
 * Interfaz GENÉRICA Service<T> - Define operaciones de lógica de negocio comunes
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Define operaciones de negocio que usan los Controllers
 * - Contiene validaciones y reglas de negocio
 * - Usa DAO para persistencia (separa lógica de datos)
 * - Cada Service implementa esta interfaz para su entidad
 * - Controllers llaman a Services, no directamente a DAOs
 */
public interface IService<T> {
    
    /**
     * Crea una nueva entidad con validaciones
     * @param entity Entidad a crear
     * @return Entidad creada
     */
    T crear(T entity);
    
    /**
     * Obtiene una entidad por ID
     * @param id ID de la entidad
     * @return Entidad encontrada
     */
    T obtenerPorId(Long id);
    
    /**
     * Obtiene todas las entidades
     * @return Lista de todas las entidades
     */
    List<T> obtenerTodos();
    
    /**
     * Actualiza una entidad existente con validaciones
     * @param entity Entidad con datos actualizados
     * @return Entidad actualizada
     */
    T actualizar(T entity);
    
    /**
     * Elimina una entidad
     * @param id ID de la entidad a eliminar
     * @return true si se eliminó correctamente
     */
    boolean eliminar(Long id);
}

