package com.example.boxred;

import io.github.jan.supabase.SupabaseClient;
import io.github.jan.supabase.SupabaseClientBuilder;
import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.postgrest.Postgrest;
import kotlin.Unit;

public class SupabaseManager {
    private static SupabaseClient client;

    public static synchronized SupabaseClient getClient() {
        if (client == null) {
            SupabaseClientBuilder builder = new SupabaseClientBuilder(
                    "https://jxwfciusuytpufvqesvx.supabase.co",
                    "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Imp4d2ZjaXVzdXl0cHVmdnFlc3Z4Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzYxOTYzNTEsImV4cCI6MjA5MTc3MjM1MX0.BtyyRdss8yIrF-WKINUjPyEGZKAAc7piaPgdB7qtOEQ"
            );
            builder.install(Auth.Companion, config -> Unit.INSTANCE);
            builder.install(Postgrest.Companion, config -> Unit.INSTANCE);
            client = builder.build();
        }
        return client;
    }
}
