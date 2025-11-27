package edu.iut.r411_fil_rouge.api;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Classe représentant un artiste dans l'API Deezer.
 * Cette classe permet de stocker et d'accéder aux informations d'un artiste.
 */
public class Artist {
    /** Identifiant unique de l'artiste */
    private int id;
    /** Nom de l'artiste */
    private String name;

    /**
     * Constructeur de la classe Artist.
     * Crée une instance d'Artist à partir d'un objet JSON.
     *
     * @param json L'objet JSON contenant les données de l'artiste
     * @throws JSONException Si les données JSON sont invalides ou manquantes
     */
    public Artist(JSONObject json) throws JSONException {
        this.id = json.getInt("id");
        this.name = json.getString("name");
    }

    /**
     * Récupère l'identifiant de l'artiste.
     *
     * @return L'identifiant unique de l'artiste
     */
    public int getId() {
        return id;
    }

    /**
     * Récupère le nom de l'artiste.
     *
     * @return Le nom de l'artiste
     */
    public String getName() {
        return name;
    }
}

