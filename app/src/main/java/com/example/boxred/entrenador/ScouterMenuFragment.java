package com.example.boxred.entrenador;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.boxred.R;
import com.example.boxred.VeladasPublicasFragment;
import com.example.boxred.databinding.FragmentScouterMenuBinding;
import com.example.boxred.model.RankingAdapter;

public class ScouterMenuFragment extends Fragment {

    private FragmentScouterMenuBinding binding;
    private BoxeadorViewModel viewModel;

    public ScouterMenuFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentScouterMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);

        viewModel.getNombreEntrenador().observe(getViewLifecycleOwner(), nombre -> {
            binding.tvNombreScouter.setText("OJEADOR: " + nombre);
        });

        // Se han eliminado Veladas, Clubes y Ranking Global por petición del usuario para simplificar el rol de Scouter

        // Botones
        binding.btnBuscarBoxeadores.setOnClickListener(v -> navigateTo(new com.example.boxred.entrenador.SearchBoxerFragment()));
        // Se han eliminado Veladas y Clubes por petición del usuario para simplificar el rol de Scouter
        
        // Agregar botón de chat (al pulsar en el logo)
        binding.ivLogoFeb.setOnClickListener(v -> navigateTo(new com.example.boxred.chat.ChatFragment()));
        
        binding.btnLogout.setOnClickListener(v -> {
            logout();
        });
        binding.btnBack.setOnClickListener(v -> {
            logout();
        });
    }

    private void logout() {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new com.example.boxred.login_registro.IniciosesionFragment())
                .commit();
    }

    private void navigateTo(Fragment fragment) {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
