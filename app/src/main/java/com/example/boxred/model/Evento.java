package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;

public class Evento {
    @SerializedName("id")
    private int id;
    
    @SerializedName("nombre")
    private String nombre;
    
    @SerializedName("descripcion")
    private String descripcion;
    
    @SerializedName("fecha")
    private String fecha;
    
    @SerializedName("ubicacion")
    private String ubicacion;
    
    @SerializedName("organizador_id")
    private String organizadorId;

    @SerializedName("estado")
    private String estado;

    @SerializedName("finalizado")
    private boolean finalizado;

    @SerializedName("ganador_id")
    private Integer ganadorId;

    @SerializedName("resultado")
    private String resultado; // KO, GPP, etc.

    public Evento() {}

    public Evento(String idStr, String nombre, String descripcion, String fecha, String ubicacion, String organizadorId) {
        try {
            this.id = Integer.parseInt(idStr);
        } catch (NumberFormatException e) {
            this.id = 0;
        }
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.ubicacion = ubicacion;
        this.organizadorId = organizadorId;
        this.estado = "Activo";
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public String getOrganizadorId() { return organizadorId; }
    public void setOrganizadorId(String organizadorId) { this.organizadorId = organizadorId; }
    public String getEstado() { return estado != null ? estado : "Pendiente"; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean isFinalizado() { return finalizado; }
    public void setFinalizado(boolean finalizado) { this.finalizado = finalizado; }

    public Integer getGanadorId() { return ganadorId; }
    public void setGanadorId(Integer ganadorId) { this.ganadorId = ganadorId; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
}
