package org.riwi.services;

import org.riwi.dao.HistorialDao;
import org.riwi.models.Historial;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio para Historial - Implementa lógica de negocio de registros médicos
 * 
 * CONEXIÓN CON EL SISTEMA:
 * - Implementa IService<Historial>
 * - CRÍTICO: Garantiza PERSISTENCIA de datos médicos (no se pierden diagnósticos)
 * - TRANSACCIONALIDAD: Cambios en Cita se reflejan en Historial (ACID)
 * - Usa HistorialDAO para persistencia
 * - Se conecta con CitaService cuando se completa una cita
 * - Se conecta con MedicoService para crear registros
 * - Se conecta con MascotaService para actualizar datos (peso, etc.)
 * - Validaciones: integridad de datos, registro completo
 */
public class HistorialService implements IService<Historial> {
    private HistorialDao historialDao;
    private CitaService citaService;
    private MedicoService medicoService;
    private MascotaService mascotaService;

    public HistorialService(HistorialDao historialDao) {
        this.historialDao = historialDao;
    }

    // Setters para inyección de dependencias
    public void setCitaService(CitaService citaService) {
        this.citaService = citaService;
    }

    public void setMedicoService(MedicoService medicoService) {
        this.medicoService = medicoService;
    }

    public void setMascotaService(MascotaService mascotaService) {
        this.mascotaService = mascotaService;
    }

