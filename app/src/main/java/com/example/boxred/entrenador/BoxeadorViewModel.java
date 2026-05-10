package com.example.boxred.entrenador;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.boxred.SupabaseManager;
import com.example.boxred.SupabaseInterop;
import com.example.boxred.model.Boxeador;
import com.example.boxred.model.RankingService;
import com.example.boxred.model.User;
import com.example.boxred.model.PeleaBoxeador;
import com.example.boxred.model.VercelService;

import java.util.ArrayList;
import java.util.List;

import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.gotrue.AuthKt;

public class BoxeadorViewModel extends ViewModel {
    private final MutableLiveData<String> nombreBoxeadorLogueado = new MutableLiveData<>("Cargando...");
    private final MutableLiveData<String> recordPropio = new MutableLiveData<>("0-0-0");
    private final MutableLiveData<String> estadoLicencia = new MutableLiveData<>("PENDIENTE");
    private final MutableLiveData<String> estadoMedico = new MutableLiveData<>("No disponible");
    private final MutableLiveData<String> nombreClub = new MutableLiveData<>("Cargando Club...");
    private final MutableLiveData<List<PeleaBoxeador>> misPeleas = new MutableLiveData<>(new ArrayList<>());
    
    private final MutableLiveData<List<Boxeador>> listaBoxeadores = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<Boxeador>> clubMates = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<RankingService.Fighter>> rankingGlobal = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Boxeador> selectedBoxeador = new MutableLiveData<>();
    private final MutableLiveData<User> usuarioLogueado = new MutableLiveData<>();

    // LiveData reactivo para el conteo de boxeadores
    private final LiveData<Integer> numBoxeadores = Transformations.map(listaBoxeadores, List::size);

    public BoxeadorViewModel() {
        cargarRankingGlobal();
    }

    public void setUsuarioLogueado(User user) {
        this.usuarioLogueado.setValue(user);
        this.nombreBoxeadorLogueado.setValue(user.getNombre());
        
        // Iniciamos la carga masiva desde la API de Vercel
        cargarDatosDesdeVercel();
    }

    private void cargarDatosDesdeVercel() {
        new Thread(() -> {
            String token = getAccessToken();
            if (token == null) {
                Log.e("BOXEADOR_VM", "Abortando carga: Token es NULL");
                return;
            }

            try {
                Log.d("BOXEADOR_VM", "Iniciando carga masiva desde Vercel...");
                
                // 1. Cargar estadísticas personales
                Log.d("BOXEADOR_VM", "Cargando stats personales...");
                Boxeador stats = VercelService.getMyStats(token);
                if (stats != null) {
                    Log.d("BOXEADOR_VM", "Stats recibidas correctamente para: " + stats.getNombre());
                    recordPropio.postValue(stats.getRecord());
                    estadoLicencia.postValue(stats.getEstadoLicencia());
                    estadoMedico.postValue(stats.getEstadoMedico());
                    nombreClub.postValue(stats.getClubNombre());
                } else {
                    Log.w("BOXEADOR_VM", "No se recibieron stats (Respuesta NULL)");
                }

                // 2. Cargar mis peleas
                Log.d("BOXEADOR_VM", "Cargando próximas peleas...");
                List<PeleaBoxeador> peleas = VercelService.getMisPeleas(token);
                Log.d("BOXEADOR_VM", "Peleas cargadas: " + (peleas != null ? peleas.size() : "NULL"));
                misPeleas.postValue(peleas);

                // 3. Cargar compañeros de club (si es boxeador) o mis boxeadores (si es coach)
                User usuario = usuarioLogueado.getValue();
                if (usuario != null) {
                    if ("ENTRENADOR".equals(usuario.getRol())) {
                        Log.d("BOXEADOR_VM", "Cargando mis boxeadores (Entrenador)...");
                        String gymId = usuario.getGymId();
                        if (gymId != null && !gymId.isEmpty()) {
                            List<Boxeador> misBoxeadores = VercelService.getBoxeadoresClub(gymId, token);
                            listaBoxeadores.postValue(misBoxeadores);
                            Log.d("BOXEADOR_VM", "Boxeadores del club cargados: " + (misBoxeadores != null ? misBoxeadores.size() : "0"));
                        }
                    } else {
                        Log.d("BOXEADOR_VM", "Cargando compañeros de club (Boxeador)...");
                        List<Boxeador> mates = VercelService.getClubMates(token);
                        Log.d("BOXEADOR_VM", "Compañeros cargados: " + (mates != null ? mates.size() : "NULL"));
                        clubMates.postValue(mates);
                    }
                }

            } catch (Exception e) {
                Log.e("BOXEADOR_VM", "Error fatal en hilo de carga: " + e.getMessage(), e);
                nombreBoxeadorLogueado.postValue("Error de conexión");
                nombreClub.postValue("Error en servidor");
            }
        }).start();
    }

