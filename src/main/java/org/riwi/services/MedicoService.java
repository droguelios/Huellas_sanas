package org.riwi.services;

import org.riwi.dao.IDao;
import org.riwi.models.Medico;
import java.util.List;

/**
 * Servicio para Medico - Implementa lógica de negocio de médicos veterinarios
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Extiende funcionalidades de UsuarioService (Medico hereda de Usuario)
 * - Contiene validaciones específicas de médicos
 * - Usa MedicoDAO para persistencia
 * - Se conecta con CitaService para validar disponibilidad
 * - Se conecta con HistorialService para registros médicos
 * - Se utiliza desde Controller de Médicos
 * - Validaciones: licencia única, especialidad válida, horarios válidos
 */
public class MedicoService implements IService<Medico> {
    private IDao<Medico> medicoDao;

    public MedicoService(IDao<Medico> medicoDao) {
        this.medicoDao = medicoDao;
    }

    @Override
    public Medico crear(Medico medico) {
        // VALIDACIÓN: Datos obligatorios
        if (medico.getNombre() == null || medico.getNombre().isEmpty()) {
            throw new IllegalArgumentException("El nombre del médico es obligatorio");
        }
        
        if (medico.getLicenciaVeterinaria() == null || medico.getLicenciaVeterinaria().isEmpty()) {
            throw new IllegalArgumentException("La licencia veterinaria es obligatoria");
        }
        
        if (medico.getEspecialidad() == null || medico.getEspecialidad().isEmpty()) {
            throw new IllegalArgumentException("La especialidad es obligatoria");
        }
        
        if (medico.getHoraInicio() == null || medico.getHoraFin() == null) {
            throw new IllegalArgumentException("Debe especificar horario de atención");
        }
        
        // VALIDACIÓN: Licencia única
        List<Medico> todos = medicoDao.findAll();
        for (Medico m : todos) {
            if (m.getLicenciaVeterinaria().equals(medico.getLicenciaVeterinaria())) {
                throw new IllegalArgumentException("Ya existe un médico con esa licencia");
            }
        }
        
        medico.setActivo(true);
        medico.setRol("MEDICO");
        return medicoDao.save(medico);
    }

    @Override
    public Medico obtenerPorId(Long id) {
        Medico medico = medicoDao.findById(id);
        if (medico == null) {
            throw new IllegalArgumentException("Médico no encontrado");
        }
        return medico;
    }

    @Override
    public List<Medico> obtenerTodos() {
        return medicoDao.findAll();
    }

    @Override
    public Medico actualizar(Medico medico) {
        // VALIDACIÓN: Verificar que existe
        Medico existente = medicoDao.findById(medico.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Médico no encontrado");
        }
        
        // No permitir cambiar licencia
        if (!existente.getLicenciaVeterinaria().equals(medico.getLicenciaVeterinaria())) {
            throw new IllegalArgumentException("No se puede cambiar la licencia veterinaria");
        }
        
        return medicoDao.update(medico);
    }

    @Override
    public boolean eliminar(Long id) {
        Medico medico = medicoDao.findById(id);
        if (medico == null) {
            return false;
        }
        // Soft delete: marcar como inactivo
        medico.setActivo(false);
        medicoDao.update(medico);
        return true;
    }

    /**
     * Obtiene todos los médicos activos y disponibles
     * CONEXIÓN: Se usa al agendar citas para mostrar médicos disponibles
     * @return Lista de médicos activos
     */
    public List<Medico> obtenerActivos() {
        List<Medico> todos = medicoDao.findAll();
        return todos.stream()
                .filter(m -> m.getActivo() != null && m.getActivo())
                .toList();
    }

    /**
     * Obtiene médicos por especialidad
     * CONEXIÓN: Se usa para filtrar médicos según especialidad requerida
     * @param especialidad Tipo de especialidad (Cirugía, Odontología, etc.)
     * @return Lista de médicos con esa especialidad
     */
    public List<Medico> obtenerPorEspecialidad(String especialidad) {
        List<Medico> todos = medicoDao.findAll();
        return todos.stream()
                .filter(m -> m.getEspecialidad().equalsIgnoreCase(especialidad) && 
                            (m.getActivo() == null || m.getActivo()))
                .toList();
    }

    /**
     * Valida si un médico está disponible en un horario específico
     * CONEXIÓN: Se usa desde CitaService para validar disponibilidad
     * @param medicoId ID del médico
     * @param horaConsulta Hora en formato HH:mm
     * @return true si está disponible en ese horario
     */
    public boolean validarDisponibilidadHoraria(Long medicoId, String horaConsulta) {
        Medico medico = obtenerPorId(medicoId);
        
        // Comparar con horaInicio y horaFin
        // Formato esperado: "08:00" - "18:00"
        if (horaConsulta.compareTo(medico.getHoraInicio()) >= 0 && 
            horaConsulta.compareTo(medico.getHoraFin()) <= 0) {
            return true;
        }
        
        return false;
    }
}

