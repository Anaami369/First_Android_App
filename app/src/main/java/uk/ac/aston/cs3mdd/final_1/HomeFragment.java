package uk.ac.aston.cs3mdd.final_1;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import uk.ac.aston.cs3mdd.final_1.databinding.FragmentHomeBinding;

/** Home page */
public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private static final String TAG = "AVP";

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Handle button click for Explore
        binding.btnExplore.setOnClickListener(v -> {
            // Example: Navigate to ExploreFragment (replace with your actual action)
            Navigation.findNavController(v).navigate(R.id.action_HomeFragment_to_ExploreFragment);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
