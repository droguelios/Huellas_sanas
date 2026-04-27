package org.riwi.services;

import org.riwi.dao.IDao;
import org.riwi.models.Paciente;
import java.util.List;

/**
 * Servicio para Paciente - Implementa lógica de negocio de pacientes/clientes
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Implementa IService<Paciente>
 * - Contiene validaciones de datos de paciente
 * - Usa PacienteDAO para persistencia
 * - Se conecta con MascotaService (un paciente puede tener múltiples mascotas)
 * - Se conecta con CitaService (indirectamente a través de mascotas)
 * - Se utiliza desde Controller de Pacientes/Clientes
 * - Validaciones: cédula única, email único, datos completos
 */
public class PacienteService implements IService<Paciente> {
    private IDao<Paciente> pacienteDao;

    public PacienteService(IDao<Paciente> pacienteDao) {
        this.pacienteDao = pacienteDao;
    }

    @Override
    public Paciente crear(Paciente paciente) {
        // VALIDACIÓN: Datos obligatorios
        if (paciente.getCedula() == null || paciente.getCedula().isEmpty()) {
            throw new IllegalArgumentException("La cédula es obligatoria");
        }
        
        if (paciente.getNombre() == null || paciente.getNombre().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        
        if (paciente.getEmail() == null || paciente.getEmail().isEmpty()) {
            throw new IllegalArgumentException("El email es obligatorio");
        }
        
        // VALIDACIÓN: Cédula única
        List<Paciente> todos = pacienteDao.findAll();
        for (Paciente p : todos) {
            if (p.getCedula().equals(paciente.getCedula())) {
                throw new IllegalArgumentException("Ya existe un paciente con esa cédula");
            }
        }
        
        paciente.setActivo(true);
        paciente.setNumeroMascotas(0L);
        return pacienteDao.save(paciente);
    }

    @Override
    public Paciente obtenerPorId(Long id) {
        Paciente paciente = pacienteDao.findById(id);
        if (paciente == null) {
            throw new IllegalArgumentException("Paciente no encontrado");
        }
        return paciente;
    }

    @Override
    public List<Paciente> obtenerTodos() {
        return pacienteDao.findAll();
    }

    @Override
    public Paciente actualizar(Paciente paciente) {
        // VALIDACIÓN: Verificar que existe
        Paciente existente = pacienteDao.findById(paciente.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Paciente no encontrado");
        }
        
        return pacienteDao.update(paciente);
    }

    @Override
    public boolean eliminar(Long id) {
        Paciente paciente = pacienteDao.findById(id);
        if (paciente == null) {
            return false;
        }
        // Soft delete: marcar como inactivo
        paciente.setActivo(false);
        pacienteDao.update(paciente);
        return true;
    }

    /**
     * Obtiene todos los pacientes activos
     * @return Lista de pacientes activos
     */
    public List<Paciente> obtenerActivos() {
        List<Paciente> todos = pacienteDao.findAll();
        return todos.stream()
                .filter(p -> p.getActivo() != null && p.getActivo())
                .toList();
    }

    /**
     * Incrementa el contador de mascotas de un paciente
     * CONEXIÓN: Se llama cuando se registra una nueva mascota
     * @param pacienteId ID del paciente
     */
    public void incrementarMascotas(Long pacienteId) {
        Paciente paciente = obtenerPorId(pacienteId);
        paciente.setNumeroMascotas(paciente.getNumeroMascotas() + 1);
        pacienteDao.update(paciente);
    }

    /**
     * Decrementa el contador de mascotas de un paciente
     * CONEXIÓN: Se llama cuando se elimina una mascota
     * @param pacienteId ID del paciente
     */
    public void decrementarMascotas(Long pacienteId) {
        Paciente paciente = obtenerPorId(pacienteId);
        if (paciente.getNumeroMascotas() > 0) {
            paciente.setNumeroMascotas(paciente.getNumeroMascotas() - 1);
            pacienteDao.update(paciente);
        }
    }
}

