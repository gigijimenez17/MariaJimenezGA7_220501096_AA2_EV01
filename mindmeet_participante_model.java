package com.mindmeet.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Objects;

/**
 * Clase que representa la participación de un usuario en una reunión.
 * Implementa la relación muchos-a-muchos entre Usuario y Reunión.
 * 
 * @author Equipo MindMeet - Deloitte Colombia
 * @version 1.0
 * @since 2025-03-15
 */
public class Participante implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // Atributos principales
    private int id;
    private int idReunion;
    private int idUsuario;
    private String rolReunion; // ORGANIZADOR, PARTICIPANTE, OBSERVADOR
    private boolean asistio;
    private Date fechaAgregado;
    
    // Atributos auxiliares (no en BD, para JOIN)
    private String nombreUsuario;
    private String emailUsuario;
    private String tituloReunion;
    private Date fechaReunion;
    private String estadoReunion;
    
    /**
     * Constructor por defecto.
     */
    public Participante() {
        this.fechaAgregado = new Date();
        this.rolReunion = "PARTICIPANTE";
        this.asistio = false;
    }
    
    /**
     * Constructor con parámetros principales.
     * 
     * @param idReunion ID de la reunión
     * @param idUsuario ID del usuario
     * @param rolReunion Rol en la reunión
     */
    public Participante(int idReunion, int idUsuario, String rolReunion) {
        this();
        this.idReunion = idReunion;
        this.idUsuario = idUsuario;
        this.rolReunion = rolReunion;
    }
    
    // ==================== GETTERS Y SETTERS ====================
    
    /**
     * Obtiene el ID del participante.
     * @return ID del participante
     */
    public int getId() {
        return id;
    }
    
    /**
     * Establece el ID del participante.
     * @param id ID a establecer
     */
    public void setId(int id) {
        this.id = id;
    }
    
    /**
     * Obtiene el ID de la reunión.
     * @return ID de la reunión
     */
    public int getIdReunion() {
        return idReunion;
    }
    
    /**
     * Establece el ID de la reunión.
     * @param idReunion ID de la reunión
     */
    public void setIdReunion(int idReunion) {
        this.idReunion = idReunion;
    }
    
    /**
     * Obtiene el ID del usuario.
     * @return ID del usuario
     */
    public int getIdUsuario() {
        return idUsuario;
    }
    
    /**
     * Establece el ID del usuario.
     * @param idUsuario ID del usuario
     */
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }
    
    /**
     * Obtiene el rol del participante en la reunión.
     * @return Rol (ORGANIZADOR, PARTICIPANTE, OBSERVADOR)
     */
    public String getRolReunion() {
        return rolReunion;
    }
    
    /**
     * Establece el rol del participante.
     * @param rolReunion Rol a establecer
     */
    public void setRolReunion(String rolReunion) {
        this.rolReunion = rolReunion;
    }
    
    /**
     * Verifica si el participante asistió a la reunión.
     * @return true si asistió
     */
    public boolean isAsistio() {
        return asistio;
    }
    
    /**
     * Establece si el participante asistió.
     * @param asistio true si asistió
     */
    public void setAsistio(boolean asistio) {
        this.asistio = asistio;
    }
    
    /**
     * Obtiene la fecha en que fue agregado.
     * @return Fecha de agregado
     */
    public Date getFechaAgregado() {
        return fechaAgregado;
    }
    
    /**
     * Establece la fecha de agregado.
     * @param fechaAgregado Fecha a establecer
     */
    public void setFechaAgregado(Date fechaAgregado) {
        this.fechaAgregado = fechaAgregado;
    }
    
    // ==================== GETTERS Y SETTERS AUXILIARES ====================
    
    public String getNombreUsuario() {
        return nombreUsuario;
    }
    
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }
    
    public String getEmailUsuario() {
        return emailUsuario;
    }
    
    public void setEmailUsuario(String emailUsuario) {
        this.emailUsuario = emailUsuario;
    }
    
    public String getTituloReunion() {
        return tituloReunion;
    }
    
    public void setTituloReunion(String tituloReunion) {
        this.tituloReunion = tituloReunion;
    }
    
    public Date getFechaReunion() {
        return fechaReunion;
    }
    
    public void setFechaReunion(Date fechaReunion) {
        this.fechaReunion = fechaReunion;
    }
    
    public String getEstadoReunion() {
        return estadoReunion;
    }
    
    public void setEstadoReunion(String estadoReunion) {
        this.estadoReunion = estadoReunion;
    }
    
    // ==================== MÉTODOS DE NEGOCIO ====================
    
    /**
     * Verifica si el participante es organizador.
     * @return true si es organizador
     */
    public boolean isOrganizador() {
        return "ORGANIZADOR".equalsIgnoreCase(rolReunion);
    }
    
    /**
     * Verifica si el participante es observador.
     * @return true si es observador
     */
    public boolean isObservador() {
        return "OBSERVADOR".equalsIgnoreCase(rolReunion);
    }
    
    // ==================== MÉTODOS ESTÁNDAR ====================
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Participante that = (Participante) o;
        return id == that.id &&
               idReunion == that.idReunion &&
               idUsuario == that.idUsuario;
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(id, idReunion, idUsuario);
    }
    
    @Override
    public String toString() {
        return String.format("Participante{id=%d, idReunion=%d, idUsuario=%d, " +
                           "rol='%s', asistio=%b}", 
                           id, idReunion, idUsuario, rolReunion, asistio);
    }
}