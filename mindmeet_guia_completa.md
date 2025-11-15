# 📚 Guía de Implementación Completa - MindMeet

## 🎯 Resumen del Módulo

Este módulo implementa un sistema completo de gestión de reuniones con IA, siguiendo las mejores prácticas de desarrollo Java Enterprise y estándares de codificación profesional.

---

## 📦 Estructura del Proyecto

```
MindMeet/
├── src/
│   └── com/
│       └── mindmeet/
│           ├── model/              # 📊 Modelos de Dominio (POJOs)
│           │   ├── Usuario.java
│           │   ├── Reunion.java
│           │   └── Participante.java
│           │
│           ├── dao/                # 💾 Data Access Objects (CRUD)
│           │   ├── BaseDAO.java
│           │   ├── UsuarioDAO.java
│           │   ├── ReunionDAO.java
│           │   └── ParticipanteDAO.java
│           │
│           ├── service/            # 🔧 Lógica de Negocio
│           │   ├── UsuarioService.java
│           │   └── ReunionService.java
│           │
│           ├── controller/         # 🎮 Servlets Controladores
│           │   ├── LoginServlet.java
│           │   ├── RegistroServlet.java
│           │   ├── ReunionServlet.java
│           │   └── BuscarReunionesServlet.java
│           │
│           ├── util/               # 🛠️ Utilidades
│           │   ├── DatabaseConnection.java
│           │   ├── DateUtil.java
│           │   └── ValidationUtil.java
│           │
│           ├── filter/             # 🔒 Filtros HTTP
│           │   ├── AuthenticationFilter.java
│           │   └── EncodingFilter.java
│           │
│           └── exception/          # ⚠️ Excepciones Personalizadas
│               ├── DatabaseException.java
│               └── UsuarioNoEncontradoException.java
│
├── WebContent/
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   ├── views/                 # 📄 Vistas JSP
│   │   └── lib/                   # 📚 Librerías JAR
│   ├── login.html
│   ├── registro.html
│   ├── crear-reunion.html
│   ├── buscar-reuniones.html
│   ├── css/
│   │   └── styles.css
│   └── js/
│       └── main.js
│
├── sql/
│   └── mindmeet_schema.sql
│
├── docs/
│   ├── ESTANDARES_CODIFICACION.md
│   ├── GUIA_FORMULARIOS_HTML_SERVLETS.md
│   └── README.md
│
├── .gitignore
├── pom.xml                        # Maven (si se usa)
└── README.md
```

---

## 🔄 Operaciones CRUD Implementadas

### 1. **UsuarioDAO** - Gestión de Usuarios

#### CREATE (Inserción)
```java
UsuarioDAO usuarioDAO = new UsuarioDAO();

Usuario nuevoUsuario = new Usuario("Juan", "Pérez", "juan@empresa.com", "pass123", "USER");
boolean insertado = usuarioDAO.insertar(nuevoUsuario);

if (insertado) {
    System.out.println("Usuario creado con ID: " + nuevoUsuario.getId());
}
```

#### READ (Consulta)
```java
// Obtener por ID
Optional<Usuario> usuario = usuarioDAO.obtenerPorId(1);
usuario.ifPresent(u -> System.out.println(u.getNombreCompleto()));

// Obtener todos
List<Usuario> todosUsuarios = usuarioDAO.obtenerTodos();

// Obtener solo activos
List<Usuario> usuariosActivos = usuarioDAO.obtenerActivos();

// Buscar por nombre
List<Usuario> resultado = usuarioDAO.buscarPorNombre("Juan");

// Autenticar
Optional<Usuario> autenticado = usuarioDAO.autenticar("juan@empresa.com", "pass123");
```

#### UPDATE (Actualización)
```java
// Actualizar datos
Usuario usuario = usuarioDAO.obtenerPorId(1).get();
usuario.setNombre("Juan Carlos");
usuario.setRol("ADMIN");
boolean actualizado = usuarioDAO.actualizar(usuario);

// Actualizar solo password
boolean passwordActualizada = usuarioDAO.actualizarPassword(1, "nuevaPass456");
```

