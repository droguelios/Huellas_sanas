package org.riwi.services;

import org.riwi.dao.UsuarioDao;
import org.riwi.models.Usuario;
import java.util.List;

/**
 * Servicio para Usuario - Implementa lógica de negocio de autenticación
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Implementa IService<Usuario>
 * - Contiene validaciones de seguridad (AUTENTICACIÓN)
 * - Usa UsuarioDAO para persistencia
 * - Se utiliza desde Controller de Login
 * - Validaciones: username único, contraseña encriptada, credenciales válidas
 * - CRÍTICO: Es la puerta de entrada del sistema (Módulo Login Básico)
 */
public class UsuarioService implements IService<Usuario> {
    private UsuarioDao usuarioDao;

    public UsuarioService(UsuarioDao usuarioDao) {
        this.usuarioDao = usuarioDao;
    }

    @Override
    public Usuario crear(Usuario usuario) {
        // VALIDACIÓN: Verificar que no exista usuario con ese username
        if (usuarioDao.findByUsername(usuario.getUsername()) != null) {
            throw new IllegalArgumentException("El nombre de usuario ya existe");
        }
        
        // VALIDACIÓN: Verificar que no exista usuario con ese email
        if (usuarioDao.findByEmail(usuario.getEmail()) != null) {
            throw new IllegalArgumentException("El email ya está registrado");
        }
        
        // SEGURIDAD: Aquí se debería encriptar la contraseña antes de guardar
        // TODO: Implementar encriptación con BCrypt o similar
        usuario.setActivo(true);
        return usuarioDao.save(usuario);
    }

    @Override
    public Usuario obtenerPorId(Long id) {
        Usuario usuario = usuarioDao.findById(id);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        return usuario;
    }

    @Override
    public List<Usuario> obtenerTodos() {
        return usuarioDao.findAll();
    }

    @Override
    public Usuario actualizar(Usuario usuario) {
        // VALIDACIÓN: Verificar que exista el usuario
        Usuario existente = usuarioDao.findById(usuario.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Usuario no encontrado");
        }
        
        // No permitir cambiar username después de crear
        if (!existente.getUsername().equals(usuario.getUsername())) {
            throw new IllegalArgumentException("No se puede cambiar el nombre de usuario");
        }
        
        return usuarioDao.update(usuario);
    }

    @Override
    public boolean eliminar(Long id) {
        Usuario usuario = usuarioDao.findById(id);
        if (usuario == null) {
            return false;
        }
        // Soft delete: marcar como inactivo en lugar de eliminar
        usuario.setActivo(false);
        usuarioDao.update(usuario);
        return true;
    }

    /**
     * AUTENTICACIÓN - Valida credenciales de usuario
     * CRÍTICO: Esta es la puerta de entrada al sistema (Login Básico)
     * @param username Nombre de usuario
     * @param password Contraseña ingresada
     * @return Usuario si credenciales son válidas, null si no
     */
    public Usuario autenticar(String username, String password) {
        // VALIDAR: Buscar usuario por username
        Usuario usuario = usuarioDao.findByUsername(username);
        
        if (usuario == null) {
            // Usuario no existe
            return null;
        }
        
        if (!usuario.getActivo()) {
            // Usuario desactivado
            return null;
        }
        
        // SEGURIDAD: Aquí se debería comparar password encriptada
        // TODO: Implementar comparación con BCrypt
        if (usuario.getPassword().equals(password)) {
            return usuario;
        }
        
        return null;
    }

    /**
     * Obtiene todos los usuarios de un rol específico que estén activos
     * CONEXIÓN: Se usa para listar médicos o recepcionistas disponibles
     * @param rol Rol del usuario (ADMIN, MEDICO, RECEPCIONISTA)
     * @return Lista de usuarios activos con ese rol
     */
    public List<Usuario> obtenerPorRolActivo(String rol) {
        return usuarioDao.findByRolAndActivo(rol, true);
    }

    /**
     * Cambia la contraseña de un usuario
     * @param idUsuario ID del usuario
     * @param contraseñaActual Contraseña actual para validación
     * @param contraseñaNueva Nueva contraseña
     * @return true si se cambió exitosamente
     */
    public boolean cambiarContrasena(Long idUsuario, String contraseñaActual, String contraseñaNueva) {
        Usuario usuario = usuarioDao.findById(idUsuario);
        if (usuario == null) {
            return false;
        }
        
        // Validar contraseña actual
        if (!usuario.getPassword().equals(contraseñaActual)) {
            return false;
        }
        
        // Cambiar contraseña (debería estar encriptada)
        usuario.setPassword(contraseñaNueva);
        usuarioDao.update(usuario);
        return true;
    }
}

