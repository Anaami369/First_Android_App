package uk.ac.aston.cs3mdd.final_1;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import android.util.Log;
import android.widget.Toast;

public class FavouriteFragment extends Fragment {

    private static final String PREFS_FAVES = "FavouritesPrefs";
    private static final String KEY_FAVES = "favourites_list";

    private RecyclerView recyclerView;
    private FavesAdapter adapter;
    private List<JSONObject> favouritePlaces = new ArrayList<>();
    private Button buttonClearAll; // reference to button

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_favourite, container, false);

        recyclerView = view.findViewById(R.id.recyclerViewFavourites);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new FavesAdapter(favouritePlaces);
        recyclerView.setAdapter(adapter);

        buttonClearAll = view.findViewById(R.id.buttonClearAll);
        buttonClearAll.setOnClickListener(v -> clearAllFavourites());

        // Add vertical space between items (16dp)
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.recycler_item_spacing);
        recyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull android.graphics.Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                outRect.bottom = spacingInPixels;
            }
        });

        loadFavourites();
        return view;
    }

    private void loadFavourites() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_FAVES, 0);
        Set<String> faves = prefs.getStringSet(KEY_FAVES, new HashSet<>());
        favouritePlaces.clear();

        Log.d("FavouriteFragment", "Favourites loaded count: " + faves.size());

        // Map of name to JSONObject (the one with highest timestamp wins)
        Map<String, JSONObject> uniqueFaves = new HashMap<>();

        for (String json : faves) {
            try {
                JSONObject obj = new JSONObject(json);
                String name = obj.getString("name");
                long timestamp = obj.optLong("timestamp", 0);

                if (!uniqueFaves.containsKey(name)) {
                    uniqueFaves.put(name, obj);
                } else {
                    JSONObject existing = uniqueFaves.get(name);
                    long existingTimestamp = existing.optLong("timestamp", 0);
                    if (timestamp > existingTimestamp) {
                        uniqueFaves.put(name, obj);
                    }
                }
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        favouritePlaces.clear();
        favouritePlaces.addAll(uniqueFaves.values());

        // Save cleaned favourites
        Set<String> cleanedSet = new HashSet<>();
        for (JSONObject obj : favouritePlaces) {
            cleanedSet.add(obj.toString());
        }
        prefs.edit().putStringSet(KEY_FAVES, cleanedSet).apply();

        Log.d("FavouriteFragment", "Favourites after deduplication: " + favouritePlaces.size());

        adapter.notifyDataSetChanged();

        // Toggle clear all button
        buttonClearAll.setVisibility(favouritePlaces.isEmpty() ? View.GONE : View.VISIBLE);
    }

    class FavesAdapter extends RecyclerView.Adapter<FavesAdapter.ViewHolder> {
        private final List<JSONObject> data;

        FavesAdapter(List<JSONObject> data) {
            this.data = data;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.fave_item, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            JSONObject obj = data.get(position);
            try {
                String name = obj.getString("name");
                String address = obj.optString("vicinity", "No address provided");
                double rating = obj.getDouble("rating");
                String notes = obj.getString("notes");

                holder.textName.setText(name);
                holder.textAddress.setText(address);
                holder.textRating.setText("Rating: " + rating);
                holder.textNotes.setText("Notes: " + notes);

                Log.d("FavesAdapter", "Photo reference for item " + position + ": " + obj.optString("photo_reference", "NULL or empty"));

                holder.btnEdit.setOnClickListener(v -> {
                    try {
                        Bundle bundle = new Bundle();
                        bundle.putString("name", obj.getString("name"));
                        bundle.putString("vicinity_address", obj.optString("vicinity", ""));
                        bundle.putString("types", obj.optString("types", ""));
                        bundle.putDouble("rating", obj.optDouble("rating", -1));
                        bundle.putFloat("placeLat", (float) obj.optDouble("lat", 0));
                        bundle.putFloat("placeLng", (float) obj.optDouble("lng", 0));
                        bundle.putString("notes", obj.optString("notes", ""));
                        bundle.putString("photo_reference", obj.optString("photo_reference", ""));

                        Log.d("FavesAdapter", "Notes being sent: '" + obj.optString("notes", "NULL") + "'");

                        NavHostFragment.findNavController(FavouriteFragment.this)
                                .navigate(R.id.action_FavouriteFragment_to_exploreDetailsFragment, bundle);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(recyclerView.getContext(), "Failed to open details", Toast.LENGTH_SHORT).show();
                    }
                });

                holder.btnDelete.setOnClickListener(v -> {
                    int adapterPosition = holder.getAdapterPosition();
                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        removeFave(adapterPosition);
                    }
                });
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        void removeFave(int position) {
            data.remove(position);
            notifyItemRemoved(position);

            SharedPreferences prefs = recyclerView.getContext()
                    .getSharedPreferences(PREFS_FAVES, 0);
            Set<String> favesSet = new HashSet<>();
            for (JSONObject jsonObject : data) {
                favesSet.add(jsonObject.toString());
            }
            prefs.edit().putStringSet(KEY_FAVES, favesSet).apply();

            if (data.isEmpty()) {
                notifyDataSetChanged();
                buttonClearAll.setVisibility(View.GONE); // hide button when empty
            }
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView textName, textAddress, textRating, textNotes;
            Button btnEdit, btnDelete;

            ViewHolder(View itemView) {
                super(itemView);
                textName = itemView.findViewById(R.id.textName);
                textAddress = itemView.findViewById(R.id.textAddress);
                textRating = itemView.findViewById(R.id.textRating);
                textNotes = itemView.findViewById(R.id.textNotes);
                btnEdit = itemView.findViewById(R.id.btnEdit);
                btnDelete = itemView.findViewById(R.id.btnDelete);
            }
        }
    }

    private void clearAllFavourites() {
        SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_FAVES, 0);
        prefs.edit().remove(KEY_FAVES).apply();
        favouritePlaces.clear();
        adapter.notifyDataSetChanged();
        buttonClearAll.setVisibility(View.GONE);
    }
}
