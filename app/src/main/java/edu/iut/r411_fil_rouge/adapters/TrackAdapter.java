package edu.iut.r411_fil_rouge.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import com.squareup.picasso.Picasso;
import com.google.gson.Gson;
import edu.iut.r411_fil_rouge.R;
import edu.iut.r411_fil_rouge.TrackDetailActivity;
import edu.iut.r411_fil_rouge.api.Track;
import edu.iut.r411_fil_rouge.interfaces.ClickableActivity;
import java.util.List;

/**
 * Adaptateur pour afficher une liste de pistes musicales dans une ListView.
 * Cet adaptateur gère l'affichage des informations de base des pistes et les interactions utilisateur.
 */
public class TrackAdapter extends BaseAdapter {
    
    /** Liste des pistes à afficher */
    private final List<Track> items;
    /** Inflateur de layout pour créer les vues */
    private final LayoutInflater mInflater;
    /** Activité qui utilise cet adaptateur */
    private final ClickableActivity callBackActivity;

    /**
     * Constructeur de l'adaptateur.
     *
     * @param callBackActivity L'activité qui utilise cet adaptateur
     * @param items La liste des pistes à afficher
     */
    public TrackAdapter(ClickableActivity callBackActivity, List<Track> items) {
        this.items = items;
        this.callBackActivity = callBackActivity;
        this.mInflater = LayoutInflater.from(callBackActivity.getActivity());
    }

    /**
     * Retourne le nombre total d'éléments dans la liste.
     *
     * @return Le nombre de pistes dans la liste
     */
    @Override
    public int getCount() {
        return items.size();
    }

    /**
     * Récupère une piste à une position donnée.
     *
     * @param position La position de la piste
     * @return La piste à la position spécifiée
     */
    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    /**
     * Retourne l'ID de la piste à une position donnée.
     *
     * @param position La position de la piste
     * @return L'ID de la piste (dans ce cas, la position est utilisée comme ID)
     */
    @Override
    public long getItemId(int position) {
        return position;
    }

    /**
     * Crée et configure la vue pour une piste à une position donnée.
     *
     * @param position La position de la piste dans la liste
     * @param convertView La vue à recycler, si disponible
     * @param parent Le parent de la vue
     * @return La vue configurée pour la piste
     */
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        View layoutItem;

        layoutItem = (convertView == null ? mInflater.inflate(R.layout.track_item, parent, false) : convertView);
        
        TextView titleView = layoutItem.findViewById(R.id.track_title);
        TextView artistView = layoutItem.findViewById(R.id.track_artist);
        ImageView coverView = layoutItem.findViewById(R.id.track_cover);
        RatingBar ratingBar = layoutItem.findViewById(R.id.track_rating);

        Track track = items.get(position);
        
        titleView.setText(track.getTitle());
        artistView.setText(track.getArtistName());
        Picasso.get()
               .load(track.getAlbumCover())
               .placeholder(R.drawable.ic_launcher_foreground)
               .into(coverView);
               
        ratingBar.setRating((float) track.getRating());

        ratingBar.setOnRatingBarChangeListener((ratingBar1, rating, fromUser) -> {
            if (fromUser) {
                callBackActivity.onTrackRated(track, rating);
            }
        });

        layoutItem.setOnClickListener(v -> {
            Intent intent = new Intent(callBackActivity.getActivity(), TrackDetailActivity.class);
            intent.putExtra("track", new Gson().toJson(track));
            callBackActivity.getActivity().startActivity(intent);
        });

        return layoutItem;
    }

    /**
     * Met à jour la liste des pistes affichées.
     *
     * @param newTracks La nouvelle liste de pistes
     */
    public void updateData(List<Track> newTracks) {
        items.clear();
        items.addAll(newTracks);
        notifyDataSetChanged();
    }
} 