package com.example.boxred.login_registro;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.boxred.R;
import com.example.boxred.VeladasPublicasFragment;
import com.example.boxred.boxeador.BoxeaodorFragment;
import com.example.boxred.databinding.FragmentRegistroBinding;
import com.example.boxred.entrenador.EntrenadorMenuFragment;
import com.example.boxred.entrenador.BoxeadorViewModel;
import com.example.boxred.model.User;
import com.example.boxred.model.VercelService;

import org.json.JSONObject;

public class RegistroFragment extends Fragment {

    private FragmentRegistroBinding binding;

    public RegistroFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentRegistroBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.rgRoles.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbBoxeador || checkedId == R.id.rbEntrenador) {
                binding.tilGymId.setVisibility(View.VISIBLE);
            } else {
                binding.tilGymId.setVisibility(View.GONE);
                binding.etGymId.setText("");
            }
        });

        binding.tvYaTienesCuenta.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new IniciosesionFragment())
                    .commit();
        });

        binding.btnRegistrar.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            String nombre = binding.etNombre.getText().toString().trim();
            int selectedId = binding.rgRoles.getCheckedRadioButtonId();

            if (email.isEmpty() || password.isEmpty() || nombre.isEmpty() || selectedId == -1) {
                Toast.makeText(getContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show();
                return;
            }

            String rol;
            if (selectedId == R.id.rbBoxeador) rol = "BOXEADOR";
            else if (selectedId == R.id.rbEntrenador) rol = "ENTRENADOR";
            else if (selectedId == R.id.rbScouter) rol = "SCOUTER";
            else rol = "PUBLICO";

            String gymIdStr = binding.etGymId.getText().toString().trim();
            if (rol.equals("BOXEADOR") || rol.equals("ENTRENADOR")) {
                if (gymIdStr.isEmpty() || !gymIdStr.matches("\\d+")) {
                    Toast.makeText(getContext(), "El ID del Gimnasio es obligatorio y debe ser numérico", Toast.LENGTH_SHORT).show();
                    return;
                }
            }

            binding.btnRegistrar.setEnabled(false);
            registrarEnVercel(email, password, nombre, rol, gymIdStr);
        });
    }

    private void registrarEnVercel(String email, String password, String nombre, String rol, String gymId) {
        new Thread(() -> {
            try {
                String response = VercelService.register(email, password, nombre, rol, gymId);
                
                if (response != null) {
                    JSONObject json = new JSONObject(response);
                    JSONObject profileJson = json.optJSONObject("profile");
                    
                    if (profileJson != null) {
                        String id = profileJson.optString("id");
                        User newUser = new User(id, nombre, email, rol, "");
                        if (!gymId.isEmpty() && !gymId.equals("null")) {
                            newUser.setGymId(gymId);
                        }

                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                binding.btnRegistrar.setEnabled(true);
                                
                                BoxeadorViewModel viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
                                viewModel.setUsuarioLogueado(newUser);
                                
                                Toast.makeText(getContext(), "Registro completado con éxito", Toast.LENGTH_LONG).show();
                                navegarSegunRol(rol);
                            });
                        }
                    }
                } else {
                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            binding.btnRegistrar.setEnabled(true);
                            Toast.makeText(getContext(), "Error al registrar: posible email duplicado o formato inválido", Toast.LENGTH_LONG).show();
                        });
                    }
                }
            } catch (Exception e) {
                Log.e("REGISTRO_ERROR", e.getMessage(), e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        binding.btnRegistrar.setEnabled(true);
                        Toast.makeText(getContext(), "Error al conectar con la API de Vercel.", Toast.LENGTH_LONG).show();
                    });
                }
            }
        }).start();
    }

    private void navegarSegunRol(String rol) {
        Fragment nextFragment;
        if (rol.equals("BOXEADOR")) {
            nextFragment = new BoxeaodorFragment();
        } else if (rol.equals("ENTRENADOR")) {
            nextFragment = new EntrenadorMenuFragment();
        } else if (rol.equals("SCOUTER")) {
            nextFragment = new com.example.boxred.entrenador.ScouterMenuFragment();
        } else if (rol.equals("PUBLICO")) {
            nextFragment = new VeladasPublicasFragment();
        } else {
            nextFragment = new VeladasPublicasFragment();
        }

        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, nextFragment)
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
