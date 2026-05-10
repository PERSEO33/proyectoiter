package com.example.boxred

import com.google.gson.Gson
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.gotrue.SessionStatus
import io.github.jan.supabase.gotrue.providers.builtin.Email
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

object SupabaseInterop {

    private val gson = Gson()

    // --- MÉTODOS PARA JAVA (BLOQUEANTES) ---
    // Estos métodos pueden ser llamados desde Java sin BuildersKt.runBlocking

    @JvmStatic
    fun insertUsuarioBlocking(postgrest: Postgrest, user: Any) = runBlocking {
        try {
            val jsonStr = gson.toJson(user)
            val jsonElement = Json.parseToJsonElement(jsonStr).jsonObject
            postgrest.from("usuarios").insert(jsonElement)
        } catch (e: Exception) {
            println("ERROR insertUsuarioBlocking: ${e.message}")
        }
    }

    @JvmStatic
    fun insertBoxeadorBlocking(postgrest: Postgrest, boxeador: Any) = runBlocking {
        val jsonStr = gson.toJson(boxeador)
        val jsonElement = Json.parseToJsonElement(jsonStr).jsonObject
        postgrest.from("perfiles_completos_boxeadores").insert(jsonElement)
    }

    @JvmStatic
    fun selectAllBlocking(postgrest: Postgrest, table: String): String = runBlocking {
        try {
            postgrest.from(table).select().data
        } catch (e: Exception) {
            println("ERROR selectAllBlocking ($table): ${e.message}")
            "[]"
        }
    }

    @JvmStatic
    fun selectByColumnBlocking(postgrest: Postgrest, table: String, column: String, value: String): String = runBlocking {
        try {
            postgrest.from(table).select {
                filter {
                    eq(column, value)
                }
            }.data
        } catch (e: Exception) {
            println("ERROR selectByColumnBlocking ($table): ${e.message}")
            "[]"
        }
    }

    @JvmStatic
    fun updateByColumnBlocking(postgrest: Postgrest, table: String, filterColumn: String, filterValue: String, updateData: Any) = runBlocking {
        try {
            val jsonStr = gson.toJson(updateData)
            val jsonElement = Json.parseToJsonElement(jsonStr).jsonObject
            postgrest.from(table).update(jsonElement) {
                filter {
                    eq(filterColumn, filterValue)
                }
            }
        } catch (e: Exception) {
            println("ERROR updateByColumnBlocking ($table): ${e.message}")
        }
    }

    @JvmStatic
    fun getChatMessagesBlocking(postgrest: Postgrest): String = runBlocking {
        try {
            postgrest.from("chat_interclub").select {
                order("created_at", Order.ASCENDING)
            }.data
        } catch (e: Exception) {
            println("ERROR getChatMessagesBlocking: ${e.message}")
            "[]"
        }
    }

    @JvmStatic
    fun getBoardMessagesFilteredBlocking(postgrest: Postgrest, gymId: String): String = runBlocking {
        try {
            // Traemos todos los mensajes del chat para filtrar el tablón en la App
            // Esto asegura que si hay problemas de RLS con destinatarios arbitrarios,
            // al menos podamos ver lo que está guardado si el RLS es permisivo.
            postgrest.from("chat_interclub").select {
                order("created_at", Order.ASCENDING)
            }.data
        } catch (e: Exception) {
            println("ERROR getBoardMessagesFilteredBlocking: ${e.message}")
            "[]"
        }
    }

    @JvmStatic
    fun getChatMessagesFilteredBlocking(postgrest: Postgrest, myId: String, otherId: String): String = runBlocking {
        try {
            // Obtener mensajes donde (yo -> otro) O (otro -> yo)
            // Nota: El filtrado complejo en Postgrest Kotlin puede requerir or()
            postgrest.from("chat_interclub").select {
                filter {
                    or {
                        and {
                            eq("usuario_id", myId)
                            eq("destinatario_id", otherId)
                        }
                        and {
                            eq("usuario_id", otherId)
                            eq("destinatario_id", myId)
                        }
                    }
                }
                order("created_at", Order.ASCENDING)
            }.data
        } catch (e: Exception) {
            println("ERROR getChatMessagesFilteredBlocking: ${e.message}")
            "[]"
        }
    }

    @JvmStatic
    fun getUsersBlocking(postgrest: Postgrest): String = runBlocking {
        try {
            postgrest.from("usuarios").select().data
        } catch (e: Exception) {
            println("ERROR getUsersBlocking: ${e.message}")
            "[]"
        }
    }

    @JvmStatic
    fun insertChatMessageBlocking(postgrest: Postgrest, message: Any) = runBlocking {
        try {
            val jsonStr = gson.toJson(message)
            val jsonElement = Json.parseToJsonElement(jsonStr).jsonObject
            println("DEBUG Chat Insert JSON: $jsonStr")
            postgrest.from("chat_interclub").insert(jsonElement)
        } catch (e: Exception) {
            println("ERROR insertChatMessageBlocking: ${e.message}")
        }
    }

    // --- MÉTODOS ORIGINALES (MANTENIDOS POR COMPATIBILIDAD SI FUERA NECESARIO) ---

    @JvmStatic
    suspend fun insertUsuario(postgrest: Postgrest, user: Any) {
        insertUsuarioBlocking(postgrest, user)
    }

    @JvmStatic
    suspend fun insertBoxeador(postgrest: Postgrest, boxeador: Any) {
        insertBoxeadorBlocking(postgrest, boxeador)
    }

    @JvmStatic
    suspend fun selectAll(postgrest: Postgrest, table: String): String {
        return selectAllBlocking(postgrest, table)
    }

    @JvmStatic
    suspend fun selectByColumn(postgrest: Postgrest, table: String, column: String, value: String): String {
        return selectByColumnBlocking(postgrest, table, column, value)
    }

    @JvmStatic
    fun getCurrentUserId(auth: Auth): String? {
        val status = auth.sessionStatus.value
        if (status is SessionStatus.Authenticated) {
            return status.session.user?.id
        }
        return null
    }

    @JvmStatic
    fun getCurrentToken(auth: Auth): String? {
        val status = auth.sessionStatus.value
        if (status is SessionStatus.Authenticated) {
            return status.session.accessToken
        }
        return null
    }

    @JvmStatic
    fun importSessionBlocking(auth: Auth, accessToken: String, refreshToken: String) = runBlocking {
        auth.importAuthToken(accessToken, refreshToken)
    }
}

