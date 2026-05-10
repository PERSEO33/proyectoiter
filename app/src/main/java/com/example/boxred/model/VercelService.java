package com.example.boxred.model;

import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class VercelService {
    private static final String BASE_URL = "https://boxapi-alpha.vercel.app/api";
    private static final int TIMEOUT_MS = 15000; // 15 segundos

    public static String login(String email, String password) {
        try {
            URL url = new URL(BASE_URL + "/usuarios/login");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            java.util.Map<String, String> map = new java.util.HashMap<>();
            map.put("email", email);
            map.put("password", password);
            String jsonInputString = new com.google.gson.Gson().toJson(map);

            try(OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);			
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                return res.toString(); 
            } else {
                // Capturamos el mensaje de error de la API
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                Log.e("VercelService", "Login failed with code " + responseCode + ": " + res.toString());
                return "ERROR:" + res.toString(); // Prefijo para identificar error
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error login: " + e.getMessage());
            return "EXCEPTION:" + e.getMessage();
        }
    }

    public static String register(String email, String password, String nombre, String rol, String gymId) {
        try {
            URL url = new URL(BASE_URL + "/usuarios/register");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            String jsonInputString = String.format(
                "{\"email\": \"%s\", \"password\": \"%s\", \"nombre\": \"%s\", \"rol\": \"%s\", \"gym_id\": %s}",
                email, password, nombre, rol, (gymId == null || gymId.isEmpty() || gymId.equals("null")) ? "null" : "\"" + gymId + "\""
            );

            try(OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInputString.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);			
            }

            if (conn.getResponseCode() == HttpURLConnection.HTTP_CREATED) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                return res.toString();
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error register: " + e.getMessage());
        }
        return null;
    }

    public static boolean updateBoxer(int boxerId, Boxeador updates, String token) {
        try {
            URL url = new URL(BASE_URL + "/boxeadores/" + boxerId);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("PUT");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setDoOutput(true);

            String json = new Gson().toJson(updates);

            try(OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);			
            }

            return conn.getResponseCode() == HttpURLConnection.HTTP_OK;
        } catch (Exception e) {
            Log.e("VercelService", "Error updating boxer: " + e.getMessage());
            return false;
        }
    }

    public static List<Boxeador> getAllBoxers(String token) {
        List<Boxeador> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/boxeadores");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Boxeador>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error all boxers: " + e.getMessage());
        }
        return list;
    }

    public static List<Boxeador> getBoxeadoresClub(String gymId, String token) {
        List<Boxeador> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/clubes/" + gymId + "/boxeadores");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Boxeador>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error boxers club: " + e.getMessage());
        }
        return list;
    }

    public static List<Notificacion> getNotificaciones(String token) {
        List<Notificacion> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/notificaciones");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Notificacion>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error notificaciones: " + e.getMessage());
        }
        return list;
    }

    public static boolean requestMedicalReview(String token) {
        try {
            URL url = new URL(BASE_URL + "/boxeadores/me/request-medical-review");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET"); 
            conn.setRequestProperty("Authorization", "Bearer " + token);
            return conn.getResponseCode() == HttpURLConnection.HTTP_OK;
        } catch (Exception e) {
            Log.e("VercelService", "Error medical review: " + e.getMessage());
            return false;
        }
    }

    public static Boxeador getMyStats(String token) {
        try {
            URL url = new URL(BASE_URL + "/boxeadores/me/stats");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            int code = conn.getResponseCode();
            Log.d("VercelService", "GET MyStats - Código: " + code);
            
            if (code == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                Log.d("VercelService", "JSON Recibido: " + res.toString());
                return new Gson().fromJson(res.toString(), Boxeador.class);
            } else {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                Log.e("VercelService", "Error en MyStats: Código " + code + " - Body: " + res.toString());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error my stats: " + e.getMessage());
        }
        return null;
    }

    public static List<Evento> getVeladas(String token) {
        List<Evento> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/veladas");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Evento>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error veladas: " + e.getMessage());
        }
        return list;
    }

    public static List<Club> getAllClubs(String token) {
        List<Club> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/clubes");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Club>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error all clubs: " + e.getMessage());
        }
        return list;
    }

    public static List<PeleaBoxeador> getMisPeleas(String token) {
        List<PeleaBoxeador> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/boxeadores/me/proximas-peleas");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<PeleaBoxeador>>(){}.getType());
            } else {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                Log.e("VercelService", "Error mis peleas (Código " + code + "): " + res.toString());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error mis peleas: " + e.getMessage());
        }
        return list;
    }

    public static List<PeleaBoxeador> getProximasPeleasForOther(String token, String userId) {
        List<PeleaBoxeador> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/boxeadores/" + userId + "/proximas-peleas");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<PeleaBoxeador>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error peleas other: " + e.getMessage());
        }
        return list;
    }

    public static List<Combate> getTournamentBracket(int veladaId, String token) {
        List<Combate> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/combates/velada/" + veladaId + "/cuadro");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Combate>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error bracket: " + e.getMessage());
        }
        return list;
    }

    public static List<Boxeador> getClubMates(String token) {
        List<Boxeador> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/boxeadores/me/clubmates");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(TIMEOUT_MS);
            conn.setReadTimeout(TIMEOUT_MS);
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            int code = conn.getResponseCode();
            if (code == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<Boxeador>>(){}.getType());
            } else {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                Log.e("VercelService", "Error clubmates (Código " + code + "): " + res.toString());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error clubmates: " + e.getMessage());
        }
        return list;
    }

    public static List<ChatMessage> getClubAnuncios(String gymId, String token) {
        List<ChatMessage> list = new ArrayList<>();
        try {
            URL url = new URL(BASE_URL + "/clubes/" + gymId + "/anuncios");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            
            if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder res = new StringBuilder();
                String line;
                while ((line = in.readLine()) != null) res.append(line);
                in.close();
                list = new Gson().fromJson(res.toString(), new TypeToken<List<ChatMessage>>(){}.getType());
            }
        } catch (Exception e) {
            Log.e("VercelService", "Error get anuncios: " + e.getMessage());
        }
        return list;
    }

    public static boolean postAnuncio(String gymId, ChatMessage msg, String token) {
        try {
            URL url = new URL(BASE_URL + "/clubes/" + gymId + "/anuncios");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Authorization", "Bearer " + token);
            conn.setDoOutput(true);

            String json = new Gson().toJson(msg);

            try(OutputStream os = conn.getOutputStream()) {
                byte[] input = json.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);			
            }

            int code = conn.getResponseCode();
            Log.d("VercelService", "POST Board Response: " + code + " URL: " + url.toString());
            
            if (code != HttpURLConnection.HTTP_CREATED && code != HttpURLConnection.HTTP_OK) {
                try {
                    BufferedReader in = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                    StringBuilder errRes = new StringBuilder();
                    String line;
                    while ((line = in.readLine()) != null) errRes.append(line);
                    in.close();
                    Log.e("VercelService", "Error body: " + errRes.toString());
                } catch (Exception e2) {}
            }
            
            return code == HttpURLConnection.HTTP_CREATED || code == HttpURLConnection.HTTP_OK;
        } catch (Exception e) {
            Log.e("VercelService", "Error posting anuncio: " + e.getMessage());
            return false;
        }
    }

    public static class Notificacion {
        public int id;
        public String titulo;
        public String mensaje;
        public boolean leida;
        public String created_at;
    }
}
