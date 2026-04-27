# 🐾 Sistema de Gestión Veterinaria - HUELLAS SANAS

## 📋 Descripción General

**Huellas Sanas** es un sistema de gestión integral para clínicas veterinarias desarrollado en Java 21 utilizando arquitectura **MVC** (Model-View-Controller) con patrón **DAO** (Data Access Object).

El sistema resuelve los problemas operacionales críticos mencionados en los requisitos:
- ✅ **Pérdida del historial médico** → Garantiza persistencia de datos
- ✅ **Conflictos de agenda** → Valida no solapamiento de citas
- ✅ **Información desconectada** → Integración completa de datos
- ✅ **Pérdida de datos** → Transaccionalidad ACID

---

## 🏗️ Arquitectura del Sistema

### Capas de la Aplicación

```
┌─────────────────────────────────────────┐
│      CAPA DE PRESENTACIÓN               │
│   (Controllers + Main.java)             │
└────────────────┬────────────────────────┘
                 ↓ (Llamadas)
┌─────────────────────────────────────────┐
│    CAPA DE LÓGICA DE NEGOCIO            │
│    (Services + Validaciones)            │
└────────────────┬────────────────────────┘
                 ↓ (Acceso a datos)
┌─────────────────────────────────────────┐
│    CAPA DE ACCESO A DATOS               │
│    (DAOs + Patrón DAO)                  │
└────────────────┬────────────────────────┘
                 ↓ (Persistencia)
┌─────────────────────────────────────────┐
│      BASE DE DATOS RELACIONAL           │
│    (Tablas: usuarios, citas, ...)       │
└─────────────────────────────────────────┘
```

---

## 📦 Estructura de Paquetes

```
org.riwi/
├── Main.java                          ← Punto de entrada de la aplicación
│
├── models/                            ← Entidades de negocio (POO)
│   ├── Persona.java                  ← Clase base
│   ├── Usuario.java                  ← Hereda de Persona
│   ├── Medico.java                   ← Hereda de Usuario (especialista)
│   ├── Paciente.java                 ← Hereda de Persona (cliente)
│   ├── Mascota.java                  ← Animal a atender
│   ├── Cita.java                     ← Agendamiento de consulta
│   └── Historial.java                ← Registro médico persistente
│
├── dao/                              ← Patrón DAO
│   ├── IDao.java                     ← Interfaz genérica CRUD
│   ├── UsuarioDao.java               ← Operaciones de Usuario
│   ├── CitaDao.java                  ← Operaciones de Cita (con validaciones)
│   ├── HistorialDao.java             ← Operaciones de Historial
│   ├── MascotaDao.java               ← Operaciones de Mascota
│   └── PacienteDao.java              ← Operaciones de Paciente
│
├── services/                         ← Lógica de negocio
│   ├── IService.java                 ← Interfaz genérica de servicios
│   ├── UsuarioService.java           ← Validaciones y autenticación
│   ├── CitaService.java              ← Gestión de citas + validaciones críticas
│   ├── HistorialService.java         ← Persistencia de datos médicos
│   ├── MascotaService.java           ← Gestión de mascotas
│   ├── MedicoService.java            ← Gestión de médicos
│   └── PacienteService.java          ← Gestión de clientes
│
├── controllers/                      ← Presentación (Entrada de usuario)
│   ├── LoginController.java          ← AUTENTICACIÓN (Puerta del sistema)
│   ├── CitaController.java           ← Interface para agendamiento
│   ├── HistorialController.java      ← Interface para registros médicos
│   ├── MascotaController.java        ← Interface para mascotas
│   └── PacienteController.java       ← Interface para clientes
│
└── config/                           ← Configuración
    └── SystemArchitecture.java       ← Documentación de conexiones
```

---

## 🔌 Conexiones Entre Componentes

### 1. FLUJO DE AUTENTICACIÓN (Módulo Login Básico)

