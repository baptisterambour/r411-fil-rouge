package edu.iut.r411_fil_rouge.api;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Classe utilitaire pour effectuer des requêtes HTTP vers l'API Deezer.
 * Cette classe gère les appels API de base et la gestion des réponses.
 */
public class DeezerAPI {
    /** URL de base de l'API Deezer */
    private static final String BASE_URL = "https://api.deezer.com";

    /**
     * Effectue une requête GET vers l'API Deezer.
     *
     * @param endpoint Le point d'entrée de l'API à appeler
     * @return La réponse de l'API sous forme de chaîne JSON
     * @throws Exception Si une erreur survient lors de la requête
     */
    public static String get(String endpoint) throws Exception {
        URL url = new URL(BASE_URL + endpoint);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setRequestProperty("Accept", "application/json");

        if (conn.getResponseCode() != 200) {
            throw new RuntimeException("Erreur HTTP : " + conn.getResponseCode());
        }

        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder response = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) {
            response.append(line);
        }
        br.close();
        conn.disconnect();

        return response.toString();
    }
}
