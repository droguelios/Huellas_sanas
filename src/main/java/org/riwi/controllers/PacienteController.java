package org.riwi.controllers;

import org.riwi.services.PacienteService;
import org.riwi.models.Paciente;
import java.util.List;

/**
 * Controlador para Paciente - Gestiona registro y datos de pacientes/clientes
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Usa PacienteService para lógica de negocio
 * - Se conecta con MascotaController: un paciente puede tener múltiples mascotas
 * - Se conecta con CitaController: indirectamente a través de sus mascotas
 * - Se conecta con HistorialController: a través del historial de sus mascotas
 * - Implementa "Dominios y POO" (Modelado del Negocio)
 */
public class PacienteController {
    private PacienteService pacienteService;

    public PacienteController(PacienteService pacienteService) {
        this.pacienteService = pacienteService;
    }

    /**
     * Registra un nuevo paciente (cliente/propietario)
     * @param cedula Documento de identidad
     * @param nombre Nombre del cliente
     * @param apellido Apellido del cliente
     * @param email Email del cliente
     * @param telefono Teléfono de contacto
     * @param direccion Dirección
     * @param tipo Tipo de documento (CC, CE, Pasaporte, etc.)
     * @return Paciente creado
     */
    public Paciente registrarPaciente(String cedula, String nombre, String apellido, String email,
                                     String telefono, String direccion, String tipo) {
        try {
            System.out.println("\n--- REGISTRO DE PACIENTE (CLIENTE) ---");
            System.out.println("Nombre: " + nombre + " " + apellido);
            System.out.println("Documento: " + cedula);
            
            Paciente paciente = new Paciente(cedula, nombre, apellido, email, telefono, direccion, tipo);
            Paciente pacienteCreado = pacienteService.crear(paciente);
            
            System.out.println("✓ Paciente registrado exitosamente. ID: " + pacienteCreado.getId());
            return pacienteCreado;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene información de un paciente
     * @param pacienteId ID del paciente
     * @return Datos del paciente
     */
    public Paciente obtenerPaciente(Long pacienteId) {
        try {
            return pacienteService.obtenerPorId(pacienteId);
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Obtiene todos los pacientes activos
     * @return Lista de pacientes activos
     */
    public List<Paciente> obtenerPacientesActivos() {
        return pacienteService.obtenerActivos();
    }

    /**
     * Obtiene todos los pacientes
     * @return Lista de todos los pacientes
     */
    public List<Paciente> obtenerTodosPacientes() {
        return pacienteService.obtenerTodos();
    }

    /**
     * Actualiza información de un paciente
     * @param paciente Paciente con datos actualizados
     * @return Paciente actualizado
     */
    public Paciente actualizarPaciente(Paciente paciente) {
        try {
            Paciente actualizado = pacienteService.actualizar(paciente);
            System.out.println("✓ Paciente actualizado");
            return actualizado;
        } catch (IllegalArgumentException e) {
            System.out.println("✗ Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Inactiva un paciente
     * @param pacienteId ID del paciente
     * @return true si se inactivó
     */
    public boolean inactivarPaciente(Long pacienteId) {
        try {
            boolean inactivado = pacienteService.eliminar(pacienteId);
            if (inactivado) {
                System.out.println("✓ Paciente inactivado");
            }
            return inactivado;
        } catch (Exception e) {
            System.out.println("✗ Error: " + e.getMessage());
            return false;
        }
    }
}

