package Model;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import uk.ac.aston.cs3mdd.final_1.R;

public class PlaceAdapter extends RecyclerView.Adapter<PlaceAdapter.PlaceViewHolder> {

    private final List<DisplayPlace> places;
    private final OnSeeMoreClickListener seeMoreClickListener;

    public interface OnSeeMoreClickListener {
        void onSeeMoreClick(DisplayPlace place);
    }

    public PlaceAdapter(List<DisplayPlace> places, OnSeeMoreClickListener listener) {
        this.places = places;
        this.seeMoreClickListener = listener;
    }

    @NonNull
    @Override
    public PlaceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.place_item, parent, false);
        return new PlaceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PlaceViewHolder holder, int position) {
        DisplayPlace place = places.get(position);
        holder.name.setText(place.getName());
        holder.address.setText(place.getAddress());
        holder.type.setText(place.getTypesAsString());
        holder.distanceTextView.setText(String.format("%.2f km", place.getDistanceKm()));

        holder.seeMoreButton.setOnClickListener(v -> {
            if (seeMoreClickListener != null) {
                seeMoreClickListener.onSeeMoreClick(place);
            }
        });
    }

    @Override
    public int getItemCount() {
        return places.size();
    }

    static class PlaceViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView address;
        TextView type;           // Added this TextView
        Button seeMoreButton;
        TextView distanceTextView;

        public PlaceViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.placeNameTextView);
            address = itemView.findViewById(R.id.placeAddressTextView);
            type = itemView.findViewById(R.id.placeTypeTextView);    // <-- Initialize here!
            seeMoreButton = itemView.findViewById(R.id.seeMoreButton);
            distanceTextView = itemView.findViewById(R.id.text_distance); // ✅ new
        }
    }
}
