# 📐 Estándares de Codificación - MindMeet

## 🎯 Convenciones de Nomenclatura Java

### 📦 Paquetes (Packages)
- **Formato:** Todo en minúsculas, sin guiones bajos
- **Convención:** `com.empresa.proyecto.modulo`
- **Ejemplos:**
  ```java
  com.mindmeet.model
  com.mindmeet.dao
  com.mindmeet.controller
  com.mindmeet.service
  com.mindmeet.util
  com.mindmeet.exception
  ```

### 🏛️ Clases e Interfaces
- **Formato:** PascalCase (primera letra mayúscula)
- **Sustantivos descriptivos**
- **Interfaces:** Pueden terminar en -able, -Service, -DAO
- **Ejemplos:**
  ```java
  Usuario
  Reunion
  Participante
  UsuarioDAO
  ReunionService
  DatabaseConnection
  AuthenticationFilter
  ```

### 🔧 Métodos
- **Formato:** camelCase (primera letra minúscula)
- **Verbos de acción + sustantivo**
- **CRUD:** crear, obtener, actualizar, eliminar
- **Getters/Setters:** get/set + nombrePropiedad
- **Booleanos:** is/has/can + adjetivo
- **Ejemplos:**
  ```java
  crearUsuario()
  obtenerPorId()
  actualizarReunion()
  eliminarParticipante()
  getNombre()
  setEmail()
  isActivo()
  hasPermisos()
  validarCredenciales()
  ```

### 📊 Variables
- **Formato:** camelCase
- **Sustantivos descriptivos**
- **Constantes:** MAYUSCULAS_CON_GUION_BAJO
- **Variables privadas:** Sin prefijos especiales
- **Ejemplos:**
  ```java
  // Variables locales y de instancia
  String nombreCompleto;
  int cantidadReuniones;
  Date fechaInicio;
  List<Usuario> listaUsuarios;
  
  // Constantes
  private static final String DB_URL = "jdbc:mysql://localhost:3306/mindmeet";
  private static final int MAX_INTENTOS_LOGIN = 3;
  public static final String FORMATO_FECHA = "yyyy-MM-dd";
  
  // Parámetros
  public void crearReunion(String titulo, Date fechaInicio, int duracion) { }
  ```

### 🔢 Otros Elementos
- **Enums:** PascalCase
- **Valores de Enum:** MAYUSCULAS_CON_GUION_BAJO
- **Excepciones personalizadas:** Terminar en Exception
- **Ejemplos:**
  ```java
  public enum EstadoReunion {
      PROGRAMADA,
      EN_CURSO,
      FINALIZADA,
      CANCELADA
  }
  
  public class UsuarioNoEncontradoException extends Exception { }
  ```

---

## 📋 Estructura de Paquetes del Proyecto

```
com.mindmeet/
├── model/                      # Modelos de dominio (POJOs)
│   ├── Usuario.java
│   ├── Reunion.java
│   ├── Participante.java
│   ├── Documento.java
│   └── Accion.java
│
├── dao/                        # Data Access Objects (CRUD)
│   ├── UsuarioDAO.java
│   ├── ReunionDAO.java
│   ├── ParticipanteDAO.java
│   ├── DocumentoDAO.java
│   └── BaseDAO.java           # Clase base con métodos comunes
│
├── service/                    # Lógica de negocio
│   ├── UsuarioService.java
│   ├── ReunionService.java
│   ├── AuthenticationService.java
│   └── TranscripcionService.java
│
├── controller/                 # Servlets controladores
│   ├── LoginServlet.java
│   ├── RegistroServlet.java
│   ├── ReunionServlet.java
│   └── DashboardServlet.java
│
├── util/                       # Utilidades y helpers
│   ├── DatabaseConnection.java
│   ├── DateUtil.java
│   ├── StringUtil.java
│   └── ValidationUtil.java
│
├── filter/                     # Filtros HTTP
│   ├── AuthenticationFilter.java
│   └── EncodingFilter.java
│
├── exception/                  # Excepciones personalizadas
│   ├── DatabaseException.java
│   ├── UsuarioNoEncontradoException.java
│   └── ReunionNoValidaException.java
│
└── config/                     # Configuración
    ├── DatabaseConfig.java
    └── AppConfig.java
```

---

## 🎨 Estándares de Formato

### Indentación
- 4 espacios (no tabs)
- Llaves en línea nueva (estilo Allman) o misma línea (estilo K&R)

### Longitud de Línea
- Máximo 120 caracteres por línea
- Partir líneas largas de manera lógica