#### DELETE (Eliminación)
```java
// Eliminación física (permanente)
boolean eliminado = usuarioDAO.eliminar(1);

// Eliminación lógica (recomendado)
boolean desactivado = usuarioDAO.eliminarLogico(1);
```

#### Consultas Especiales
```java
// Verificar si existe email
boolean existe = usuarioDAO.existeEmail("juan@empresa.com");

// Contar usuarios por rol
int cantidadAdmins = usuarioDAO.contarPorRol("ADMIN");
```

---

### 2. **ReunionDAO** - Gestión de Reuniones

#### CREATE
```java
ReunionDAO reunionDAO = new ReunionDAO();

Reunion nuevaReunion = new Reunion();
nuevaReunion.setTitulo("Reunión de Proyecto MindMeet");
nuevaReunion.setDescripcion("Revisión de avances");
nuevaReunion.setFechaInicio(new Date());
nuevaReunion.setIdCreador(1);

boolean creada = reunionDAO.crear(nuevaReunion);
```

#### READ
```java
// Por ID
Reunion reunion = reunionDAO.obtenerPorId(1);

// Por usuario
List<Reunion> misReuniones = reunionDAO.obtenerPorUsuario(1);

// Recientes
List<Reunion> recientes = reunionDAO.obtenerRecientes(10);
```

#### UPDATE
```java
Reunion reunion = reunionDAO.obtenerPorId(1);
reunion.setTitulo("Nuevo título");
reunion.setEstado("FINALIZADA");
boolean actualizada = reunionDAO.actualizar(reunion);

// Finalizar reunión
boolean finalizada = reunionDAO.finalizar(1, new Date());
```

#### DELETE
```java
boolean eliminada = reunionDAO.eliminar(1);
```

#### Consultas Especiales
```java
int cantidadReuniones = reunionDAO.contarPorUsuario(1);
```

---

### 3. **ParticipanteDAO** - Gestión de Participantes

#### CREATE
```java
ParticipanteDAO participanteDAO = new ParticipanteDAO();

// Agregar un participante
Participante p = new Participante(1, 2, "PARTICIPANTE");
boolean agregado = participanteDAO.insertar(p);

// Agregar múltiples (transaccional)
List<Participante> participantes = new ArrayList<>();
participantes.add(new Participante(1, 2, "ORGANIZADOR"));
participantes.add(new Participante(1, 3, "PARTICIPANTE"));
boolean todosAgregados = participanteDAO.insertarMultiples(participantes);
```

#### READ
```java
// Por ID
Participante p = participanteDAO.obtenerPorId(1);

// Todos los participantes de una reunión
List<Participante> participantesReunion = participanteDAO.obtenerPorReunion(1);

// Todas las reuniones de un usuario
List<Participante> participaciones = participanteDAO.obtenerPorUsuario(2);
```

#### UPDATE
```java
Participante p = participanteDAO.obtenerPorId(1);
p.setRolReunion("ORGANIZADOR");
p.setAsistio(true);
boolean actualizado = participanteDAO.actualizar(p);

// Marcar asistencia
boolean marcado = participanteDAO.marcarAsistencia(1, 2, true);
```

#### DELETE
```java
// Por ID
boolean eliminado = participanteDAO.eliminar(1);

// Por reunión y usuario
boolean eliminado = participanteDAO.eliminarParticipante(1, 2);
```

#### Consultas Especiales
```java
// Contar participantes
int totalParticipantes = participanteDAO.contarParticipantes(1);

// Contar asistentes
int asistentes = participanteDAO.contarAsistentes(1);

// Verificar si es participante
boolean esParticipante = participanteDAO.existeParticipante(1, 2);
```

---

## 🎨 Estándares de Codificación Aplicados

### ✅ Nomenclatura

