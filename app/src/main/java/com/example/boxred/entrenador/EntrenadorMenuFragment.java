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
import com.example.boxred.chat.ChatFragment;
import com.example.boxred.databinding.FragmentEntrenadorMenuBinding;

public class EntrenadorMenuFragment extends Fragment {

    private FragmentEntrenadorMenuBinding binding;
    private BoxeadorViewModel viewModel;

    public EntrenadorMenuFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentEntrenadorMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Usamos el ViewModel compartido vinculado a la Activity
        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);

        // Suscribirse a los cambios de datos (Comunicación reactiva)
        viewModel.getNombreEntrenador().observe(getViewLifecycleOwner(), nombre -> {
            binding.tvNombreEntrenador.setText("¡HOLA, " + nombre + "!");
        });

        viewModel.getNombreClub().observe(getViewLifecycleOwner(), club -> {
            Integer num = viewModel.getNumBoxeadores().getValue();
            String count = (num != null) ? " (" + num + " boxeadores)" : "";
            binding.tvInfoClub.setText(club + count);
        });

        viewModel.getNumBoxeadores().observe(getViewLifecycleOwner(), num -> {
            String club = viewModel.getNombreClub().getValue();
            if (club != null) {
                binding.tvInfoClub.setText(club + " (" + num + " boxeadores)");
            }
        });

        // Mis Boxeadores
        binding.rvMisBoxeadoresFila.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext(), androidx.recyclerview.widget.RecyclerView.HORIZONTAL, false));
        com.example.boxred.entrenador.BoxeadorAdapter boxerAdapter = new com.example.boxred.entrenador.BoxeadorAdapter(new java.util.ArrayList<>(), b -> {
            viewModel.selectBoxeador(b);
            navigateTo(new com.example.boxred.entrenador.InformesboxeadorFragment());
        });
        binding.rvMisBoxeadoresFila.setAdapter(boxerAdapter);

        viewModel.getListaBoxeadores().observe(getViewLifecycleOwner(), boxerAdapter::updateData);

        // Ranking Global
        binding.rvRankingGlobal.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        com.example.boxred.model.RankingAdapter rankingAdapter = new com.example.boxred.model.RankingAdapter(new java.util.ArrayList<>());
        binding.rvRankingGlobal.setAdapter(rankingAdapter);

        viewModel.getRankingGlobal().observe(getViewLifecycleOwner(), fighters -> {
            rankingAdapter.updateData(fighters);
        });

        // Configuración de Navegación
        binding.btnVeladas.setOnClickListener(v -> navigateTo(new VeladasPublicasFragment()));

        binding.btnScouter.setOnClickListener(v -> navigateTo(new com.example.boxred.entrenador.SearchBoxerFragment())); 

        binding.btnChatInterclub.setOnClickListener(v -> navigateTo(new ChatFragment()));

        binding.btnGestionMedica.setOnClickListener(v -> Toast.makeText(getContext(), "Gestión Médica: Contactando con delegación...", Toast.LENGTH_SHORT).show());

        binding.btnNavHome.setOnClickListener(v -> { /* Ya estamos en Home */ });
        binding.btnNavClub.setOnClickListener(v -> navigateTo(new MisBoxeadoresFragment()));
        binding.btnVerTodos.setOnClickListener(v -> navigateTo(new MisBoxeadoresFragment()));
        binding.btnNavCalendar.setOnClickListener(v -> navigateTo(new VeladasPublicasFragment()));

        binding.btnLogout.setOnClickListener(v -> logout());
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
