package edu.iut.r411_fil_rouge.api;

import org.json.JSONException;
import org.json.JSONObject;

public class Genre {
    private int id;
    private String name;

    public Genre(JSONObject json) throws JSONException {
        this.id = json.getInt("id");
        this.name = json.getString("name");
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}

