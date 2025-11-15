package com.mindmeet.dao;

import com.mindmeet.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Clase base abstracta para todos los DAOs del sistema.
 * Proporciona funcionalidad común de acceso a datos y manejo de conexiones.
 * Implementa el patrón Template Method para operaciones CRUD.
 * 
 * @author Equipo MindMeet - Deloitte Colombia
 * @version 1.0
 * @since 2025-03-15
 */
public abstract class BaseDAO {
    
    // Logger para registro de operaciones
    private static final Logger LOGGER = Logger.getLogger(BaseDAO.class.getName());
    
    // Conexión a base de datos
    protected Connection connection;
    
    // Nombre de la tabla (debe ser definido por subclases)
    protected String nombreTabla;
    
    /**
     * Constructor que inicializa la conexión a la base de datos.
     */
    protected BaseDAO() {
        try {
            this.connection = DatabaseConnection.getInstance().getConnection();
            LOGGER.log(Level.INFO, "Conexión establecida para DAO: {0}", 
                      this.getClass().getSimpleName());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error al establecer conexión en BaseDAO", e);
            throw new RuntimeException("Error al conectar con la base de datos", e);
        }
    }
    
    /**
     * Obtiene la conexión activa a la base de datos.
     * 
     * @return Connection objeto de conexión JDBC
     * @throws SQLException si hay error al obtener la conexión
     */
    protected Connection obtenerConexion() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DatabaseConnection.getInstance().getConnection();
            LOGGER.log(Level.INFO, "Reconexión establecida para {0}", 
                      this.getClass().getSimpleName());
        }
        return connection;
    }
    
    /**
     * Verifica si la conexión está activa.
     * 
     * @return true si la conexión está abierta y válida
     */
    protected boolean isConexionActiva() {
        try {
            return connection != null && !connection.isClosed() && connection.isValid(2);
        } catch (SQLException e) {
            LOGGER.log(Level.WARNING, "Error al verificar conexión", e);
            return false;
        }
    }
    
    /**
     * Cierra la conexión a la base de datos de forma segura.
     * Este método debe ser llamado cuando ya no se necesita el DAO.
     */
    protected void cerrarConexion() {
        if (connection != null) {
            try {
                if (!connection.isClosed()) {
                    connection.close();
                    LOGGER.log(Level.INFO, "Conexión cerrada para {0}", 
                              this.getClass().getSimpleName());
                }
            } catch (SQLException e) {
                LOGGER.log(Level.WARNING, "Error al cerrar conexión", e);
            }
        }
    }
    
    /**
     * Inicia una transacción en la base de datos.
     * Desactiva el auto-commit para permitir rollback manual.
     * 
     * @throws SQLException si hay error al iniciar la transacción
     */
    protected void iniciarTransaccion() throws SQLException {
        Connection conn = obtenerConexion();
        if (conn.getAutoCommit()) {
            conn.setAutoCommit(false);
            LOGGER.log(Level.FINE, "Transacción iniciada");
        }
    }
    
    /**
     * Confirma (commit) la transacción actual.
     * 
     * @throws SQLException si hay error al confirmar la transacción
     */
    protected void confirmarTransaccion() throws SQLException {
        Connection conn = obtenerConexion();
        if (!conn.getAutoCommit()) {
            conn.commit();
            LOGGER.log(Level.FINE, "Transacción confirmada");
            conn.setAutoCommit(true);
        }
    }
    
    /**
     * Revierte (rollback) la transacción actual.
     * Útil cuando ocurre un error durante operaciones múltiples.
     */
    protected void revertirTransaccion() {
        try {
            Connection conn = obtenerConexion();
            if (!conn.getAutoCommit()) {
                conn.rollback();
                LOGGER.log(Level.WARNING, "Transacción revertida");
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            LOGGER.log(Level.SEVERE, "Error al revertir transacción", e);
        }
    }
    
    /**
     * Registra una operación exitosa en el log.
     * 
     * @param operacion Nombre de la operación realizada
     * @param detalles Detalles adicionales de la operación
     */
    protected void registrarOperacionExitosa(String operacion, String detalles) {
        LOGGER.log(Level.INFO, "{0} - Operación: {1} - Detalles: {2}", 
                  new Object[]{this.getClass().getSimpleName(), operacion, detalles});
    }
    
    /**
     * Registra un error en el log.
     * 
     * @param operacion Nombre de la operación que falló
     * @param error Excepción que causó el error
     */
    protected void registrarError(String operacion, Exception error) {
        LOGGER.log(Level.SEVERE, 
                  String.format("%s - Error en operación: %s", 
                               this.getClass().getSimpleName(), operacion), 
                  error);
    }
    
    /**
     * Valida que un objeto no sea null.
     * 
     * @param objeto Objeto a validar
     * @param nombreObjeto Nombre del objeto para el mensaje de error
     * @throws IllegalArgumentException si el objeto es null
     */
    protected void validarNoNulo(Object objeto, String nombreObjeto) {
        if (objeto == null) {
            String mensaje = String.format("%s no puede ser null", nombreObjeto);
            LOGGER.log(Level.WARNING, mensaje);
            throw new IllegalArgumentException(mensaje);
        }
    }
    
    /**
     * Valida que un ID sea válido (mayor que 0).
     * 
     * @param id ID a validar
     * @param nombreEntidad Nombre de la entidad para el mensaje de error
     * @throws IllegalArgumentException si el ID no es válido
     */
    protected void validarIdValido(int id, String nombreEntidad) {
        if (id <= 0) {
            String mensaje = String.format("ID inválido para %s: %d", nombreEntidad, id);
            LOGGER.log(Level.WARNING, mensaje);
            throw new IllegalArgumentException(mensaje);
        }
    }
    
    /**
     * Valida que una cadena no esté vacía o solo con espacios.
     * 
     * @param cadena Cadena a validar
     * @param nombreCampo Nombre del campo para el mensaje de error
     * @throws IllegalArgumentException si la cadena está vacía
     */
    protected void validarCadenaNoVacia(String cadena, String nombreCampo) {
        if (cadena == null || cadena.trim().isEmpty()) {
            String mensaje = String.format("%s no puede estar vacío", nombreCampo);
            LOGGER.log(Level.WARNING, mensaje);
            throw new IllegalArgumentException(mensaje);
        }
    }
    
    /**
     * Obtiene el nombre de la tabla asociada a este DAO.
     * 
     * @return Nombre de la tabla
     */
    protected String getNombreTabla() {
        return nombreTabla;
    }
    
    /**
     * Establece el nombre de la tabla para este DAO.
     * 
     * @param nombreTabla Nombre de la tabla
     */
    protected void setNombreTabla(String nombreTabla) {
        this.nombreTabla = nombreTabla;
    }
}