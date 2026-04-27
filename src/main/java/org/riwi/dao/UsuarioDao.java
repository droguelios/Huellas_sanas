package org.riwi.dao;

import org.riwi.models.Usuario;

/**
 * Interfaz DAO específica para Usuario - Extiende IDao con operaciones específicas
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende IDao<Usuario> para herdar operaciones CRUD básicas
 * - Define operaciones específicas de autenticación
 * - Se utiliza en UsuarioService para validar credenciales
 * - Conecta directamente con la tabla "usuarios" de la BD
 * - AUTENTICACIÓN: findByUsername es clave para el Login Básico
 */
public interface UsuarioDao extends IDao<Usuario> {
    
    /**
     * Busca un usuario por su nombre de usuario
     * CRÍTICO PARA AUTENTICACIÓN
     * @param username Nombre de usuario
     * @return Usuario encontrado o null
     */
    Usuario findByUsername(String username);
    
    /**
     * Busca un usuario por email
     * @param email Email del usuario
     * @return Usuario encontrado o null
     */
    Usuario findByEmail(String email);
    
    /**
     * Valida las credenciales de un usuario (username + password)
     * CRÍTICO PARA LOGIN
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return Usuario si las credenciales son válidas, null si no
     */
    Usuario validateCredentials(String username, String password);
    
    /**
     * Obtiene todos los usuarios activos de un rol específico
     * @param rol Rol del usuario (ADMIN, MEDICO, RECEPCIONISTA)
     * @return Lista de usuarios activos con ese rol
     */
    java.util.List<Usuario> findByRolAndActivo(String rol, Boolean activo);
}

