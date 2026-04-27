package org.riwi.services;

import org.riwi.dao.CitaDao;
import org.riwi.models.Cita;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para Cita - Implementa lógica de negocio de agendamiento
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Implementa IService<Cita>
 * - VALIDACIÓN CRÍTICA: Verifica no solapamiento de citas (Conflictos de Agenda)
 * - TRANSACCIONALIDAD: Garantiza integridad de datos en BD
 * - Usa CitaDAO para persistencia
 * - Se conecta con MedicoService para validar disponibilidad
 * - Se conecta con MascotaService para validar mascota existe
 * - Se conecta con HistorialService cuando cita se completa
 * - Validaciones: horario válido, médico disponible, mascota existe
 */
public class CitaService implements IService<Cita> {
    private CitaDao citaDao;
    private MedicoService medicoService;
    private MascotaService mascotaService;

    public CitaService(CitaDao citaDao) {
        this.citaDao = citaDao;
    }

    // Setter para inyección de dependencias
    public void setMedicoService(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    public void setMascotaService(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @Override
    public Cita crear(Cita cita) {
        // VALIDACIÓN: Datos obligatorios
        if (cita.getMascotaId() == null) {
            throw new IllegalArgumentException("Debe seleccionar una mascota");
        }
        
        if (cita.getMedicoId() == null) {
            throw new IllegalArgumentException("Debe seleccionar un médico");
        }
        
        if (cita.getFechaHora() == null) {
            throw new IllegalArgumentException("Debe ingresar fecha y hora de cita");
        }
        
        if (cita.getMotivo() == null || cita.getMotivo().isEmpty()) {
            throw new IllegalArgumentException("Debe ingresar el motivo de la consulta");
        }
        
        // VALIDACIÓN: La cita debe ser en el futuro
        if (cita.getFechaHora().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("No puede agendar citas en el pasado");
        }
        
        // VALIDACIÓN CRÍTICA: Verificar disponibilidad de médico
        // Conflictos de Agenda: Evita solapamiento de citas
        if (citaDao.existeConflictoHorario(cita.getMedicoId(), cita.getFechaHora(), cita.getDuracionMinutos())) {
            throw new IllegalArgumentException("El médico no está disponible en ese horario. Existe conflicto con otra cita.");
        }
        
        // VALIDACIÓN: Verificar que la mascota existe
        try {
            mascotaService.obtenerPorId(cita.getMascotaId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("La mascota no existe");
        }
        
        // VALIDACIÓN: Verificar que el médico existe
        try {
            medicoService.obtenerPorId(cita.getMedicoId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("El médico no existe");
        }
        
        cita.setEstado("PENDIENTE");
        cita.setFechaCreacion(LocalDateTime.now());
        return citaDao.save(cita);
    }

    @Override
    public Cita obtenerPorId(Long id) {
        Cita cita = citaDao.findById(id);
        if (cita == null) {
            throw new IllegalArgumentException("Cita no encontrada");
        }
        return cita;
    }

    @Override
    public List<Cita> obtenerTodos() {
        return citaDao.findAll();
    }

    @Override
    public Cita actualizar(Cita cita) {
        // VALIDACIÓN: Verificar que existe
        Cita existente = citaDao.findById(cita.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Cita no encontrada");
        }
        
        // VALIDACIÓN: No permitir cambiar fecha de cita completada
        if ("COMPLETADA".equals(existente.getEstado())) {
            throw new IllegalArgumentException("No se puede modificar una cita completada");
        }
		
        // VALIDACIÓN CRÍTICA: Si cambió la fecha/hora, verificar nuevamente conflictos
        if (!existente.getFechaHora().equals(cita.getFechaHora()) || !existente.getMedicoId().equals(cita.getMedicoId())) {
            if (citaDao.existeConflictoHorario(cita.getMedicoId(), cita.getFechaHora(), cita.getDuracionMinutos())) {
                throw new IllegalArgumentException("El médico no está disponible en el nuevo horario");
            }
        }
        
        return citaDao.update(cita);
    }

    @Override
    public boolean eliminar(Long id) {
        Cita cita = citaDao.findById(id);
        if (cita == null) {
            return false;
        }
        // Soft delete: cambiar estado a cancelada
        cita.setEstado("CANCELADA");
        citaDao.update(cita);
        return true;
    }

    /**
     * Obtiene todas las citas de una mascota
     * CONEXIÓN: Se usa para mostrar historial de citas de la mascota
     * @param mascotaId ID de la mascota
     * @return Lista de citas de la mascota
     */
    public List<Cita> obtenerPorMascota(Long mascotaId) {
        return citaDao.findByMascotaId(mascotaId);
    }

    /**
     * Obtiene citas de un médico en una fecha específica
     * @param medicoId ID del médico
     * @param fechaInicio Hora inicio
     * @param fechaFin Hora fin
     * @return Lista de citas en ese período
     */
    public List<Cita> obtenerPorMedicoEnRango(Long medicoId, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return citaDao.findByMedicoIdAndFechaHoraBetween(medicoId, fechaInicio, fechaFin);
    }

    /**
     * Obtiene citas por estado
     * @param estado Estado de cita (PENDIENTE, CONFIRMADA, CANCELADA, COMPLETADA)
     * @return Lista de citas con ese estado
     */
    public List<Cita> obtenerPorEstado(String estado) {
        return citaDao.findByEstado(estado);
    }

    /**
     * Obtiene citas pendientes de un médico
     * CONEXIÓN: Se usa para el dashboard del médico
     * @param medicoId ID del médico
     * @return Lista de citas pendientes
     */
    public List<Cita> obtenerPendientesMedico(Long medicoId) {
        return citaDao.findPendientesByMedicoId(medicoId);
    }

    /**
     * Obtiene citas próximas
     * CONEXIÓN: Se usa para recordatorios y dashboard general
     * @param dias Días a considerar desde hoy
     * @return Lista de citas próximas
     */
    public List<Cita> obtenerProximas(int dias) {
        return citaDao.findProximas(dias);
    }

    /**
     * Confirma una cita
     * @param citaId ID de la cita
     * @return Cita confirmada
     */
    public Cita confirmar(Long citaId) {
        Cita cita = obtenerPorId(citaId);
        cita.setEstado("CONFIRMADA");
        return citaDao.update(cita);
    }

    /**
     * Marca una cita como completada (se realizó la consulta)
     * CONEXIÓN CRÍTICA: Después de esto, HistorialService crea un Historial
     * @param citaId ID de la cita
     * @param observaciones Observaciones de la consulta
     * @return Cita completada
     */
    public Cita completar(Long citaId, String observaciones) {
        Cita cita = obtenerPorId(citaId);
        
        if (!"CONFIRMADA".equals(cita.getEstado()) && !"PENDIENTE".equals(cita.getEstado())) {
            throw new IllegalArgumentException("Solo se pueden completar citas pendientes o confirmadas");
        }
        
        cita.setEstado("COMPLETADA");
        cita.setObservaciones(observaciones);
        return citaDao.update(cita);
    }
}