    @Override
    public Historial crear(Historial historial) {
        // VALIDACIÓN: Datos obligatorios
        if (historial.getMascotaId() == null) {
            throw new IllegalArgumentException("El historial debe tener asociada una mascota");
        }
        
        if (historial.getMedicoId() == null) {
            throw new IllegalArgumentException("El historial debe registrar el médico que atendió");
        }
        
        if (historial.getFechaConsulta() == null) {
            throw new IllegalArgumentException("Debe ingresar la fecha de la consulta");
        }
        
        // VALIDACIÓN: Verificar que cita existe (si se proporciona)
        if (historial.getCitaId() != null) {
            try {
                citaService.obtenerPorId(historial.getCitaId());
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("La cita asociada no existe");
            }
        }
        
        // VALIDACIÓN: Verificar que mascota existe
        try {
            mascotaService.obtenerPorId(historial.getMascotaId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("La mascota no existe");
        }
        
        // VALIDACIÓN: Verificar que médico existe
        try {
            medicoService.obtenerPorId(historial.getMedicoId());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("El médico no existe");
        }
        
        // Si el peso se registró, actualizar mascota
        if (historial.getPeso() != null && historial.getPeso() > 0) {
            mascotaService.actualizarPeso(historial.getMascotaId(), historial.getPeso());
        }
        
        historial.setFechaCreacion(LocalDateTime.now());
        historial.setEstadoRegistro("COMPLETO");
        return historialDao.save(historial);
    }

    @Override
    public Historial obtenerPorId(Long id) {
        Historial historial = historialDao.findById(id);
        if (historial == null) {
            throw new IllegalArgumentException("Historial no encontrado");
        }
        return historial;
    }

    @Override
    public List<Historial> obtenerTodos() {
        return historialDao.findAll();
    }

    @Override
    public Historial actualizar(Historial historial) {
        // VALIDACIÓN: Verificar que existe
        Historial existente = historialDao.findById(historial.getId());
        if (existente == null) {
            throw new IllegalArgumentException("Historial no encontrado");
        }
        
        return historialDao.update(historial);
    }

    @Override
    public boolean eliminar(Long id) {
        // IMPORTANTE: Los historiales NO se deben eliminar (son registros médicos)
        // Solo se pueden archivar
        Historial historial = historialDao.findById(id);
        if (historial == null) {
            return false;
        }
        
        // Cambiar estado a ARCHIVADO
        historial.setEstadoRegistro("ARCHIVADO");
        historialDao.update(historial);
        return true;
    }

    /**
     * Obtiene todo el historial médico de una mascota
     * CONEXIÓN: Se usa para ver diagnósticos y tratamientos anteriores
     * @param mascotaId ID de la mascota
     * @return Lista cronológica de historiales de la mascota
     */
    public List<Historial> obtenerHistorialMascota(Long mascotaId) {
        return historialDao.findByMascotaId(mascotaId);
    }

    /**
     * Obtiene historiales registrados por un médico
     * @param medicoId ID del médico
     * @return Lista de historiales creados por ese médico
     */
    public List<Historial> obtenerPorMedico(Long medicoId) {
        return historialDao.findByMedicoId(medicoId);
    }

    /**
     * Obtiene el historial correspondiente a una cita
     * CONEXIÓN: Vincula cita con su registro médico
     * @param citaId ID de la cita
     * @return Historial registrado para esa cita
     */
    public Historial obtenerPorCita(Long citaId) {
        return historialDao.findByCitaId(citaId);
    }

    /**
     * Obtiene historiales en un rango de fechas
     * CONEXIÓN: Se usa para reportes de auditoría
     * @param fechaInicio Fecha de inicio
     * @param fechaFin Fecha de fin
     * @return Lista de historiales en ese período
     */
    public List<Historial> obtenerEnRango(LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        return historialDao.findByFechaConsultaBetween(fechaInicio, fechaFin);
    }

    /**
     * Obtiene historiales con estado de registro específico
     * @param estado Estado del registro (COMPLETO, PENDIENTE_REVISION, ARCHIVADO)
     * @return Lista de historiales con ese estado
     */
    public List<Historial> obtenerPorEstado(String estado) {
        return historialDao.findByEstadoRegistro(estado);
    }

    /**
     * Obtiene el último historial de una mascota
     * CONEXIÓN: Útil para mostrar la última consulta registrada
     * @param mascotaId ID de la mascota
     * @return Último historial registrado o null
     */
    public Historial obtenerUltimoHistorial(Long mascotaId) {
        return historialDao.findUltimoByMascotaId(mascotaId);
    }

    /**
     * Obtiene historiales pendientes de revisión
     * CONEXIÓN: Los médicos pueden ver qué registros necesitan completarse
     * @return Lista de historiales pendientes de revisión
     */
    public List<Historial> obtenerPendientesRevision() {
        return historialDao.findPendientesRevision();
    }

    /**
     * Crea historial automáticamente cuando se completa una cita
     * TRANSACCIONALIDAD CRÍTICA: Garantiza que toda cita completada gen un historial
     * @param citaId ID de la cita completada
     * @param medicoId ID del médico que atendió
     * @param mascotaId ID de la mascota
     * @return Historial creado
     */
    public Historial crearDesdeCita(Long citaId, Long medicoId, Long mascotaId) {
        Historial historial = new Historial();
        historial.setCitaId(citaId);
        historial.setMedicoId(medicoId);
        historial.setMascotaId(mascotaId);
        historial.setFechaConsulta(LocalDateTime.now());
        historial.setEstadoRegistro("PENDIENTE_REVISION");
        
        return crear(historial);
    }

    /**
     * Completa el historial con diagnóstico y tratamiento
     * @param historialId ID del historial
     * @param diagnostico Diagnóstico establecido
     * @param tratamiento Tratamiento recomendado
     * @param medicamentos Medicamentos prescritos
     * @param proxSeguimiento Fecha de próximo seguimiento
     * @return Historial completado
     */
    public Historial completarRegistro(Long historialId, String diagnostico, String tratamiento, 
                                       String medicamentos, LocalDateTime proxSeguimiento) {
        Historial historial = obtenerPorId(historialId);
        
        historial.setDiagnostico(diagnostico);
        historial.setTratamiento(tratamiento);
        historial.setMedicamentos(medicamentos);
        historial.setProxSeguimiento(proxSeguimiento);
        historial.setEstadoRegistro("COMPLETO");
        
        return actualizar(historial);
    }
}