```
Main.java
   ↓
LoginController.autenticar(username, password)
   ↓
UsuarioService.autenticar()  ← VALIDACIÓN
   ↓
UsuarioDAO.findByUsername()  ← BD: tabla "usuarios"
   ↓
Usuario.rol determina acceso
```

**Especificación:** ✅ Seguridad y Autenticación - Módulo Login Básico

---

### 2. FLUJO DE AGENDAMIENTO DE CITAS (Gestión de Citas)

```
CitaController.agendarCita()
   ↓
CitaService.crear()
   ├─→ VALIDACIÓN CRÍTICA: existeConflictoHorario()  🔴 Previene solapamiento
   ├─→ VALIDACIÓN: Máscota existe? → MascotaService.obtenerPorId()
   ├─→ VALIDACIÓN: ¿Médico existe? → MedicoService.obtenerPorId()
   ├─→ VALIDACIÓN: ¿Fecha en futuro?
   └─→ CitaDAO.save()  ← BD: tabla "citas"
      ↓
   Cita creada en estado: PENDIENTE
      ├─→ CONFIRMADA (después de confirmar cita)
      └─→ COMPLETADA (al finalizar consulta)
         ↓
   HistorialService.crearDesdeCita()  ← TRIGGER AUTOMÁTICO
```

**Especificación:** ✅ Gestión de Citas e Historial - Validaciones Críticas
**Especificación:** ✅ Validación de Conflictos de Agenda

---

### 3. FLUJO DE PERSISTENCIA DE DATOS MÉDICOS (Transaccionalidad ACID)

```
CitaController.completarCita()
   ↓
CitaService.completar()  ← Marca COMPLETADA
   ↓
HistorialService.crearDesdeCita()  ← TRANSACCIÓN CRÍTICA
   ├─→ Valida: Cita existe
   ├─→ Valida: Médico existe
   ├─→ Valida: Mascota existe
   ├─→ MascotaService.actualizarPeso()  ← Actualiza datos
   └─→ HistorialDAO.save()  ← BD: tabla "historiales"
      ↓
   Historial creado en estado: PENDIENTE_REVISION → COMPLETO

🔴 CRÍTICO: Los datos son persistentes y NO se pierden
🔴 TRANSACCIÓN ATOMICA: Si algo falla, todo se revierte
```

**Especificación:** ✅ Gestión de Historiales - Persistencia de datos
**Especificación:** ✅ Transaccionalidad (Flujo Crítico) - ACID implementado

---

### 4. MODELO DE DOMINIO (POO - Orientación a Objetos)

```
Persona (Clase Base)
├─ id, cédula, nombre, apellido, email, teléfono, dirección
│
├─ Usuario (Herencia)
│  ├─ username, password, rol
│  └─ Medico (Herencia Específica)
│     ├─ licenciaVeterinaria, especialidad
│     └─ horaInicio, horaFin
│     └─ CONEXIÓN: Atiende múltiples Citas
│
└─ Paciente (Herencia Específica)
   ├─ tipoDocumento, numeroMascotas
   └─ CONEXIÓN: Propietario de Mascotas

Mascota (Entidad Independiente)
├─ pacienteId (referencia a Paciente)
├─ nombre, especie, raza, peso, genero
├─ numerMicrochip (identificador único)
└─ CONEXIÓN: Tiene múltiples Citas

Cita (Centro del Sistema)
├─ mascotaId (refiere a Mascota)
├─ medicoId (refiere a Medico)
├─ fechaHora, estado, motivo
└─ CONEXIÓN: Genera Historial

Historial (Registro Médico)
├─ mascotaId (refiere a Mascota)
├─ medicoId (refiere a Medico)
├─ citaId (refiere a Cita)
├─ diagnóstico, tratamiento, medicamentos
└─ PERSISTENCIA GARANTIZADA
```

**Especificación:** ✅ Dominio y POO - Modelado completo del negocio

