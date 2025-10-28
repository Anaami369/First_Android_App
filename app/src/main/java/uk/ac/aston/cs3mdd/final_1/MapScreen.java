package uk.ac.aston.cs3mdd.final_1;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.*;
import com.google.android.gms.maps.model.*;

import org.json.JSONArray;
import org.json.JSONObject;

import uk.ac.aston.cs3mdd.final_1.databinding.FragmentMapScreenBinding;

public class MapScreen extends Fragment implements OnMapReadyCallback {

    private GoogleMap map;
    private FragmentMapScreenBinding binding;

    private static final double DEFAULT_LATITUDE = 52.4862;
    private static final double DEFAULT_LONGITUDE = -1.8904;

    private String placeName = "Place";
    private double latitude = DEFAULT_LATITUDE;
    private double longitude = DEFAULT_LONGITUDE;

    private FusedLocationProviderClient fusedLocationClient;
    private RequestQueue requestQueue;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;
    private static final String API_KEY = "AIzaSyCR2_7VNwkmZJ50tW4zSfJ1ofHWXqSE5fM";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMapScreenBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (getArguments() != null) {
            placeName = getArguments().getString("name", placeName);
            latitude = getArguments().getFloat("placeLat", (float) DEFAULT_LATITUDE);
            longitude = getArguments().getFloat("placeLng", (float) DEFAULT_LONGITUDE);
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity());
        requestQueue = Volley.newRequestQueue(requireContext());

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        binding.backButton.setOnClickListener(v ->
                NavHostFragment.findNavController(this).popBackStack()
        );
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        map = googleMap;

        if (ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            // Request permissions
            requestPermissions(new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        map.setMyLocationEnabled(true);

        // Get current location and then draw route
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                LatLng userLatLng = new LatLng(location.getLatitude(), location.getLongitude());
                LatLng placeLatLng = new LatLng(latitude, longitude);

                // Add markers
                map.addMarker(new MarkerOptions().position(userLatLng).title("You are here"));
                map.addMarker(new MarkerOptions().position(placeLatLng).title(placeName));

                // Zoom out to fit both markers
                LatLngBounds.Builder builder = new LatLngBounds.Builder();
                builder.include(userLatLng);
                builder.include(placeLatLng);
                map.moveCamera(CameraUpdateFactory.newLatLngBounds(builder.build(), 100));

                // Fetch and draw route
                fetchRoute(userLatLng, placeLatLng);
            } else {
                // If location is null, just show place marker
                LatLng placeLatLng = new LatLng(latitude, longitude);
                map.addMarker(new MarkerOptions().position(placeLatLng).title(placeName));
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(placeLatLng, 15f));
            }
        });
    }

    private void fetchRoute(LatLng origin, LatLng destination) {
        String url = "https://maps.googleapis.com/maps/api/directions/json?" +
                "origin=" + origin.latitude + "," + origin.longitude +
                "&destination=" + destination.latitude + "," + destination.longitude +
                "&key=" + API_KEY;


        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONArray routes = response.getJSONArray("routes");
                        if (routes.length() > 0) {
                            JSONObject route = routes.getJSONObject(0);
                            JSONObject overviewPolyline = route.getJSONObject("overview_polyline");
                            String points = overviewPolyline.getString("points");

                            // Decode polyline and draw on map
                            PolylineOptions polylineOptions = new PolylineOptions()
                                    .addAll(decodePoly(points))
                                    .color(0xFF0000FF) // Blue color
                                    .width(10f);

                            map.addPolyline(polylineOptions);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                },
                error -> {
                    // Handle errors here
                });

        requestQueue.add(request);
    }

    // Utility method to decode polyline points
    private static java.util.List<LatLng> decodePoly(String encoded) {
        java.util.List<LatLng> poly = new java.util.ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlat = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lat += dlat;

            shift = 0;
            result = 0;
            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);
            int dlng = ((result & 1) != 0 ? ~(result >> 1) : (result >> 1));
            lng += dlng;

            LatLng p = new LatLng((lat / 1E5), (lng / 1E5));
            poly.add(p);
        }

        return poly;
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                if (map != null) {
                    onMapReady(map);
                }
            } else {
                // Permission denied - show message or fallback
            }
        }
    }
}
