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

public class TrackAdapter extends BaseAdapter {
    
    private final List<Track> items;
    private final LayoutInflater mInflater;
    private final ClickableActivity callBackActivity;

    public TrackAdapter(ClickableActivity callBackActivity, List<Track> items) {
        this.items = items;
        this.callBackActivity = callBackActivity;
        this.mInflater = LayoutInflater.from(callBackActivity.getActivity());
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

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

    public void updateData(List<Track> newTracks) {
        items.clear();
        items.addAll(newTracks);
        notifyDataSetChanged();
    }
} 