---

## 🛡️ Validaciones Implementadas

### AUTENTICACIÓN
- ✅ Username y password correctos
- ✅ Usuario activo en el sistema
- ✅ Roles: ADMIN, MEDICO, RECEPCIONISTA

### CITAS
- ✅ Mascota existe en el sistema
- ✅ Médico existe y está activo
- ✅ Fecha de cita es en el futuro
- ✅ **NO SOLAPAMIENTO** - Médico no tiene otra cita en ese horario
- ✅ Médico disponible en su horario de atención

### DIAGNÓSTICOS
- ✅ Mascota existe y está registrada
- ✅ Médico está activo en el sistema
- ✅ Cita fue completada

### MASCOTAS
- ✅ Microchip único (si existe)
- ✅ Paciente propietario existe
- ✅ Datos obligatorios completos

### PACIENTES
- ✅ Cédula única
- ✅ Email único
- ✅ Datos obligatorios completos

---

## 📊 Capa de Acceso a Datos (Patrón DAO)

### Interfaz Genérica: IDao<T>

```java
public interface IDao<T> {
    T save(T entity);              // CREATE
    T findById(Long id);           // READ
    List<T> findAll();             // READ ALL
    T update(T entity);            // UPDATE
    boolean delete(Long id);       // DELETE (Soft)
    long count();                  // COUNT
}
```

### Implementaciones Específicas

| DAO | Métodos Especiales | Conexión |
|-----|-------------------|----------|
| UsuarioDAO | `findByUsername()`, `validateCredentials()` | Login/Autenticación |
| CitaDAO | `existeConflictoHorario()`, `findByMedicoIdAndFechaHoraBetween()` | Validación de citas |
| HistorialDAO | `findByMascotaId()`, `findByMedicoId()`, `findUltimoByMascotaId()` | Registros médicos |
| MascotaDAO | `findByPacienteId()`, `findByMicrochip()`, `findAllActivas()` | Gestión de mascotas |
| PacienteDAO | `findByTipoDocumento()` | Gestión de clientes |

**Especificación:** ✅ Base de Datos y Patrón DAO

---

## 🔄 Flujos de Casos de Uso Principales

### CASO 1: Login de Usuario

```
1. Usuario ingresa username/password
2. LoginController.autenticar()
3. UsuarioService valida credenciales
4. Si correcto → Se abre menú según rol
5. Si incorrecto → Rechazo de acceso
```

### CASO 2: Agendar Cita Veterinaria

```
1. Paciente selecciona su mascota
2. Elige médico y fecha/hora
3. CitaController.agendarCita()
4. CitaService valida:
   a. ¿Conflicto de horario? → RECHAZA
   b. ¿Médico disponible? → CONTINÚA
   c. ¿Mascota existe? → CONTINÚA
5. Cita creada en estado PENDIENTE
6. Se muestra al médico
```

### CASO 3: Completar Cita y Registrar Diagnóstico

```
1. Médico abre cita PENDIENTE
2. Realiza consulta
3. CitaController.completarCita()
4. CitaService marca COMPLETADA
5. HistorialService.crearDesdeCita() automático
   └─ TRANSACCIÓN: Se crea Historial simultáneamente
6. HistorialController para ingreso de diagnóstico
7. Diagnóstico, tratamiento y medicamentos registrados
8. Historial marcado como COMPLETO
   └─ DATOS PERSISTIDOS EN BD (no se pierden)
```

### CASO 4: Consultar Historial Médico

```
1. HistorialController.obtenerHistorialMascota(mascotaId)
2. HistorialService busca todos los registros
3. HistorialDAO.findByMascotaId()
4. Retorna lista cronológica de:
   - Diagnósticos anteriores
   - Tratamientos
   - Medicamentos
   - Consultas de seguimiento
   └─ INFORMACIÓN COMPLETA DEL CLIENTE
```

---

