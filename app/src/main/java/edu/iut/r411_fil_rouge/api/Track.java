package edu.iut.r411_fil_rouge.api;

import org.json.JSONException;
import org.json.JSONObject;

public class Track {
    private String title;
    private String previewUrl;
    private String link;
    private String albumCover;

    public Track(JSONObject json) throws JSONException {
        this.title = json.getString("title");
        this.previewUrl = json.optString("preview", "Aucun extrait disponible");
        this.link = json.getString("link");
        this.albumCover = json.getJSONObject("album").getString("cover_big");
    }

    public String getPreviewUrl() {
        return previewUrl;
    }

    @Override
    public String toString() {
        return "Track{" +
                "title='" + title + '\'' +
                ", previewUrl='" + previewUrl + '\'' +
                ", link='" + link + '\'' +
                ", albumCover='" + albumCover + '\'' +
                '}';
    }
}
