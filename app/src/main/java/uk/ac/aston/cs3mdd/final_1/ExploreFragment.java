package uk.ac.aston.cs3mdd.final_1;

import android.Manifest;
import android.content.pm.PackageManager;
import android.graphics.Rect;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import Model.DisplayPlace;
import Model.PlaceAdapter;
import uk.ac.aston.cs3mdd.final_1.databinding.FragmentExploreBinding;

public class ExploreFragment extends Fragment {

    private FragmentExploreBinding binding;
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 100;
    private FusedLocationProviderClient fusedLocationClient;
    private RequestQueue requestQueue;
    private final List<DisplayPlace> displayPlaces = new ArrayList<>();
    private PlaceAdapter adapter;
    private String currentFilter = "All";
    private String nextPageToken = null;
    private boolean isFetchingPages = false;
    private final String API_KEY = "AIzaSyCV0swJ8yd1nkcnseX3ITL5sRmm81OJvWM";
    private final Set<String> placeIdsSet = new HashSet<>();

    private static final Map<String, String> TYPE_FRIENDLY_NAMES = new HashMap<>();
    private static final Map<String, String> FRIENDLY_TO_API_TYPE = new HashMap<>();

    static {
        TYPE_FRIENDLY_NAMES.put("accounting", "Accounting");
        TYPE_FRIENDLY_NAMES.put("airport", "Airport");
        TYPE_FRIENDLY_NAMES.put("amusement_park", "Amusement Park");
        TYPE_FRIENDLY_NAMES.put("aquarium", "Aquarium");
        TYPE_FRIENDLY_NAMES.put("art_gallery", "Art Gallery");
        TYPE_FRIENDLY_NAMES.put("atm", "ATM");
        TYPE_FRIENDLY_NAMES.put("bakery", "Bakery");
        TYPE_FRIENDLY_NAMES.put("bank", "Bank");
        TYPE_FRIENDLY_NAMES.put("bar", "Bar");
        TYPE_FRIENDLY_NAMES.put("beauty_salon", "Beauty Salon");
        TYPE_FRIENDLY_NAMES.put("bicycle_store", "Bicycle Store");
        TYPE_FRIENDLY_NAMES.put("book_store", "Book Store");
        TYPE_FRIENDLY_NAMES.put("bowling_alley", "Bowling Alley");
        TYPE_FRIENDLY_NAMES.put("bus_station", "Bus Station");
        TYPE_FRIENDLY_NAMES.put("cafe", "Cafe");
        TYPE_FRIENDLY_NAMES.put("campground", "Campground");
        TYPE_FRIENDLY_NAMES.put("car_dealer", "Car Dealer");
        TYPE_FRIENDLY_NAMES.put("car_rental", "Car Rental");
        TYPE_FRIENDLY_NAMES.put("car_repair", "Car Repair");
        TYPE_FRIENDLY_NAMES.put("car_wash", "Car Wash");
        TYPE_FRIENDLY_NAMES.put("casino", "Casino");
        TYPE_FRIENDLY_NAMES.put("cemetery", "Cemetery");
        TYPE_FRIENDLY_NAMES.put("church", "Church");
        TYPE_FRIENDLY_NAMES.put("city_hall", "City Hall");
        TYPE_FRIENDLY_NAMES.put("clothing_store", "Clothing Store");
        TYPE_FRIENDLY_NAMES.put("convenience_store", "Convenience Store");
        TYPE_FRIENDLY_NAMES.put("courthouse", "Courthouse");
        TYPE_FRIENDLY_NAMES.put("dentist", "Dentist");
        TYPE_FRIENDLY_NAMES.put("department_store", "Department Store");
        TYPE_FRIENDLY_NAMES.put("doctor", "Doctor");
        TYPE_FRIENDLY_NAMES.put("drugstore", "Drugstore");
        TYPE_FRIENDLY_NAMES.put("electrician", "Electrician");
        TYPE_FRIENDLY_NAMES.put("electronics_store", "Electronics Store");
        TYPE_FRIENDLY_NAMES.put("embassy", "Embassy");
        TYPE_FRIENDLY_NAMES.put("fire_station", "Fire Station");
        TYPE_FRIENDLY_NAMES.put("florist", "Florist");
        TYPE_FRIENDLY_NAMES.put("funeral_home", "Funeral Home");
        TYPE_FRIENDLY_NAMES.put("furniture_store", "Furniture Store");
        TYPE_FRIENDLY_NAMES.put("gas_station", "Gas Station");
        TYPE_FRIENDLY_NAMES.put("gym", "Gym");
        TYPE_FRIENDLY_NAMES.put("hair_care", "Hair Care");
        TYPE_FRIENDLY_NAMES.put("hardware_store", "Hardware Store");
        TYPE_FRIENDLY_NAMES.put("hindu_temple", "Hindu Temple");
        TYPE_FRIENDLY_NAMES.put("home_goods_store", "Home Goods Store");
        TYPE_FRIENDLY_NAMES.put("hospital", "Hospital");
        TYPE_FRIENDLY_NAMES.put("insurance_agency", "Insurance Agency");
        TYPE_FRIENDLY_NAMES.put("jewelry_store", "Jewelry Store");
        TYPE_FRIENDLY_NAMES.put("laundry", "Laundry");
        TYPE_FRIENDLY_NAMES.put("lawyer", "Lawyer");
        TYPE_FRIENDLY_NAMES.put("library", "Library");
        TYPE_FRIENDLY_NAMES.put("light_rail_station", "Light Rail Station");
        TYPE_FRIENDLY_NAMES.put("liquor_store", "Liquor Store");
        TYPE_FRIENDLY_NAMES.put("local_government_office", "Local Government Office");
        TYPE_FRIENDLY_NAMES.put("locksmith", "Locksmith");
        TYPE_FRIENDLY_NAMES.put("lodging", "Lodging");
        TYPE_FRIENDLY_NAMES.put("meal_delivery", "Meal Delivery");
        TYPE_FRIENDLY_NAMES.put("meal_takeaway", "Meal Takeaway");
        TYPE_FRIENDLY_NAMES.put("movie_rental", "Movie Rental");
        TYPE_FRIENDLY_NAMES.put("movie_theater", "Movie Theater");
        TYPE_FRIENDLY_NAMES.put("moving_company", "Moving Company");
        TYPE_FRIENDLY_NAMES.put("museum", "Museum");
        TYPE_FRIENDLY_NAMES.put("night_club", "Night Club");
        TYPE_FRIENDLY_NAMES.put("painter", "Painter");
        TYPE_FRIENDLY_NAMES.put("park", "Park");
        TYPE_FRIENDLY_NAMES.put("parking", "Parking");
        TYPE_FRIENDLY_NAMES.put("pet_store", "Pet Store");
        TYPE_FRIENDLY_NAMES.put("pharmacy", "Pharmacy");
        TYPE_FRIENDLY_NAMES.put("physiotherapist", "Physiotherapist");
        TYPE_FRIENDLY_NAMES.put("plumber", "Plumber");
        TYPE_FRIENDLY_NAMES.put("police", "Police");
        TYPE_FRIENDLY_NAMES.put("post_office", "Post Office");
        TYPE_FRIENDLY_NAMES.put("primary_school", "Primary School");
        TYPE_FRIENDLY_NAMES.put("real_estate_agency", "Real Estate Agency");
        TYPE_FRIENDLY_NAMES.put("restaurant", "Restaurant");
        TYPE_FRIENDLY_NAMES.put("roofing_contractor", "Roofing Contractor");
        TYPE_FRIENDLY_NAMES.put("rv_park", "RV Park");
        TYPE_FRIENDLY_NAMES.put("school", "School");
        TYPE_FRIENDLY_NAMES.put("secondary_school", "Secondary School");
        TYPE_FRIENDLY_NAMES.put("shoe_store", "Shoe Store");
        TYPE_FRIENDLY_NAMES.put("shopping_mall", "Shopping Mall");
        TYPE_FRIENDLY_NAMES.put("spa", "Spa");
        TYPE_FRIENDLY_NAMES.put("stadium", "Stadium");
        TYPE_FRIENDLY_NAMES.put("storage", "Storage");
        TYPE_FRIENDLY_NAMES.put("store", "Store");
        TYPE_FRIENDLY_NAMES.put("subway_station", "Subway Station");
        TYPE_FRIENDLY_NAMES.put("supermarket", "Supermarket");
        TYPE_FRIENDLY_NAMES.put("synagogue", "Synagogue");
        TYPE_FRIENDLY_NAMES.put("taxi_stand", "Taxi Stand");
        TYPE_FRIENDLY_NAMES.put("tourist_attraction", "Tourist Attraction");
        TYPE_FRIENDLY_NAMES.put("train_station", "Train Station");
        TYPE_FRIENDLY_NAMES.put("transit_station", "Transit Station");
        TYPE_FRIENDLY_NAMES.put("travel_agency", "Travel Agency");
        TYPE_FRIENDLY_NAMES.put("university", "University");
        TYPE_FRIENDLY_NAMES.put("veterinary_care", "Veterinary Care");
        TYPE_FRIENDLY_NAMES.put("zoo", "Zoo");

        for (Map.Entry<String, String> entry : TYPE_FRIENDLY_NAMES.entrySet()) {
            FRIENDLY_TO_API_TYPE.put(entry.getValue(), entry.getKey());
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentExploreBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupSpinner();
        setupRecyclerView();
        setupSearch();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        requestQueue = Volley.newRequestQueue(requireContext());

        checkLocationPermissionAndFetch();
    }

    private void setupSpinner() {
        // Get all filter names and sort alphabetically
        List<String> filterNames = new ArrayList<>(FRIENDLY_TO_API_TYPE.keySet());
        Collections.sort(filterNames, String.CASE_INSENSITIVE_ORDER);

        // Create array with "All" first followed by sorted filter names
        String[] placeTypes = new String[filterNames.size() + 1];
        placeTypes[0] = "All";
        System.arraycopy(filterNames.toArray(), 0, placeTypes, 1, filterNames.size());

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                requireContext(),
                R.layout.spinner_item,
                placeTypes
        );
        spinnerAdapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        binding.typeFilterSpinner.setAdapter(spinnerAdapter);

        binding.typeFilterSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentFilter = (String) parent.getItemAtPosition(position);
                getUserLocationAndFetchPlaces(currentFilter);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupRecyclerView() {
        int spacingInPixels = getResources().getDimensionPixelSize(R.dimen.recycler_item_spacing);
        binding.placesRecyclerView.addItemDecoration(new RecyclerView.ItemDecoration() {
            @Override
            public void getItemOffsets(@NonNull Rect outRect, @NonNull View view,
                                       @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
                outRect.bottom = spacingInPixels;
            }
        });

        adapter = new PlaceAdapter(displayPlaces, place -> {
            Bundle bundle = new Bundle();
            bundle.putString("name", place.getName());
            bundle.putString("vicinity_address", place.getAddress());
            bundle.putString("types", place.getTypesAsString());
            bundle.putDouble("rating", place.getRating());
            bundle.putString("photo_reference", place.getPhotoReference());
            bundle.putFloat("placeLat", (float) place.getLatitude());
            bundle.putFloat("placeLng", (float) place.getLongitude());

            NavHostFragment.findNavController(this).navigate(R.id.action_ExploreFragment_to_exploreDetailsFragment, bundle);
        });

        binding.placesRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.placesRecyclerView.setAdapter(adapter);
    }

    private void setupSearch() {
        binding.searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch();
                return true;
            }
            return false;
        });

        binding.searchButton.setOnClickListener(v -> performSearch());
    }

    private void performSearch() {
        String query = binding.searchEditText.getText().toString().trim();
        if (!query.isEmpty()) {
            displayPlaces.clear();
            placeIdsSet.clear();
            adapter.notifyDataSetChanged();

            if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                fusedLocationClient.getLastLocation()
                        .addOnSuccessListener(location -> {
                            if (location != null) {
                                fetchPlacesByName(location, query.toLowerCase());
                            } else {
                                Toast.makeText(requireContext(), "Unable to get location", Toast.LENGTH_SHORT).show();
                            }
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(requireContext(), "Location error", Toast.LENGTH_SHORT).show());
            }
        } else {
            getUserLocationAndFetchPlaces(currentFilter);
        }
    }

    private void checkLocationPermissionAndFetch() {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE
            );
        } else {
            getUserLocationAndFetchPlaces(currentFilter);
        }
    }

    private void getUserLocationAndFetchPlaces(String filterType) {
        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        fetchNearbyPlaces(location, filterType);
                    } else {
                        Toast.makeText(requireContext(), "Location not available", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(requireContext(), "Location error", Toast.LENGTH_SHORT).show());
    }

    private void fetchNearbyPlaces(Location userLocation, String filterType) {
        displayPlaces.clear();
        placeIdsSet.clear();
        adapter.notifyDataSetChanged();

        String url;

        if (!filterType.equalsIgnoreCase("all")) {
            String apiType = FRIENDLY_TO_API_TYPE.get(filterType);
            if (apiType != null) {
                // For two-word filters, we need to use both the type and keyword parameters
                if (filterType.contains(" ")) {
                    url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                            "location=" + userLocation.getLatitude() + "," + userLocation.getLongitude() +
                            "&radius=15000" +
                            "&type=" + apiType +
                            "&keyword=" + filterType.toLowerCase().replace(" ", "+") +
                            "&key=" + API_KEY;
                } else {
                    url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                            "location=" + userLocation.getLatitude() + "," + userLocation.getLongitude() +
                            "&radius=15000" +
                            "&type=" + apiType +
                            "&key=" + API_KEY;
                }
            } else {
                // Fallback to keyword search for unrecognized filters
                url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                        "location=" + userLocation.getLatitude() + "," + userLocation.getLongitude() +
                        "&radius=15000" +
                        "&keyword=" + filterType.toLowerCase().replace(" ", "+") +
                        "&key=" + API_KEY;
            }
        } else {
            url = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                    "location=" + userLocation.getLatitude() + "," + userLocation.getLongitude() +
                    "&radius=15000" +
                    "&key=" + API_KEY;
        }

        fetchPlacesPage(url, userLocation, filterType);
    }

    private String buildPlacesUrl(Location userLocation, String filterType) {
        String baseUrl = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                "location=" + userLocation.getLatitude() + "," + userLocation.getLongitude() +
                "&radius=15000";

        if (!filterType.equalsIgnoreCase("all")) {
            String apiType = FRIENDLY_TO_API_TYPE.get(filterType);
            if (apiType != null) {
                baseUrl += "&type=" + apiType;
            } else {
                baseUrl += "&keyword=" + filterType.toLowerCase().replace(" ", "+");
            }
        }

        return baseUrl + "&key=" + API_KEY;
    }

    private void fetchPlacesByName(Location userLocation, String nameQuery) {
        String url = buildPlacesUrl(userLocation, currentFilter);
        if (!nameQuery.isEmpty()) {
            url += "&keyword=" + nameQuery;
        }

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");
                        List<DisplayPlace> matchingPlaces = new ArrayList<>();

                        for (int i = 0; i < results.length(); i++) {
                            JSONObject placeJson = results.getJSONObject(i);
                            String placeId = placeJson.optString("place_id");

                            if (placeIdsSet.contains(placeId)) continue;
                            placeIdsSet.add(placeId);

                            String name = placeJson.optString("name");
                            if (!nameQuery.isEmpty() && !name.toLowerCase().contains(nameQuery.toLowerCase())) {
                                continue;
                            }

                            String address = placeJson.optString("vicinity");

                            JSONArray typesArray = placeJson.optJSONArray("types");
                            List<String> friendlyTypesList = new ArrayList<>();

                            if (typesArray != null) {
                                for (int t = 0; t < typesArray.length(); t++) {
                                    String rawType = typesArray.getString(t);
                                    String friendlyName = TYPE_FRIENDLY_NAMES.get(rawType);
                                    if (friendlyName != null && !friendlyTypesList.contains(friendlyName)) {
                                        friendlyTypesList.add(friendlyName);
                                    }
                                }
                            }

                            double rating = placeJson.optDouble("rating", -1);
                            String photoRef = null;
                            if (placeJson.has("photos")) {
                                JSONArray photosArray = placeJson.getJSONArray("photos");
                                if (photosArray.length() > 0) {
                                    photoRef = photosArray.getJSONObject(0).optString("photo_reference");
                                }
                            }

                            JSONObject locationJson = placeJson.getJSONObject("geometry").getJSONObject("location");
                            double lat = locationJson.getDouble("lat");
                            double lng = locationJson.getDouble("lng");

                            float[] resultsArray = new float[1];
                            Location.distanceBetween(
                                    userLocation.getLatitude(), userLocation.getLongitude(),
                                    lat, lng,
                                    resultsArray
                            );
                            double distanceKm = resultsArray[0] / 1000.0;

                            DisplayPlace place = new DisplayPlace(
                                    name,
                                    address,
                                    friendlyTypesList,
                                    rating,
                                    photoRef,
                                    lat,
                                    lng,
                                    distanceKm
                            );

                            matchingPlaces.add(place);
                        }

                        displayPlaces.addAll(matchingPlaces);
                        Collections.sort(displayPlaces, (p1, p2) -> Double.compare(p1.getDistanceKm(), p2.getDistanceKm()));
                        adapter.notifyDataSetChanged();

                    } catch (JSONException e) {
                        Toast.makeText(requireContext(), "Error parsing results", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(requireContext(), "Search failed", Toast.LENGTH_SHORT).show());

        requestQueue.add(request);
    }

    private void fetchPlacesPage(String url, Location userLocation, String filterType) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray results = response.getJSONArray("results");

                        for (int i = 0; i < results.length(); i++) {
                            JSONObject placeJson = results.getJSONObject(i);
                            String placeId = placeJson.optString("place_id");

                            if (placeIdsSet.contains(placeId)) continue;
                            placeIdsSet.add(placeId);

                            String name = placeJson.optString("name");
                            String address = placeJson.optString("vicinity");

                            JSONArray typesArray = placeJson.optJSONArray("types");
                            List<String> friendlyTypesList = new ArrayList<>();

                            if (typesArray != null) {
                                for (int t = 0; t < typesArray.length(); t++) {
                                    String rawType = typesArray.getString(t);
                                    String friendlyName = TYPE_FRIENDLY_NAMES.get(rawType);
                                    if (friendlyName != null && !friendlyTypesList.contains(friendlyName)) {
                                        friendlyTypesList.add(friendlyName);
                                    }
                                }
                            }

                            double rating = placeJson.optDouble("rating", -1);
                            String photoRef = null;
                            if (placeJson.has("photos")) {
                                JSONArray photosArray = placeJson.getJSONArray("photos");
                                if (photosArray.length() > 0) {
                                    photoRef = photosArray.getJSONObject(0).optString("photo_reference");
                                }
                            }

                            JSONObject locationJson = placeJson.getJSONObject("geometry").getJSONObject("location");
                            double lat = locationJson.getDouble("lat");
                            double lng = locationJson.getDouble("lng");

                            float[] resultsArray = new float[1];
                            Location.distanceBetween(
                                    userLocation.getLatitude(), userLocation.getLongitude(),
                                    lat, lng,
                                    resultsArray
                            );
                            double distanceKm = resultsArray[0] / 1000.0;

                            DisplayPlace place = new DisplayPlace(
                                    name,
                                    address,
                                    friendlyTypesList,
                                    rating,
                                    photoRef,
                                    lat,
                                    lng,
                                    distanceKm
                            );

                            displayPlaces.add(place);
                        }

                        Collections.sort(displayPlaces, (p1, p2) -> Double.compare(p1.getDistanceKm(), p2.getDistanceKm()));
                        adapter.notifyDataSetChanged();

                        if (response.has("next_page_token")) {
                            nextPageToken = response.getString("next_page_token");
                            new android.os.Handler().postDelayed(() -> {
                                String nextPageUrl = "https://maps.googleapis.com/maps/api/place/nearbysearch/json?" +
                                        "pagetoken=" + nextPageToken +
                                        "&key=" + API_KEY;
                                fetchPlacesPage(nextPageUrl, userLocation, filterType);
                            }, 2000);
                        } else {
                            isFetchingPages = false;
                        }

                    } catch (JSONException e) {
                        Toast.makeText(requireContext(), "Error parsing places", Toast.LENGTH_SHORT).show();
                        isFetchingPages = false;
                    }
                },
                error -> {
                    Toast.makeText(requireContext(), "Failed to fetch places", Toast.LENGTH_SHORT).show();
                    isFetchingPages = false;
                });

        requestQueue.add(request);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserLocationAndFetchPlaces("All");
            } else {
                Toast.makeText(requireContext(), "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        getUserLocationAndFetchPlaces(currentFilter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (requestQueue != null) {
            requestQueue.cancelAll(this);
        }
        binding = null;
    }
}