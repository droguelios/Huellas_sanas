package org.riwi.controllers;

import org.riwi.services.UsuarioService;
import org.riwi.models.Usuario;

/**
 * Controlador para Login - Maneja la AUTENTICACIÓN del sistema
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - PUERTA DE ENTRADA: Es el primer punto de contacto de cualquier usuario
 * - Usa UsuarioService para validar credenciales
 * - Implementa el Módulo de Login Básico
 * - Valida username y password contra BD
 * - Crea sesión/token si autenticación es exitosa
 * - Se conecta con Main.java para controlar flujo de la aplicación
 */
public class LoginController {
    private UsuarioService usuarioService;

    public LoginController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    /**
     * Autentica un usuario con sus credenciales
     * CRÍTICO: Valida que username y password sean correctos
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return Usuario autenticado o null si falla
     */
    public Usuario autenticar(String username, String password) {
        // VALIDACIÓN: Verificar que los datos no estén vacíos
        if (username == null || username.isEmpty()) {
            System.out.println("ERROR: Debe ingresar un nombre de usuario");
            return null;
        }
        
        if (password == null || password.isEmpty()) {
            System.out.println("ERROR: Debe ingresar una contraseña");
            return null;
        }
        
        // LLAMAR AL SERVICE: Usar UsuarioService para validar credenciales
        try {
            Usuario usuarioAutenticado = usuarioService.autenticar(username, password);
            
            if (usuarioAutenticado != null) {
                System.out.println("✓ Autenticación exitosa. Bienvenido: " + usuarioAutenticado.getNombre());
                // CONEXIÓN: Aquí se podría crear sesión/token
                return usuarioAutenticado;
            } else {
                System.out.println("✗ Error: Nombre de usuario o contraseña incorrectos");
                return null;
            }
        } catch (Exception e) {
            System.out.println("✗ Error durante autenticación: " + e.getMessage());
            return null;
        }
    }

    /**
     * Registra un nuevo usuario en el sistema
     * @param usuario Usuario con datos a registrar
     * @return true si se registró exitosamente, false si hay error
     */
    public boolean registrarUsuario(Usuario usuario) {
        try {
            usuarioService.crear(usuario);
            System.out.println("✓ Usuario registrado exitosamente");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error al registrar usuario: " + e.getMessage());
            return false;
        }
    }

    /**
     * Cambia la contraseña de un usuario autenticado
     * @param usuarioId ID del usuario
     * @param contraseñaActual Contraseña actual (para validación)
     * @param contraseñaNueva Nueva contraseña
     * @return true si se cambió exitosamente
     */
    public boolean cambiarContrasena(Long usuarioId, String contraseñaActual, String contraseñaNueva) {
        try {
            boolean cambio = usuarioService.cambiarContrasena(usuarioId, contraseñaActual, contraseñaNueva);
            if (cambio) {
                System.out.println("✓ Contraseña cambiada exitosamente");
                return true;
            } else {
                System.out.println("✗ Error: Contraseña actual incorrecta");
                return false;
            }
        } catch (Exception e) {
            System.out.println("✗ Error al cambiar contraseña: " + e.getMessage());
            return false;
        }
    }
}

