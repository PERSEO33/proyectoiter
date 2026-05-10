package com.example.boxred.model;

import android.util.Log;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class RankingService {
    private static final String API_URL = "https://boxing-data-api.p.rapidapi.com/v1/fighters?limit=10";
    private static final String API_HOST = "boxing-data-api.p.rapidapi.com";
    private static final String API_KEY = "298c9cada9mshea80d23a6e6e462p10d1fajsna5cd98184ea2";

    public static List<Fighter> getTopGlobalFighters() {
        List<Fighter> fighters = new ArrayList<>();
        HttpURLConnection connection = null;
        try {
            URL url = new URL(API_URL);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("x-rapidapi-host", API_HOST);
            connection.setRequestProperty("x-rapidapi-key", API_KEY);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(10000);

            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }
                in.close();

                fighters = new Gson().fromJson(response.toString(), new TypeToken<List<Fighter>>(){}.getType());
            } else {
                Log.e("RankingService", "API Error: " + responseCode);
                fighters = getFallbackFighters();
            }
        } catch (Exception e) {
            Log.e("RankingService", "Exception: " + e.getMessage());
            fighters = getFallbackFighters();
        } finally {
            if (connection != null) connection.disconnect();
        }
        return (fighters != null) ? fighters : new ArrayList<>();
    }

    private static List<Fighter> getFallbackFighters() {
        List<Fighter> fallback = new ArrayList<>();
        
        fallback.add(createFighter("Oleksandr Usyk", "The Cat", "Ukraine", "Heavyweight", 22, 0, 0));
        fallback.add(createFighter("Naoya Inoue", "Monster", "Japan", "Super Bantamweight", 27, 0, 0));
        fallback.add(createFighter("Terence Crawford", "Bud", "USA", "Welterweight", 40, 0, 0));
        fallback.add(createFighter("Canelo Alvarez", "Canelo", "Mexico", "Super Middleweight", 61, 2, 2));
        fallback.add(createFighter("Dmitry Bivol", "-", "Russia", "Light Heavyweight", 23, 0, 0));
        fallback.add(createFighter("Gervonta Davis", "Tank", "USA", "Lightweight", 30, 0, 0));
        fallback.add(createFighter("Jesse Rodriguez", "Bam", "USA", "Super Flyweight", 20, 0, 0));
        fallback.add(createFighter("Artur Beterbiev", "-", "Russia", "Light Heavyweight", 20, 0, 0));
        fallback.add(createFighter("Errol Spence Jr.", "The Truth", "USA", "Welterweight", 28, 1, 0));
        fallback.add(createFighter("Shakur Stevenson", "Fearless", "USA", "Lightweight", 22, 0, 0));
        
        return fallback;
    }

    private static Fighter createFighter(String name, String nick, String nation, String div, int w, int l, int d) {
        Fighter f = new Fighter();
        f.name = name;
        f.nickname = nick;
        f.nationality = nation;
        f.division = new Fighter.Division();
        f.division.name = div;
        f.stats = new Fighter.Stats();
        f.stats.wins = w;
        f.stats.losses = l;
        f.stats.draws = d;
        return f;
    }

    // Clase interna para el mapeo de la API
    public static class Fighter {
        public String name;
        public String nickname;
        public String nationality;
        public Stats stats;
        public Division division;

        public static class Stats {
            public int wins;
            public int losses;
            public int draws;
        }

        public static class Division {
            public String name;
        }

        public String getFormattedRecord() {
            if (stats == null) return "0-0-0";
            return stats.wins + "-" + stats.losses + "-" + stats.draws;
        }
    }
}
