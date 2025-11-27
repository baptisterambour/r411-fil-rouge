package edu.iut.r411_fil_rouge.interfaces;

import android.app.Activity;
import android.content.Context;

import edu.iut.r411_fil_rouge.api.Track;
import edu.iut.r411_fil_rouge.data.LikedTracksManager;

/**
 * Interface définissant les méthodes requises pour une activité qui gère des pistes musicales.
 * Cette interface permet de gérer les interactions utilisateur avec les pistes, comme le rating
 * et l'affichage des pistes aimées.
 */
public interface ClickableActivity {
    /**
     * Méthode appelée lorsqu'une piste est notée par l'utilisateur.
     *
     * @param track La piste qui a été notée
     * @param rating La note attribuée (0-5)
     */
    void onTrackRated(Track track, float rating);

    /**
     * Récupère le gestionnaire des pistes aimées.
     *
     * @return L'instance du gestionnaire des pistes aimées
     */
    LikedTracksManager getLikedTracksManager();

    /**
     * Rafraîchit l'affichage de la liste des pistes.
     */
    void refreshList();

    /**
     * Récupère l'activité associée à cette interface.
     *
     * @return L'instance de l'activité
     */
    Activity getActivity();
} 