package org.riwi.models;

import java.time.LocalDateTime;

/**
 * Clase ENTIDAD: Usuario - Representa un usuario del sistema con credenciales
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Hereda de Persona
 * - Contiene credenciales de acceso (username, password)
 * - Se utiliza para la AUTENTICACIÓN en el módulo de Login
 * - Se valida en UsuarioService antes de permitir acceso
 * - Los datos se guardan en la tabla "usuarios" de BD (relación con "personas")
 * - Se accede a través de UsuarioDAO
 */
public class Usuario extends Persona {
    private String username;
    private String password;
    private String rol; // ADMIN, MEDICO, RECEPCIONISTA
    private LocalDateTime fechaCreacion;
    private Boolean activo;

    public Usuario() {
        super();
    }

    public Usuario(String cedula, String nombre, String apellido, String email, 
                   String telefono, String direccion, String username, String password, String rol) {
        super(cedula, nombre, apellido, email, telefono, direccion);
        this.username = username;
        this.password = password;
        this.rol = rol;
        this.fechaCreacion = LocalDateTime.now();
        this.activo = true;
    }

    // Getters y Setters
    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    @Override
    public String toString() {
        return "Usuario{" +
                "username='" + username + '\'' +
                ", rol='" + rol + '\'' +
                ", activo=" + activo +
                ", " + super.toString() +
                '}';
    }
}

