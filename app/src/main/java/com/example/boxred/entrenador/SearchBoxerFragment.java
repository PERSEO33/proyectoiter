package com.example.boxred.entrenador;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.boxred.R;
import com.example.boxred.databinding.FragmentMisBoxeadoresBinding; // Reutilizamos layout de lista

public class SearchBoxerFragment extends Fragment {

    private FragmentMisBoxeadoresBinding binding;
    private BoxeadorViewModel viewModel;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentMisBoxeadoresBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        binding.tvTituloGestion.setText("BC SCOUTER - BUSCAR TALENTOS");
        
        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
        
        binding.rvBoxeadoresList.setLayoutManager(new GridLayoutManager(getContext(), 2));
        BoxeadorAdapter adapter = new BoxeadorAdapter(new java.util.ArrayList<>(), b -> {
            viewModel.selectBoxeador(b);
            androidx.fragment.app.FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new InformesboxeadorFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });
        binding.rvBoxeadoresList.setAdapter(adapter);

        viewModel.getListaBoxeadores().observe(getViewLifecycleOwner(), adapter::updateData);
        
        binding.btnBack.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });

        // Cargar todos los boxeadores del sistema
        viewModel.buscarTodosLosBoxeadores();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
