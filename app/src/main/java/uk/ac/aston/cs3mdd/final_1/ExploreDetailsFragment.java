package uk.ac.aston.cs3mdd.final_1;

import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashSet;
import java.util.Set;

import com.bumptech.glide.Glide;

import Model.Module;
import Model.ModuleViewModel;
import uk.ac.aston.cs3mdd.final_1.databinding.FragmentExploreDetailsBinding;

public class ExploreDetailsFragment extends Fragment {

    private static final String TAG = "ExploreDetailsFragment";
    private String photo_reference = null;  // renamed variable here
    private ModuleViewModel model;
    private FragmentExploreDetailsBinding binding;

    private static final String GOOGLE_PHOTO_API_BASE = "https://maps.googleapis.com/maps/api/place/photo";
    private static final String GOOGLE_API_KEY = "AIzaSyCV0swJ8yd1nkcnseX3ITL5sRmm81OJvWM";  // Replace with your actual API key

    private static final String PREFS_FAVES = "FavouritesPrefs";
    private static final String KEY_FAVES = "favourites_list";
    private static final String PREFS_NOTES = "ExploreDetailsPrefs";
    private static final String KEY_NOTES_PREFIX = "notes_";

    private String currentPlaceName = null;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        model = new ViewModelProvider(requireActivity()).get(ModuleViewModel.class);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentExploreDetailsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        resetUI();

        final Bundle args = getArguments();
        final float placeLat = args != null ? args.getFloat("placeLat", 0f) : 0f;
        final float placeLng = args != null ? args.getFloat("placeLng", 0f) : 0f;

        if (isPlaceDetailsPassed()) {
            displayPlaceDetailsFromArgs();
        } else {
            setupModuleObserver();
        }

