package com.mindmeet.dao;

import com.mindmeet.model.Participante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Data Access Object para la entidad Participante.
 * Gestiona la relación muchos-a-muchos entre Usuarios y Reuniones.
 * 
 * @author Equipo MindMeet - Deloitte Colombia
 * @version 1.0
 * @since 2025-03-15
 */
public class ParticipanteDAO extends BaseDAO {
    
    private static final Logger LOGGER = Logger.getLogger(ParticipanteDAO.class.getName());
    
    // Queries SQL
    private static final String SQL_INSERTAR = 
        "INSERT INTO participantes (id_reunion, id_usuario, rol_reunion, asistio) " +
        "VALUES (?, ?, ?, ?)";
    
    private static final String SQL_ACTUALIZAR = 
        "UPDATE participantes SET rol_reunion = ?, asistio = ? WHERE id = ?";
    
    private static final String SQL_ELIMINAR = 
        "DELETE FROM participantes WHERE id = ?";
    
    private static final String SQL_ELIMINAR_POR_REUNION_USUARIO = 
        "DELETE FROM participantes WHERE id_reunion = ? AND id_usuario = ?";
    
    private static final String SQL_OBTENER_POR_ID = 
        "SELECT * FROM participantes WHERE id = ?";
    
    private static final String SQL_OBTENER_POR_REUNION = 
        "SELECT p.*, u.nombre, u.apellido, u.email " +
        "FROM participantes p " +
        "INNER JOIN usuarios u ON p.id_usuario = u.id " +
        "WHERE p.id_reunion = ? " +
        "ORDER BY p.rol_reunion, u.nombre";
    
    private static final String SQL_OBTENER_POR_USUARIO = 
        "SELECT p.*, r.titulo, r.fecha_inicio, r.estado " +
        "FROM participantes p " +
        "INNER JOIN reuniones r ON p.id_reunion = r.id " +
        "WHERE p.id_usuario = ? " +
        "ORDER BY r.fecha_inicio DESC";
    
    private static final String SQL_CONTAR_POR_REUNION = 
        "SELECT COUNT(*) FROM participantes WHERE id_reunion = ?";
    
    private static final String SQL_CONTAR_ASISTENTES = 
        "SELECT COUNT(*) FROM participantes WHERE id_reunion = ? AND asistio = true";
    
    private static final String SQL_EXISTE_PARTICIPANTE = 
        "SELECT COUNT(*) FROM participantes WHERE id_reunion = ? AND id_usuario = ?";
    
    private static final String SQL_MARCAR_ASISTENCIA = 
        "UPDATE participantes SET asistio = ? WHERE id_reunion = ? AND id_usuario = ?";
    
    /**
     * Constructor que inicializa el DAO.
     */
    public ParticipanteDAO() {
        super();
        this.nombreTabla = "participantes";
        LOGGER.log(Level.INFO, "ParticipanteDAO inicializado");
    }
    
    // ==================== CREATE ====================
    