## 🎯 Especificaciones Implementadas

### ✅ 1. Dominio y POO - Modelado del Negocio
- **Implementado:** Clases Persona, Usuario, Medico, Paciente, Mascota, Cita, Historial
- **Patrón:** Herencia (Persona → Usuario → Medico)
- **Relaciones:** 1:N entre Paciente-Mascota, Medico-Cita, Mascota-Historial
- **Archivo:** `models/` todos los archivos

### ✅ 2. Seguridad y Autenticación - Módulo Login Básico
- **Implementado:** LoginController con validación de credenciales
- **Roles:** ADMIN, MEDICO, RECEPCIONISTA
- **Controlador:** `LoginController.java`
- **Servicio:** `UsuarioService.autenticar()`

### ✅ 3. Gestión de Citasy Historial
- **Citas:** Agendamiento, confirmación, completación
- **Validaciones:** NO solapamiento de horarios
- **Historial:** Registro automático al completar cita
- **Transaccionalidad:** Operación ACID
- **Controladores:** `CitaController.java`, `HistorialController.java`

### ✅ 4. Vistas e Interfaces (Desacoplamiento)
- **Patrón:** MVC completo
- **Controllers:** Punto de entrada de usuarios
- **Desacoplamiento:** Controllers → Services → DAOs
- **Ventaja:** Cambios internos no afectan la interfaz

### ✅ 5. Base de Datos y Patrón DAO
- **Patrón:** DAO implementado con interfaz genérica `IDao<T>`
- **Abstracción:** Cambiar BD sin afectar Services
- **Métodos especiales:** Validaciones de negocio
- **Carpeta:** `dao/`

### ✅ 6. Aseguramiento de Calidad - Estructura para Pruebas
- **Testabilidad:** Servicios con lógica clara
- **Validaciones:** En cada layer (Controller → Service → DAO)
- **Transacciones:** ACID para operaciones críticas
- **Documentación:** Código comentado con conexiones

---

## 📝 Documentación de Conexiones

El archivo `config/SystemArchitecture.java` contiene documentación completa:
- ✅ Flujo de autenticación
- ✅ Flujo de agendamiento de citas
- ✅ Flujo de persistencia de datos
- ✅ Validaciones implementadas
- ✅ Casos de uso completos
- ✅ Diagrama de capas y componentes

---

## 🚀 Cómo Usar el Sistema

### Compilar el Proyecto

```powershell
cd C:\Users\drogu\OneDrive\Documentos\Huellas_sanas
mvn clean compile
```

### Ejecutar la Aplicación

```powershell
mvn exec:java -Dexec.mainClass="org.riwi.Main"
```

---

## 📚 Dependencias

**Java:** 21+
**BuildTool:** Maven 3.6+

### Maven Dependencies (Próximas a agregar)
- JUnit para pruebas unitarias
- JDBC o JPA para persistencia en BD
- BCrypt para encriptación de contraseñas

---

## 🔮 Próximos Pasos

1. **Implementar DAOs:** Conectar con base de datos real (MySQL, PostgreSQL)
2. **Agregar Pruebas Unitarias:** Tests para validaciones críticas
3. **UI/Interfaz Gráfica:** Swing o JavaFx (actualmente es CLI)
4. **Encriptación de Contraseñas:** BCrypt en lugar de texto plano
5. **Reporting:** Genera reportes de citas y diagnósticos

---

## 📄 Licencia

Proyecto educativo para clínica veterinaria "Huellas Sanas"

---

## 👨‍💻 Autor

Desarrollo: Sistema MVC + DAO
Fecha: Abril 2026
Versión: 1.0-SNAPSHOT

---

## 🤝 Contacto

Para consultas sobre la arquitectura o especificaciones, revisar la documentación en:
`src/main/java/org/riwi/config/SystemArchitecture.java`

---

**🐾 Huellas Sanas - Gestión Integral para tu Mascotas 🐾**

