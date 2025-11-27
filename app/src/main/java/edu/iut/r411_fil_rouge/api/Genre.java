package edu.iut.r411_fil_rouge.api;

import org.json.JSONException;
import org.json.JSONObject;

/**
 * Classe représentant un genre musical dans l'API Deezer.
 * Cette classe permet de stocker et d'accéder aux informations d'un genre musical.
 */
public class Genre {
    /** Identifiant unique du genre */
    private int id;
    /** Nom du genre musical */
    private String name;

    /**
     * Constructeur de la classe Genre.
     * Crée une instance de Genre à partir d'un objet JSON.
     *
     * @param json L'objet JSON contenant les données du genre
     * @throws JSONException Si les données JSON sont invalides ou manquantes
     */
    public Genre(JSONObject json) throws JSONException {
        this.id = json.getInt("id");
        this.name = json.getString("name");
    }

    /**
     * Récupère l'identifiant du genre.
     *
     * @return L'identifiant unique du genre
     */
    public int getId() {
        return id;
    }

    /**
     * Récupère le nom du genre.
     *
     * @return Le nom du genre musical
     */
    public String getName() {
        return name;
    }
}

