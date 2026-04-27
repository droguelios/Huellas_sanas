package org.riwi.services;

import org.riwi.dao.MascotaDao;
import org.riwi.models.Mascota;
import java.util.List;

/**
 * Servicio para Mascota - Implementa lógica de negocio de mascotas
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Implementa IService<Mascota>
 * - Contiene validaciones de datos de mascota
 * - Usa MascotaDAO para persistencia
 * - Se utiliza desde Controller de Mascotas
 * - Se conecta con CitaService cuando se agenda cita
 * - Se conecta con HistorialService para acceder a historial médico
 * - Validaciones: microchip único, especie válida, datos completos
 */
public class MascotaService implements IService<Mascota> {
    private MascotaDao mascotaDao;

    public MascotaService(MascotaDao mascotaDao) {
        this.mascotaDao = mascotaDao;
    }

    @Override
    public Mascota crear(Mascota mascota) {
        // VALIDACIÓN: Datos obligatorios
        if (mascota.getNombre() == null || mascota.getNombre().isEmpty()) {
            throw new IllegalArgumentException("El nombre de la mascota es obligatorio");
        }
        
        if (mascota.getEspecie() == null || mascota.getEspecie().isEmpty()) {
            throw new IllegalArgumentException("La especie es obligatoria");
        }
        
        if (mascota.getPacienteId() == null) {
            throw new IllegalArgumentException("Debe asociar la mascota a un paciente");
        }
        
        // VALIDACIÓN: Microchip único (si existe)
        if (mascota.getNumerMicrochip() != null && !mascota.getNumerMicrochip().isEmpty()) {
            if (mascotaDao.findByMicrochip(mascota.getNumerMicrochip()) != null) {
                throw new IllegalArgumentException("El número de microchip ya está registrado");
            }
        }
        
        mascota.setActivo(true);
        return mascotaDao.save(mascota);
    }

    @Override
    public Mascota obtenerPorId(Long id) {
        Mascota mascota = mascotaDao.findById(id);
        if (mascota == null) {
            throw new IllegalArgumentException("Mascota no encontrada");
        }
        return mascota;
    }

    @Override
    public List<Mascota> obtenerTodos() {
        return mascotaDao.findAll();
    }

    @Override
    public Mascota actualizar(Mascota mascota) {
        // VALIDACIÓN: Verificar que exista
        Mascota existente = mascotaDao.findById(mascota.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Mascota no encontrada");
        }
        
        // VALIDACIÓN: Verificar microchip único si cambió
        if (mascota.getNumerMicrochip() != null && !mascota.getNumerMicrochip().isEmpty()) {
            Mascota conMicrochip = mascotaDao.findByMicrochip(mascota.getNumerMicrochip());
            if (conMicrochip != null && !conMicrochip.getId().equals(mascota.getId())) {
                throw new IllegalArgumentException("El número de microchip ya está registrado");
            }
        }
        
        return mascotaDao.update(mascota);
    }

    @Override
    public boolean eliminar(Long id) {
        Mascota mascota = mascotaDao.findById(id);
        if (mascota == null) {
            return false;
        }
        // Soft delete: marcar como inactiva
        mascota.setActivo(false);
        mascotaDao.update(mascota);
        return true;
    }

    /**
     * Obtiene todas las mascotas de un paciente
     * CONEXIÓN: Se usa en Controller cuando el paciente quiere agendar cita
     * @param pacienteId ID del paciente propietario
     * @return Lista de mascotas del paciente
     */
    public List<Mascota> obtenerPorPaciente(Long pacienteId) {
        return mascotaDao.findByPacienteId(pacienteId);
    }

    /**
     * Obtiene mascotas de una especie específica
     * @param especie Tipo de animal (Perro, Gato, etc.)
     * @return Lista de mascotas de esa especie
     */
    public List<Mascota> obtenerPorEspecie(String especie) {
        return mascotaDao.findByEspecie(especie);
    }

    /**
     * Obtiene todas las mascotas activas
     * CONEXIÓN: Se usa para filtros en búsquedas y agendamiento de citas
     * @return Lista de mascotas activas
     */
    public List<Mascota> obtenerActivas() {
        return mascotaDao.findAllActivas();
    }

    /**
     * Busca una mascota por su microchip
     * @param microchip Número de microchip
     * @return Mascota encontrada o null
     */
    public Mascota obtenerPorMicrochip(String microchip) {
        return mascotaDao.findByMicrochip(microchip);
    }

    /**
     * Actualiza el peso de una mascota tras consulta veterinaria
     * CONEXIÓN: Se llama desde HistorialService después de registrar consulta
     * @param mascotaId ID de la mascota
     * @param pesoNuevo Peso actual en kg
     * @return Mascota actualizada
     */
    public Mascota actualizarPeso(Long mascotaId, Double pesoNuevo) {
        Mascota mascota = mascotaDao.findById(mascotaId);
        if (mascota == null) {
            throw new IllegalArgumentException("Mascota no encontrada");
        }
        
        mascota.setPeso(pesoNuevo);
        return mascotaDao.update(mascota);
    }
}