    public void buscarTodosLosBoxeadores() {
        new Thread(() -> {
            String token = getAccessToken();
            if (token == null) return;
            try {
                List<Boxeador> all = VercelService.getAllBoxers(token);
                listaBoxeadores.postValue(all);
            } catch (Exception e) {
                Log.e("BOXEADOR_VM", "Error buscando boxeadores: " + e.getMessage());
            }
        }).start();
    }

    public void actualizarBoxeador(Boxeador b) {
        new Thread(() -> {
            String token = getAccessToken();
            if (token != null) {
                VercelService.updateBoxer(b.getId(), b, token);
                // Recargamos datos si es el usuario logueado
                User current = usuarioLogueado.getValue();
                if (current != null && current.getId().equals(b.getUserId())) {
                    cargarDatosDesdeVercel();
                }
            }
        }).start();
    }

    public void selectBoxeador(Boxeador b) {
        selectedBoxeador.setValue(b);
    }

    public LiveData<User> getUsuarioLogueado() { return usuarioLogueado; }
    public LiveData<String> getNombreBoxeadorLogueado() { return nombreBoxeadorLogueado; }
    public LiveData<String> getNombreEntrenador() { return nombreBoxeadorLogueado; } 
    public LiveData<String> getRecordPropio() { return recordPropio; }
    public LiveData<String> getEstadoLicencia() { return estadoLicencia; }
    public LiveData<String> getEstadoMedico() { return estadoMedico; }
    public LiveData<String> getNombreClub() { return nombreClub; }
    public LiveData<List<PeleaBoxeador>> getMisPeleas() { return misPeleas; }
    public LiveData<List<Boxeador>> getClubMates() { return clubMates; }
    public LiveData<List<RankingService.Fighter>> getRankingGlobal() { return rankingGlobal; }
    public LiveData<Boxeador> getSelectedBoxeador() { return selectedBoxeador; }
    public LiveData<List<Boxeador>> getListaBoxeadores() { return listaBoxeadores; }
    public LiveData<Integer> getNumBoxeadores() { return numBoxeadores; }

    private void cargarRankingGlobal() {
        new Thread(() -> {
            try {
                List<RankingService.Fighter> fighters = RankingService.getTopGlobalFighters();
                rankingGlobal.postValue(fighters);
            } catch (Exception e) {
                Log.e("BOXEADOR_VM", "Error cargando ranking: " + e.getMessage());
            }
        }).start();
    }

    public String getAccessToken() {
        try {
            Auth auth = AuthKt.getAuth(SupabaseManager.getClient());
            return com.example.boxred.SupabaseInterop.getCurrentToken(auth);
        } catch (Exception e) {
            return null;
        }
    }

    public void solicitarRevisionMedicaReal() {
        new Thread(() -> {
            String token = getAccessToken();
            if (token != null) {
                VercelService.requestMedicalReview(token);
                cargarDatosDesdeVercel();
            }
        }).start();
    }

    public LiveData<List<VercelService.Notificacion>> getNotificacionesReales() {
        MutableLiveData<List<VercelService.Notificacion>> data = new MutableLiveData<>();
        new Thread(() -> {
            String token = getAccessToken();
            if (token != null) {
                data.postValue(VercelService.getNotificaciones(token));
            }
        }).start();
        return data;
    }
    public LiveData<List<PeleaBoxeador>> getVeladasPorBoxeador(String boxerId) {
        MutableLiveData<List<PeleaBoxeador>> data = new MutableLiveData<>();
        new Thread(() -> {
            String token = getAccessToken();
            if (token != null) {
                data.postValue(VercelService.getProximasPeleasForOther(token, boxerId));
            }
        }).start();
        return data;
    }
}