    /**
     * Inserta un nuevo participante en una reunión.
     * 
     * @param participante Datos del participante
     * @return true si se insertó correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean insertar(Participante participante) throws SQLException {
        validarNoNulo(participante, "Participante");
        validarIdValido(participante.getIdReunion(), "Reunión");
        validarIdValido(participante.getIdUsuario(), "Usuario");
        
        // Verificar que no exista ya
        if (existeParticipante(participante.getIdReunion(), participante.getIdUsuario())) {
            LOGGER.log(Level.WARNING, 
                "Intento de agregar participante duplicado - Reunión: {0}, Usuario: {1}", 
                new Object[]{participante.getIdReunion(), participante.getIdUsuario()});
            throw new SQLException("El usuario ya es participante de esta reunión");
        }
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_INSERTAR, 
                                                                  Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, participante.getIdReunion());
            stmt.setInt(2, participante.getIdUsuario());
            stmt.setString(3, participante.getRolReunion());
            stmt.setBoolean(4, participante.isAsistio());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                try (ResultSet keys = stmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        participante.setId(keys.getInt(1));
                    }
                }
                
                registrarOperacionExitosa("INSERTAR", 
                    String.format("Participante agregado - ID: %d, Reunión: %d, Usuario: %d", 
                                 participante.getId(), 
                                 participante.getIdReunion(), 
                                 participante.getIdUsuario()));
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            registrarError("INSERTAR", e);
            throw e;
        }
    }
    
    /**
     * Agrega múltiples participantes a una reunión de forma transaccional.
     * Si falla alguno, se revierten todos.
     * 
     * @param participantes Lista de participantes a agregar
     * @return true si todos se agregaron correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean insertarMultiples(List<Participante> participantes) throws SQLException {
        validarNoNulo(participantes, "Lista de participantes");
        
        if (participantes.isEmpty()) {
            LOGGER.log(Level.WARNING, "Intento de insertar lista vacía de participantes");
            return true;
        }
        
        try {
            iniciarTransaccion();
            
            for (Participante participante : participantes) {
                if (!insertar(participante)) {
                    revertirTransaccion();
                    return false;
                }
            }
            
            confirmarTransaccion();
            registrarOperacionExitosa("INSERTAR_MULTIPLES", 
                String.format("%d participantes agregados", participantes.size()));
            return true;
            
        } catch (SQLException e) {
            revertirTransaccion();
            registrarError("INSERTAR_MULTIPLES", e);
            throw e;
        }
    }
    
    // ==================== READ ====================
    
    /**
     * Obtiene un participante por su ID.
     * 
     * @param id ID del participante
     * @return Participante encontrado o null
     * @throws SQLException si ocurre un error
     */
    public Participante obtenerPorId(int id) throws SQLException {
        validarIdValido(id, "Participante");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_OBTENER_POR_ID)) {
            stmt.setInt(1, id);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearResultSet(rs);
                }
            }
            
            LOGGER.log(Level.INFO, "Participante no encontrado con ID: {0}", id);
            return null;
            
        } catch (SQLException e) {
            registrarError("OBTENER_POR_ID", e);
            throw e;
        }
    }
    
    /**
     * Obtiene todos los participantes de una reunión.
     * 
     * @param idReunion ID de la reunión
     * @return Lista de participantes
     * @throws SQLException si ocurre un error
     */
    public List<Participante> obtenerPorReunion(int idReunion) throws SQLException {
        validarIdValido(idReunion, "Reunión");
        
        List<Participante> participantes = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_OBTENER_POR_REUNION)) {
            stmt.setInt(1, idReunion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Participante p = mapearResultSet(rs);
                    // Datos adicionales del usuario
                    p.setNombreUsuario(rs.getString("nombre") + " " + rs.getString("apellido"));
                    p.setEmailUsuario(rs.getString("email"));
                    participantes.add(p);
                }
            }
            
            registrarOperacionExitosa("OBTENER_POR_REUNION", 
                String.format("Reunión %d - %d participantes", idReunion, participantes.size()));
            return participantes;
            
        } catch (SQLException e) {
            registrarError("OBTENER_POR_REUNION", e);
            throw e;
        }
    }
    
    /**
     * Obtiene todas las reuniones en las que participa un usuario.
     * 
     * @param idUsuario ID del usuario
     * @return Lista de participaciones
     * @throws SQLException si ocurre un error
     */
    public List<Participante> obtenerPorUsuario(int idUsuario) throws SQLException {
        validarIdValido(idUsuario, "Usuario");
        
        List<Participante> participaciones = new ArrayList<>();
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_OBTENER_POR_USUARIO)) {
            stmt.setInt(1, idUsuario);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Participante p = mapearResultSet(rs);
                    // Datos adicionales de la reunión
                    p.setTituloReunion(rs.getString("titulo"));
                    p.setFechaReunion(rs.getTimestamp("fecha_inicio"));
                    p.setEstadoReunion(rs.getString("estado"));
                    participaciones.add(p);
                }
            }
            
            registrarOperacionExitosa("OBTENER_POR_USUARIO", 
                String.format("Usuario %d - %d participaciones", 
                             idUsuario, participaciones.size()));
            return participaciones;
            
        } catch (SQLException e) {
            registrarError("OBTENER_POR_USUARIO", e);
            throw e;
        }
    }
    
    // ==================== UPDATE ====================
    
    /**
     * Actualiza los datos de un participante.
     * 
     * @param participante Participante con datos actualizados
     * @return true si se actualizó correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean actualizar(Participante participante) throws SQLException {
        validarNoNulo(participante, "Participante");
        validarIdValido(participante.getId(), "Participante");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_ACTUALIZAR)) {
            stmt.setString(1, participante.getRolReunion());
            stmt.setBoolean(2, participante.isAsistio());
            stmt.setInt(3, participante.getId());
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                registrarOperacionExitosa("ACTUALIZAR", 
                    String.format("Participante actualizado - ID: %d", participante.getId()));
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            registrarError("ACTUALIZAR", e);
            throw e;
        }
    }
    
    /**
     * Marca la asistencia de un participante.
     * 
     * @param idReunion ID de la reunión
     * @param idUsuario ID del usuario
     * @param asistio true si asistió, false si no
     * @return true si se actualizó correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean marcarAsistencia(int idReunion, int idUsuario, boolean asistio) 
            throws SQLException {
        validarIdValido(idReunion, "Reunión");
        validarIdValido(idUsuario, "Usuario");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_MARCAR_ASISTENCIA)) {
            stmt.setBoolean(1, asistio);
            stmt.setInt(2, idReunion);
            stmt.setInt(3, idUsuario);
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                registrarOperacionExitosa("MARCAR_ASISTENCIA", 
                    String.format("Reunión: %d, Usuario: %d, Asistió: %b", 
                                 idReunion, idUsuario, asistio));
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            registrarError("MARCAR_ASISTENCIA", e);
            throw e;
        }
    }
    
    // ==================== DELETE ====================
    
    /**
     * Elimina un participante por ID.
     * 
     * @param id ID del participante
     * @return true si se eliminó correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean eliminar(int id) throws SQLException {
        validarIdValido(id, "Participante");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_ELIMINAR)) {
            stmt.setInt(1, id);
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                registrarOperacionExitosa("ELIMINAR", 
                    String.format("Participante eliminado - ID: %d", id));
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            registrarError("ELIMINAR", e);
            throw e;
        }
    }
    
    /**
     * Elimina un participante específico de una reunión.
     * 
     * @param idReunion ID de la reunión
     * @param idUsuario ID del usuario
     * @return true si se eliminó correctamente
     * @throws SQLException si ocurre un error
     */
    public boolean eliminarParticipante(int idReunion, int idUsuario) throws SQLException {
        validarIdValido(idReunion, "Reunión");
        validarIdValido(idUsuario, "Usuario");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_ELIMINAR_POR_REUNION_USUARIO)) {
            stmt.setInt(1, idReunion);
            stmt.setInt(2, idUsuario);
            
            int filasAfectadas = stmt.executeUpdate();
            
            if (filasAfectadas > 0) {
                registrarOperacionExitosa("ELIMINAR_PARTICIPANTE", 
                    String.format("Reunión: %d, Usuario: %d", idReunion, idUsuario));
                return true;
            }
            
            return false;
            
        } catch (SQLException e) {
            registrarError("ELIMINAR_PARTICIPANTE", e);
            throw e;
        }
    }
    
    // ==================== CONSULTAS ESPECIALES ====================
    
    /**
     * Cuenta el número de participantes en una reunión.
     * 
     * @param idReunion ID de la reunión
     * @return Número de participantes
     * @throws SQLException si ocurre un error
     */
    public int contarParticipantes(int idReunion) throws SQLException {
        validarIdValido(idReunion, "Reunión");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_CONTAR_POR_REUNION)) {
            stmt.setInt(1, idReunion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
            return 0;
            
        } catch (SQLException e) {
            registrarError("CONTAR_PARTICIPANTES", e);
            throw e;
        }
    }
    
    /**
     * Cuenta el número de asistentes a una reunión.
     * 
     * @param idReunion ID de la reunión
     * @return Número de asistentes
     * @throws SQLException si ocurre un error
     */
    public int contarAsistentes(int idReunion) throws SQLException {
        validarIdValido(idReunion, "Reunión");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_CONTAR_ASISTENTES)) {
            stmt.setInt(1, idReunion);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
            
            return 0;
            
        } catch (SQLException e) {
            registrarError("CONTAR_ASISTENTES", e);
            throw e;
        }
    }
    
    /**
     * Verifica si un usuario es participante de una reunión.
     * 
     * @param idReunion ID de la reunión
     * @param idUsuario ID del usuario
     * @return true si es participante
     * @throws SQLException si ocurre un error
     */
    public boolean existeParticipante(int idReunion, int idUsuario) throws SQLException {
        validarIdValido(idReunion, "Reunión");
        validarIdValido(idUsuario, "Usuario");
        
        try (PreparedStatement stmt = connection.prepareStatement(SQL_EXISTE_PARTICIPANTE)) {
            stmt.setInt(1, idReunion);
            stmt.setInt(2, idUsuario);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
            
            return false;
            
        } catch (SQLException e) {
            registrarError("EXISTE_PARTICIPANTE", e);
            throw e;
        }
    }
    
    // ==================== AUXILIARES ====================
    
    /**
     * Mapea un ResultSet a un objeto Participante.
     * 
     * @param rs ResultSet posicionado
     * @return Participante mapeado
     * @throws SQLException si ocurre un error
     */
    private Participante mapearResultSet(ResultSet rs) throws SQLException {
        Participante p = new Participante();
        p.setId(rs.getInt("id"));
        p.setIdReunion(rs.getInt("id_reunion"));
        p.setIdUsuario(rs.getInt("id_usuario"));
        p.setRolReunion(rs.getString("rol_reunion"));
        p.setAsistio(rs.getBoolean("asistio"));
        p.setFechaAgregado(rs.getTimestamp("fecha_agregado"));
        return p;
    }
}