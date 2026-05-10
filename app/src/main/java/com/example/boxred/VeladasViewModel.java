package com.example.boxred;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.boxred.model.Evento;
import com.example.boxred.model.VercelService;

import java.util.List;

import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.gotrue.AuthKt;

public class VeladasViewModel extends ViewModel {
    private final MutableLiveData<List<Evento>> veladas = new MutableLiveData<>();

    public LiveData<List<Evento>> getVeladas() {
        return veladas;
    }

    public void fetchVeladas() {
        new Thread(() -> {
            try {
                String token = getAccessToken();
                if (token != null) {
                    List<Evento> lista = VercelService.getVeladas(token);
                    veladas.postValue(lista);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private String getAccessToken() {
        try {
            Auth auth = AuthKt.getAuth(SupabaseManager.getClient());
            return com.example.boxred.SupabaseInterop.getCurrentToken(auth);
        } catch (Exception e) {
            return null;
        }
    }
}
