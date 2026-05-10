package com.example.boxred.entrenador;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.boxred.databinding.FragmentInformesboxeadorBinding;

public class InformesboxeadorFragment extends Fragment {

    private FragmentInformesboxeadorBinding binding;
    private BoxeadorViewModel viewModel;

    public InformesboxeadorFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentInformesboxeadorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);

        viewModel.getSelectedBoxeador().observe(getViewLifecycleOwner(), boxeador -> {
            if (boxeador != null) {
                binding.tvRecord.setText(boxeador.getRecord());
                binding.tvKoValue.setText(boxeador.getPorcentajeKo() + "%");
                binding.tvGolpesPoderValue.setText(boxeador.getPorcentajeGolpesPoder() + "%");
                binding.tvGolpesCombateValue.setText(String.valueOf(boxeador.getGolpesPorCombate()));
                binding.tvCategoriaValue.setText(boxeador.getCategoria());
                binding.tvProximoRivalValue.setText(boxeador.getProximoRival());
            }
        });

        binding.btnBackHeader.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
