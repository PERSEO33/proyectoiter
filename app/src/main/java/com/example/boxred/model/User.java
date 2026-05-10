package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;

public class User {
    @SerializedName("id")
    private String id;
    
    @SerializedName("nombre")
    private String nombre;
    
    @SerializedName("email")
    private String email;
    
    @SerializedName("rol")
    private String rol;

    @SerializedName("password")
    private String password;
    
    @SerializedName("gym_id")
    private String gymId;
    
    @SerializedName("fecha_registro")
    private String fechaRegistro;

    public User() {}

    public User(String id, String nombre, String email, String rol, String password) {
        this.id = id;
        this.nombre = nombre;
        this.email = email;
        this.rol = rol;
        this.password = password;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getGymId() { return gymId; }
    public void setGymId(String gymId) { this.gymId = gymId; }
    public String getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(String fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
