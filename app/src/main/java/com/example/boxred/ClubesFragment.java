package com.example.boxred;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.boxred.databinding.FragmentClubesBinding;
import com.example.boxred.entrenador.BoxeadorViewModel;
import com.example.boxred.model.ClubAdapter;
import com.example.boxred.model.VercelService;
import java.util.ArrayList;

public class ClubesFragment extends Fragment {

    private FragmentClubesBinding binding;
    private BoxeadorViewModel viewModel;
    private ClubAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentClubesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
        
        binding.rvClubes.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new ClubAdapter(new ArrayList<>());
        binding.rvClubes.setAdapter(adapter);

        binding.btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        fetchClubes();
    }

    private void fetchClubes() {
        binding.progressBar.setVisibility(View.VISIBLE);
        new Thread(() -> {
            try {
                String token = viewModel.getAccessToken();
                if (token != null) {
                    final var list = VercelService.getAllClubs(token);
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            binding.progressBar.setVisibility(View.GONE);
                            if (list != null && !list.isEmpty()) {
                                adapter.updateData(list);
                                binding.tvSinClubes.setVisibility(View.GONE);
                            } else {
                                binding.tvSinClubes.setVisibility(View.VISIBLE);
                            }
                        });
                    }
                }
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        binding.progressBar.setVisibility(View.GONE);
                        binding.tvSinClubes.setText("Error al cargar clubes");
                        binding.tvSinClubes.setVisibility(View.VISIBLE);
                    });
                }
            }
        }).start();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
