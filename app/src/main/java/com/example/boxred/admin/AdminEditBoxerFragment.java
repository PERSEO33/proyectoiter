package com.example.boxred.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.boxred.databinding.FragmentAdminEditBoxerBinding;
import com.example.boxred.entrenador.BoxeadorViewModel;
import com.example.boxred.model.Boxeador;

public class AdminEditBoxerFragment extends Fragment {

    private FragmentAdminEditBoxerBinding binding;
    private BoxeadorViewModel viewModel;
    private Boxeador currentBoxer;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminEditBoxerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);

        viewModel.getSelectedBoxeador().observe(getViewLifecycleOwner(), boxeador -> {
            if (boxeador != null) {
                currentBoxer = boxeador;
                rellenarDatos();
            }
        });

        binding.btnGuardarCambiosAdmin.setOnClickListener(v -> guardarCambios());

        binding.btnCancelarAdmin.setOnClickListener(v -> getParentFragmentManager().popBackStack());
    }

    private void rellenarDatos() {
        binding.tvNombreBoxeadorEdit.setText(currentBoxer.getNombre());
        binding.etVictorias.setText(String.valueOf(currentBoxer.getVictorias()));
        binding.etDerrotas.setText(String.valueOf(currentBoxer.getDerrotas()));
        binding.etEmpates.setText(String.valueOf(currentBoxer.getEmpates()));
        binding.etPorcentajeKO.setText(String.valueOf(currentBoxer.getPorcentajeKo()));
        binding.etEstadoLicencia.setText(currentBoxer.getEstadoLicencia());
        binding.etEstadoMedico.setText(currentBoxer.getEstadoMedico());
    }

    private void guardarCambios() {
        if (currentBoxer == null) return;

        try {
            int victorias = Integer.parseInt(binding.etVictorias.getText().toString());
            int derrotas = Integer.parseInt(binding.etDerrotas.getText().toString());
            int empates = Integer.parseInt(binding.etEmpates.getText().toString());
            int ko = Integer.parseInt(binding.etPorcentajeKO.getText().toString());
            String licencia = binding.etEstadoLicencia.getText().toString();
            String medico = binding.etEstadoMedico.getText().toString();

            currentBoxer.setVictorias(victorias);
            currentBoxer.setDerrotas(derrotas);
            currentBoxer.setEmpates(empates);
            currentBoxer.setPorcentajeKo(ko);
            currentBoxer.setEstadoLicencia(licencia);
            currentBoxer.setEstadoMedico(medico);
            
            // Generar el String del record como pide el jefe: V-D-E
            currentBoxer.setRecord(victorias + " - " + derrotas + " - " + empates); 

            viewModel.actualizarBoxeador(currentBoxer);
            
            Toast.makeText(getContext(), "Datos actualizados correctamente", Toast.LENGTH_SHORT).show();
            getParentFragmentManager().popBackStack();

        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Introduce valores numéricos válidos", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
