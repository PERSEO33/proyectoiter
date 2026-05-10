package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;

public class Boxeador {
    @SerializedName("id")
    private int id;
    
    @SerializedName("user_id")
    private String userId;

    @SerializedName("gym_id")
    private String gymId;
    
    @SerializedName("record")
    private String record;
    
    @SerializedName("porcentaje_ko")
    private int porcentajeKo;
    
    @SerializedName("porcentaje_golpes_poder")
    private int porcentajeGolpesPoder;
    
    @SerializedName("golpes_por_combate")
    private int golpesPorCombate;
    
    @SerializedName("categoria")
    private String categoria;
    
    @SerializedName("proximo_rival")
    private String proximoRival;
    
    @SerializedName("estado_licencia")
    private String estadoLicencia;
    
    @SerializedName("estado_medico")
    private String estadoMedico;
    
    @SerializedName("victorias")
    private int victorias;
    
    @SerializedName("derrotas")
    private int derrotas;
    
    @SerializedName("empates")
    private int empates;

    // Campo auxiliar (no está en la tabla boxeadores, se obtiene de usuarios)
    @SerializedName("nombre")
    private String nombre;

    @SerializedName("club_nombre")
    private String clubNombre;

    @SerializedName("estado_combate")
    private String estadoCombate;

    @SerializedName("foto")
    private String foto;

    public Boxeador() {}

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getGymId() { return gymId; }
    public void setGymId(String gymId) { this.gymId = gymId; }
    public String getRecord() { return record; }
    public void setRecord(String record) { this.record = record; }
    public int getPorcentajeKo() { return porcentajeKo; }
    public void setPorcentajeKo(int porcentajeKo) { this.porcentajeKo = porcentajeKo; }
    public int getPorcentajeGolpesPoder() { return porcentajeGolpesPoder; }
    public void setPorcentajeGolpesPoder(int porcentajeGolpesPoder) { this.porcentajeGolpesPoder = porcentajeGolpesPoder; }
    public int getGolpesPorCombate() { return golpesPorCombate; }
    public void setGolpesPorCombate(int golpesPorCombate) { this.golpesPorCombate = golpesPorCombate; }
    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }
    public String getProximoRival() { return proximoRival; }
    public void setProximoRival(String proximoRival) { this.proximoRival = proximoRival; }
    public String getEstadoLicencia() { return estadoLicencia; }
    public void setEstadoLicencia(String estadoLicencia) { this.estadoLicencia = estadoLicencia; }
    public String getEstadoMedico() { return estadoMedico; }
    public void setEstadoMedico(String estadoMedico) { this.estadoMedico = estadoMedico; }
    public int getVictorias() { return victorias; }
    public void setVictorias(int victorias) { this.victorias = victorias; }
    public int getDerrotas() { return derrotas; }
    public void setDerrotas(int derrotas) { this.derrotas = derrotas; }
    public int getEmpates() { return empates; }
    public void setEmpates(int empates) { this.empates = empates; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getClubNombre() { return clubNombre; }
    public void setClubNombre(String clubNombre) { this.clubNombre = clubNombre; }
    public String getEstadoCombate() { return estadoCombate; }
    public void setEstadoCombate(String estadoCombate) { this.estadoCombate = estadoCombate; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
}
