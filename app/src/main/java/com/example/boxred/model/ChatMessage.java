package com.example.boxred.model;

import com.google.gson.annotations.SerializedName;
import java.util.Date;

public class ChatMessage {
    @SerializedName("usuario_id")
    private String senderId;
    
    @SerializedName("nombre_usuario")
    private String senderName;
    
    @SerializedName("mensaje")
    private String message;
    
    @SerializedName("created_at")
    private String timestamp; // Usar String para evitar errores de parseo de Gson con fechas de Supabase

    @SerializedName("destinatario_id")
    private String recipientId;
    
    @SerializedName("destinatario_nombre")
    private String recipientName;

    public ChatMessage() {}

    public ChatMessage(String senderId, String senderName, String message) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.message = message;
    }

    public ChatMessage(String senderId, String senderName, String recipientId, String recipientName, String message) {
        this.senderId = senderId;
        this.senderName = senderName;
        this.recipientId = recipientId;
        this.recipientName = recipientName;
        this.message = message;
    }

    // Getters and Setters
    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getSenderName() { return senderName; }
    public void setSenderName(String senderName) { this.senderName = senderName; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getRecipientId() { return recipientId; }
    public void setRecipientId(String recipientId) { this.recipientId = recipientId; }
    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }
}
