package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;

public class PeleaBoxeador {
    @SerializedName("combate_id")
    private int combateId;

    @SerializedName("velada_id")
    private int veladaId;

    @SerializedName("fase")
    private String fase;

    @SerializedName("velada_nombre")
    private String veladaNombre;

    @SerializedName("fecha")
    private String fecha;

    @SerializedName("ubicacion")
    private String ubicacion;

    @SerializedName("mi_esquina")
    private String miEsquina;

    @SerializedName("rival_nombre")
    private String rivalNombre;

    @SerializedName("rival_record")
    private String rivalRecord;

    @SerializedName("resultado")
    private String resultado;

    @SerializedName("finalizado")
    private boolean finalizado;

    public PeleaBoxeador() {}

    // Getters and Setters
    public int getCombateId() { return combateId; }
    public void setCombateId(int combateId) { this.combateId = combateId; }
    public int getVeladaId() { return veladaId; }
    public void setVeladaId(int veladaId) { this.veladaId = veladaId; }
    public String getFase() { return fase; }
    public void setFase(String fase) { this.fase = fase; }
    public String getVeladaNombre() { return veladaNombre; }
    public void setVeladaNombre(String veladaNombre) { this.veladaNombre = veladaNombre; }
    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }
    public String getMiEsquina() { return miEsquina; }
    public void setMiEsquina(String miEsquina) { this.miEsquina = miEsquina; }
    public String getRivalNombre() { return rivalNombre; }
    public void setRivalNombre(String rivalNombre) { this.rivalNombre = rivalNombre; }
    public String getRivalRecord() { return rivalRecord; }
    public void setRivalRecord(String rivalRecord) { this.rivalRecord = rivalRecord; }
    public String getResultado() { return resultado; }
    public void setResultado(String resultado) { this.resultado = resultado; }
    public boolean isFinalizado() { return finalizado; }
    public void setFinalizado(boolean finalizado) { this.finalizado = finalizado; }
}
