package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;

public class Club {
    @SerializedName("id")
    private int id;

    @SerializedName("nombre")
    private String nombre;

    @SerializedName("direccion")
    private String direccion;

    @SerializedName("ubicacion")
    private String ubicacion;

    @SerializedName("id_entrenador")
    private String idEntrenador;

    @SerializedName("usuarios")
    private User coach;

    public Club() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getUbicacion() { return ubicacion != null ? ubicacion : direccion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public User getCoach() { return coach; }
    public void setCoach(User coach) { this.coach = coach; }
}
