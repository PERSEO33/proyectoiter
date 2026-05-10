package com.example.boxred.boxeador;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.boxred.databinding.FragmentBoxeadorDashboardBinding;

public class BoxeadorDashboardFragment extends Fragment {

    private FragmentBoxeadorDashboardBinding binding;

    public BoxeadorDashboardFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBoxeadorDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Aquí cargaríamos los datos reales desde Firebase
        setupDummyData();
    }

    private void setupDummyData() {
        // Por ahora cargamos datos de prueba para la demo
        binding.tvBoxerName.setText("Canelo Álvarez");
        binding.tvRecord.setText("60-2-2 (39 KOs)");
        binding.tvWeightClass.setText("Categoría Supermedio");
        binding.tvNextOpponent.setText("Dmitry Bivol");
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