| Elemento | Convención | Ejemplo |
|----------|-----------|---------|
| **Paquetes** | minúsculas | `com.mindmeet.dao` |
| **Clases** | PascalCase | `UsuarioDAO`, `ReunionService` |
| **Métodos** | camelCase | `obtenerPorId()`, `crearUsuario()` |
| **Variables** | camelCase | `nombreCompleto`, `idUsuario` |
| **Constantes** | MAYÚSCULAS_GUION | `SQL_INSERTAR`, `MAX_INTENTOS` |
| **Interfaces** | PascalCase + sufijo | `UsuarioService`, `Validable` |

### ✅ Estructura de Métodos CRUD

```java
// CREATE - Siempre devuelve boolean o el objeto creado
public boolean insertar(Objeto obj) throws SQLException

// READ - Devuelve Optional, Object o List
public Optional<Objeto> obtenerPorId(int id) throws SQLException
public List<Objeto> obtenerTodos() throws SQLException

// UPDATE - Devuelve boolean
public boolean actualizar(Objeto obj) throws SQLException

// DELETE - Devuelve boolean
public boolean eliminar(int id) throws SQLException
```

### ✅ Validaciones

Todas las operaciones incluyen validaciones:

```java
// Validar que no sea null
validarNoNulo(usuario, "Usuario");

// Validar ID válido
validarIdValido(id, "Usuario");

// Validar cadena no vacía
validarCadenaNoVacia(email, "Email");
```

### ✅ Manejo de Excepciones

```java
try {
    // Operación de base de datos
    resultado = stmt.executeUpdate();
    
    // Log de éxito
    registrarOperacionExitosa("INSERTAR", detalles);
    
} catch (SQLException e) {
    // Log de error
    registrarError("INSERTAR", e);
    
    // Propagar excepción
    throw e;
}
```

### ✅ Transacciones

```java
try {
    iniciarTransaccion();
    
    // Múltiples operaciones
    operacion1();
    operacion2();
    operacion3();
    
    confirmarTransaccion();
    
} catch (Exception e) {
    revertirTransaccion();
    throw e;
}
```

---

## 🔒 Seguridad Implementada

### 1. Prevención SQL Injection
```java
// ❌ NUNCA
String sql = "SELECT * FROM usuarios WHERE email = '" + email + "'";

// ✅ SIEMPRE
String sql = "SELECT * FROM usuarios WHERE email = ?";
PreparedStatement stmt = conn.prepareStatement(sql);
stmt.setString(1, email);
```

### 2. Validación de Entrada
- Todos los parámetros son validados
- Uso de `validarNoNulo()`, `validarIdValido()`, `validarCadenaNoVacia()`
- Prevención de valores inválidos

### 3. Gestión de Sesiones
- Timeout de 30 minutos
- HttpOnly cookies
- Validación en cada request (AuthenticationFilter)

### 4. Encoding UTF-8
- EncodingFilter en todas las peticiones
- Previene problemas con caracteres especiales

---

## 🔧 Configuración de Desarrollo

### 1. Configurar Base de Datos

```sql
-- Ejecutar script de creación
mysql -u root -p < sql/mindmeet_schema.sql

-- Verificar tablas
USE mindmeet_db;
SHOW TABLES;
```

### 2. Configurar Conexión

Editar `DatabaseConnection.java`:

```java
private static final String URL = "jdbc:mysql://localhost:3306/mindmeet_db";
private static final String USER = "tu_usuario";
private static final String PASSWORD = "tu_contraseña";
```

### 3. Agregar Dependencias

**Librerías necesarias en `/WEB-INF/lib/`:**
- `mysql-connector-java-8.0.x.jar`
- `jstl-1.2.jar`
- `servlet-api-3.1.jar` (proporcionada por Tomcat)

**O usar Maven (`pom.xml`):**

```xml
<dependencies>
    <dependency>
        <groupId>mysql</groupId>
        <artifactId>mysql-connector-java</artifactId>
        <version>8.0.33</version>
    </dependency>
    <dependency>
        <groupId>javax.servlet</groupId>
        <artifactId>jstl</artifactId>
        <version>1.2</version>
    </dependency>
</dependencies>
```

