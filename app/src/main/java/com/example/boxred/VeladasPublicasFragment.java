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
import com.example.boxred.databinding.FragmentVeladasPublicasBinding;
import com.example.boxred.model.EventoAdapter;

public class VeladasPublicasFragment extends Fragment {

    private FragmentVeladasPublicasBinding binding;
    private VeladasViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentVeladasPublicasBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(VeladasViewModel.class);

        binding.rvVeladas.setLayoutManager(new LinearLayoutManager(getContext()));
        
        viewModel.getVeladas().observe(getViewLifecycleOwner(), veladas -> {
            if (veladas != null && !veladas.isEmpty()) {
                EventoAdapter adapter = new EventoAdapter(veladas);
                binding.rvVeladas.setAdapter(adapter);
                binding.tvSinVeladas.setVisibility(View.GONE);
            } else {
                binding.tvSinVeladas.setVisibility(View.VISIBLE);
            }
        });

        binding.btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        viewModel.fetchVeladas();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}