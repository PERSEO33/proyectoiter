package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;

public class Combate {
    @SerializedName("id")
    private int id;
    
    @SerializedName("fase")
    private String fase;
    
    @SerializedName("orden_llave")
    private int ordenLlave;

    @SerializedName("boxeador_rojo_id")
    private int boxeadorRojoId;

    @SerializedName("boxeador_azul_id")
    private int boxeadorAzulId;
    
    @SerializedName("boxeador_rojo_nombre")
    private String boxeadorRojoNombre;
    
    @SerializedName("boxeador_azul_nombre")
    private String boxeadorAzulNombre;
    
    @SerializedName("resultado")
    private String resultado;
    
    @SerializedName("ganador_nombre")
    private String ganadorNombre;

    @SerializedName("finalizado")
    private boolean finalizado;

    public Combate() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFase() { return fase; }
    public void setFase(String fase) { this.fase = fase; }

    public int getOrdenLlave() { return ordenLlave; }
    public void setOrdenLlave(int ordenLlave) { this.ordenLlave = ordenLlave; }

    public String getBoxeadorRojoNombre() { return boxeadorRojoNombre; }
    public void setBoxeadorRojoNombre(String boxeadorRojoNombre) { this.boxeadorRojoNombre = boxeadorRojoNombre; }

    public String getBoxeadorAzulNombre() { return boxeadorAzulNombre; }
    public void setBoxeadorAzulNombre(String boxeadorAzulNombre) { this.boxeadorAzulNombre = boxeadorAzulNombre; }

    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }

    public String getGanadorNombre() { return ganadorNombre; }
    public void setGanadorNombre(String ganadorNombre) { this.ganadorNombre = ganadorNombre; }

    public int getBoxeadorRojoId() { return boxeadorRojoId; }
    public void setBoxeadorRojoId(int boxeadorRojoId) { this.boxeadorRojoId = boxeadorRojoId; }

    public int getBoxeadorAzulId() { return boxeadorAzulId; }
    public void setBoxeadorAzulId(int boxeadorAzulId) { this.boxeadorAzulId = boxeadorAzulId; }

    public boolean isFinalizado() { return finalizado; }
    public void setFinalizado(boolean finalizado) { this.finalizado = finalizado; }
}
