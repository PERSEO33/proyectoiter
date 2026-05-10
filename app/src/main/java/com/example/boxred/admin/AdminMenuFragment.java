package com.example.boxred.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.boxred.R;
import com.example.boxred.databinding.FragmentAdminMenuBinding;
import com.example.boxred.login_registro.IniciosesionFragment;

public class AdminMenuFragment extends Fragment {

    private FragmentAdminMenuBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAdminMenuBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnGestionarBoxeadores.setOnClickListener(v -> {
            // Navegar a la lista de gestión global
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new AdminBoxersListFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });

        binding.btnLogout.setOnClickListener(v -> logout());
        binding.btnBack.setOnClickListener(v -> logout());
    }

    private void logout() {
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new IniciosesionFragment())
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
