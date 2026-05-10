package com.example.boxred.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.boxred.R;
import com.example.boxred.databinding.FragmentMisBoxeadoresBinding;
import com.example.boxred.entrenador.BoxeadorAdapter;
import com.example.boxred.entrenador.BoxeadorViewModel;

public class AdminBoxersListFragment extends Fragment {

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
        
        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
        binding.tvTituloGestion.setText("GESTIÓN GLOBAL");

        binding.rvBoxeadoresList.setLayoutManager(new LinearLayoutManager(getContext()));
        
        viewModel.getListaBoxeadores().observe(getViewLifecycleOwner(), lista -> {
            BoxeadorAdapter adapter = new BoxeadorAdapter(lista, boxeador -> {
                viewModel.selectBoxeador(boxeador);
                navigateToEdit();
            });
            binding.rvBoxeadoresList.setAdapter(adapter);
        });

        binding.btnBack.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });
    }

    private void navigateToEdit() {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new AdminEditBoxerFragment());
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