---

## 🚀 Despliegue

### En Eclipse/IntelliJ IDEA

1. Importar proyecto como "Dynamic Web Project"
2. Configurar Tomcat 9.x
3. Agregar proyecto al servidor
4. Run → Run on Server

### En Tomcat Standalone

1. Compilar proyecto: `mvn clean package`
2. Copiar `MindMeet.war` a `$CATALINA_HOME/webapps/`
3. Iniciar Tomcat: `./bin/startup.sh`
4. Acceder: `http://localhost:8080/MindMeet/`

---

## 🧪 Pruebas

### Prueba Manual de DAOs

```java
public class TestUsuarioDAO {
    public static void main(String[] args) {
        try {
            UsuarioDAO dao = new UsuarioDAO();
            
            // Test CREATE
            Usuario usuario = new Usuario("Test", "Usuario", 
                "test@test.com", "pass123", "USER");
            boolean creado = dao.insertar(usuario);
            System.out.println("Creado: " + creado);
            System.out.println("ID generado: " + usuario.getId());
            
            // Test READ
            Optional<Usuario> encontrado = dao.obtenerPorId(usuario.getId());
            encontrado.ifPresent(System.out::println);
            
            // Test UPDATE
            usuario.setNombre("Test Actualizado");
            boolean actualizado = dao.actualizar(usuario);
            System.out.println("Actualizado: " + actualizado);
            
            // Test DELETE
            boolean eliminado = dao.eliminarLogico(usuario.getId());
            System.out.println("Eliminado: " + eliminado);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
```

### Prueba de Servlets

Usar navegador o Postman:

```
GET http://localhost:8080/MindMeet/login.html
POST http://localhost:8080/MindMeet/login
    email=admin@mindmeet.com
    password=admin123

GET http://localhost:8080/MindMeet/buscar-reuniones?q=proyecto&estado=FINALIZADA
```

---

## 📊 Logging

Todos los DAOs incluyen logging completo:

```java
// Nivel INFO - Operaciones exitosas
LOGGER.log(Level.INFO, "Usuario creado - ID: 1, Email: juan@test.com");

// Nivel WARNING - Situaciones inusuales
LOGGER.log(Level.WARNING, "Intento de login fallido - Email: test@test.com");

// Nivel SEVERE - Errores críticos
LOGGER.log(Level.SEVERE, "Error en base de datos", exception);
```

Configurar logging en `logging.properties`:

```properties
handlers= java.util.logging.ConsoleHandler, java.util.logging.FileHandler

.level= INFO

java.util.logging.ConsoleHandler.level = INFO
java.util.logging.ConsoleHandler.formatter = java.util.logging.SimpleFormatter

java.util.logging.FileHandler.pattern = logs/mindmeet-%u.log
java.util.logging.FileHandler.limit = 50000000
java.util.logging.FileHandler.count = 10
java.util.logging.FileHandler.formatter = java.util.logging.SimpleFormatter
```

---

## 📚 Documentación Adicional

- **Estándares de Codificación:** Ver `ESTANDARES_CODIFICACION.md`
- **Guía de Formularios HTML:** Ver `GUIA_FORMULARIOS_HTML_SERVLETS.md`
- **API Database:** Javadoc generado en `/docs/api/`

---

## 🎓 Conclusión

Este módulo implementa:

✅ **Operaciones CRUD completas** (Create, Read, Update, Delete)  
✅ **Conexión JDBC** con MySQL  
✅ **Estándares de codificación** Java profesional  
✅ **Patrón DAO** para separación de responsabilidades  
✅ **Validaciones** robustas  
✅ **Manejo de excepciones** apropiado  
✅ **Logging** completo  
✅ **Seguridad** (SQL Injection, validaciones)  
✅ **Transacciones** de base de datos  
✅ **Documentación Javadoc**  
✅ **Código limpio** y mantenible  

**Listo para producción** 🚀