        setupButtonListeners(placeLat, placeLng, args);
        loadNotes();
    }

    private void resetUI() {
        binding.textViewName.setText("");
        binding.textViewVicinityAddress.setText("");
        binding.textViewTypes.setText("");
        binding.textViewRating.setText("");
        binding.editTextUserNotes.setText("");
        binding.imageViewPlacePhoto.setImageResource(R.drawable.placeholder_image);  // Reset photo as well
    }

    private void setupModuleObserver() {
        model.getCurrentModule().removeObservers(getViewLifecycleOwner());
        model.getCurrentModule().observe(getViewLifecycleOwner(), module -> {
            if (module != null) {
                updateUIWithModule(module);
            }
        });
    }

    private void setupButtonListeners(float placeLat, float placeLng, Bundle args) {
        binding.buttonSecond.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack()
        );

        binding.buttonSaveNotes.setOnClickListener(v -> saveNotes());

        binding.faveButton.setOnClickListener(v -> saveToFavourites(placeLat, placeLng, args));

        binding.mapsButton.setOnClickListener(v -> {
            if (currentPlaceName == null) {
                Toast.makeText(requireContext(), "No place selected for map", Toast.LENGTH_SHORT).show();
                return;
            }
            if (args == null) return;

            Bundle bundle = new Bundle();
            bundle.putString("name", currentPlaceName);
            bundle.putString("vicinity_address", args.getString("vicinity_address", ""));
            bundle.putString("types", args.getString("types", ""));
            bundle.putDouble("rating", args.getDouble("rating", -1));
            bundle.putFloat("placeLat", placeLat);
            bundle.putFloat("placeLng", placeLng);
            bundle.putString("photo_reference", photo_reference);

            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_exploreDetailsFragment_to_mapScreen, bundle);
        });
    }

    private boolean isPlaceDetailsPassed() {
        Bundle args = getArguments();
        return args != null &&
                args.containsKey("name") &&
                args.containsKey("vicinity_address") &&
                args.containsKey("types") &&
                args.containsKey("rating");
    }

    private void displayPlaceDetailsFromArgs() {
        Bundle args = getArguments();
        if (args == null) return;

        Log.d("FavesAdapter", "photo_reference received: '" + photo_reference + "'");

        currentPlaceName = args.getString("name", "Unknown Place");

        String placeName = currentPlaceName;
        String placeVicinity = args.getString("vicinity_address", "N/A");
        String placeTypes = args.getString("types", "N/A");
        double placeRating = args.getDouble("rating", -1);

        binding.textViewName.setText(placeName);
        binding.textViewVicinityAddress.setText(placeVicinity);
        binding.textViewTypes.setText("Types: " + placeTypes);
        binding.textViewRating.setText(placeRating >= 0 ? "Rating: " + placeRating : "Rating: N/A");

        // Assign and display place photo using photo_reference argument
        photo_reference = args.getString("photo_reference", "");
        displayPlacePhoto(photo_reference);

        loadNotes();
    }

    private void updateUIWithModule(Module module) {
        binding.textViewName.setText(module.getCode() + ": " + module.getTitle());
        binding.textViewVicinityAddress.setText(module.getDescription());
        binding.textViewTypes.setText(module.getLearningOutcomes());
        binding.textViewRating.setText("");
        binding.imageViewPlacePhoto.setImageResource(R.drawable.placeholder_image);
    }

    private void saveNotes() {
        if (currentPlaceName == null) {
            Toast.makeText(requireContext(), "No place selected to save notes for", Toast.LENGTH_SHORT).show();
            return;
        }
        String notes = binding.editTextUserNotes.getText().toString();
        requireContext().getSharedPreferences(PREFS_NOTES, 0)
                .edit()
                .putString(KEY_NOTES_PREFIX + currentPlaceName, notes)
                .apply();
        Toast.makeText(requireContext(), "Notes saved", Toast.LENGTH_SHORT).show();
    }

    private void loadNotes() {
        if (currentPlaceName == null) return;
        String savedNotes = requireContext().getSharedPreferences(PREFS_NOTES, 0)
                .getString(KEY_NOTES_PREFIX + currentPlaceName, "");
        binding.editTextUserNotes.setText(savedNotes);
    }

    private void saveToFavourites(float lat, float lng, Bundle args) {
        if (args == null || currentPlaceName == null) {
            Toast.makeText(requireContext(), "No place data to save", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject obj = new JSONObject();
            obj.put("name", currentPlaceName);
            obj.put("vicinity", args.getString("vicinity_address", ""));
            obj.put("types", args.getString("types", ""));
            obj.put("rating", args.getDouble("rating", -1));
            obj.put("lat", lat);
            obj.put("lng", lng);
            obj.put("notes", binding.editTextUserNotes.getText().toString());
            obj.put("photo_reference", photo_reference);
            obj.put("timestamp", System.currentTimeMillis());  // <---- Add this!

            SharedPreferences prefs = requireContext().getSharedPreferences(PREFS_FAVES, 0);
            Set<String> current = new HashSet<>(prefs.getStringSet(KEY_FAVES, new HashSet<>()));

            current.add(obj.toString());
            prefs.edit().putStringSet(KEY_FAVES, current).apply();

            Toast.makeText(requireContext(), "Added to favourites", Toast.LENGTH_SHORT).show();
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(requireContext(), "Failed to save favourite", Toast.LENGTH_SHORT).show();
        }
    }


    private void displayPlacePhoto(String photo_reference) {
        if (photo_reference == null || photo_reference.isEmpty()) {
            binding.imageViewPlacePhoto.setImageResource(R.drawable.placeholder_image); // fallback placeholder
            return;
        }

        // Construct the photo URL
        String photoUrl = buildPhotoUrl(photo_reference);

        Glide.with(this)
                .load(photoUrl)
                .placeholder(R.drawable.placeholder_image) // optional placeholder image
                .error(R.drawable.error_image) // optional error image
                .into(binding.imageViewPlacePhoto);
    }

    private String buildPhotoUrl(String photoReference) {
        return Uri.parse(GOOGLE_PHOTO_API_BASE).buildUpon()
                .appendQueryParameter("maxwidth", "400")
                .appendQueryParameter("photoreference", photoReference)
                .appendQueryParameter("key", GOOGLE_API_KEY)
                .build()
                .toString();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        model.getCurrentModule().removeObservers(getViewLifecycleOwner());
        binding = null;
    }
}