### Espaciado
```java
// Correcto
public void metodo(int parametro1, String parametro2) {
    if (condicion) {
        // código
    }
}

// Operadores con espacios
int resultado = a + b * c;
boolean valido = (x > 0) && (y < 10);
```

### Orden de Elementos en Clase
1. Variables estáticas constantes
2. Variables estáticas
3. Variables de instancia
4. Constructores
5. Métodos públicos
6. Métodos protected
7. Métodos privados
8. Getters y Setters (al final)

---

## 📝 Documentación Javadoc

### Clases
```java
/**
 * Representa un usuario en el sistema MindMeet.
 * Esta clase almacena información básica del usuario y gestiona
 * su autenticación y permisos.
 * 
 * @author Equipo MindMeet
 * @version 1.0
 * @since 2025-03-15
 */
public class Usuario {
    // ...
}
```

### Métodos
```java
/**
 * Crea un nuevo usuario en la base de datos.
 * 
 * @param usuario Objeto Usuario con los datos a insertar
 * @return true si la inserción fue exitosa, false en caso contrario
 * @throws DatabaseException si ocurre un error en la base de datos
 * @throws IllegalArgumentException si el usuario es null o inválido
 */
public boolean crearUsuario(Usuario usuario) throws DatabaseException {
    // implementación
}
```

---

## ✅ Buenas Prácticas Implementadas

### 1. Principios SOLID
- **S**ingle Responsibility: Cada clase tiene una única responsabilidad
- **O**pen/Closed: Abierto a extensión, cerrado a modificación
- **L**iskov Substitution: Subtipos reemplazables
- **I**nterface Segregation: Interfaces específicas
- **D**ependency Inversion: Depender de abstracciones

### 2. Patrones de Diseño
- **Singleton:** DatabaseConnection
- **DAO:** Separación de lógica de acceso a datos
- **MVC:** Modelo-Vista-Controlador
- **Factory:** Para crear objetos complejos
- **Builder:** Para objetos con muchos parámetros

### 3. Gestión de Recursos
```java
// Usar try-with-resources
try (Connection conn = DatabaseConnection.getInstance().getConnection();
     PreparedStatement stmt = conn.prepareStatement(sql)) {
    // usar recursos
} catch (SQLException e) {
    // manejar excepción
}
```

### 4. Validaciones
- Validar parámetros en métodos públicos
- Usar excepciones apropiadas
- No retornar null, preferir Optional o colecciones vacías

### 5. Logging
```java
private static final Logger logger = Logger.getLogger(UsuarioDAO.class.getName());

logger.info("Usuario creado exitosamente: " + usuario.getEmail());
logger.warning("Intento de login fallido: " + email);
logger.severe("Error en base de datos: " + e.getMessage());
```

---

## 🔒 Seguridad

### Prevención SQL Injection
```java
// ❌ NUNCA hacer esto
String sql = "SELECT * FROM usuarios WHERE email = '" + email + "'";

// ✅ SIEMPRE usar PreparedStatement
String sql = "SELECT * FROM usuarios WHERE email = ?";
PreparedStatement stmt = conn.prepareStatement(sql);
stmt.setString(1, email);
```

### Manejo de Contraseñas
```java
// Nunca almacenar contraseñas en texto plano
// Usar BCrypt, PBKDF2, o Argon2
import org.mindrot.jbcrypt.BCrypt;

String hashPassword = BCrypt.hashpw(password, BCrypt.gensalt());
boolean isValid = BCrypt.checkpw(password, hashPassword);
```

---

## 📊 Métricas de Calidad

### Complejidad Ciclomática
- Mantener métodos con complejidad < 10
- Refactorizar métodos complejos

### Cobertura de Código
- Objetivo: > 80% de cobertura con tests
- Tests unitarios para toda la lógica de negocio

### Code Smells a Evitar
- Métodos muy largos (> 50 líneas)
- Clases muy grandes (> 500 líneas)
- Código duplicado
- Variables/métodos sin usar
- Magic numbers (usar constantes)

---

## 🛠️ Herramientas Recomendadas

### Control de Calidad
- **Checkstyle:** Verificar estándares de código
- **PMD:** Detectar problemas potenciales
- **FindBugs/SpotBugs:** Encontrar bugs
- **SonarQube:** Análisis completo de calidad

### Versionamiento
- **Git:** Control de versiones
- **GitHub/GitLab:** Repositorio remoto
- **Gitflow:** Estrategia de branching

### Build Tools
- **Maven:** Gestión de dependencias y build
- **Gradle:** Alternativa moderna a Maven

---

## 📚 Referencias

- Oracle Java Code Conventions
- Google Java Style Guide
- Clean Code - Robert C. Martin
- Effective Java - Joshua Bloch