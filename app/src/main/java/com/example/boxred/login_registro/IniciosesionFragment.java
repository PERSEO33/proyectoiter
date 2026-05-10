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
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;

import com.example.boxred.R;
import com.example.boxred.SupabaseManager;
import com.example.boxred.SupabaseInterop;
import com.example.boxred.VeladasPublicasFragment;
import com.example.boxred.boxeador.BoxeaodorFragment;
import com.example.boxred.databinding.FragmentIniciosesionBinding;
import com.example.boxred.entrenador.EntrenadorMenuFragment;
import com.example.boxred.entrenador.BoxeadorViewModel;
import com.example.boxred.model.User;
import com.example.boxred.admin.AdminMenuFragment;
import com.example.boxred.model.VercelService;

import org.json.JSONObject;

import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.gotrue.AuthKt;

public class IniciosesionFragment extends Fragment {

    private FragmentIniciosesionBinding binding;

    public IniciosesionFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentIniciosesionBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.btnLogin.setOnClickListener(v -> {
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();

            // --- ACCESO ESPECIAL ADMIN (Mantenido para conveniencia) ---
            if (email.equalsIgnoreCase("admin") && password.equals("admin")) {
                User adminUser = new User("admin_id", "Administrador", "admin@boxconnect.com", "ADMIN", "admin");
                BoxeadorViewModel vm = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
                vm.setUsuarioLogueado(adminUser);
                Toast.makeText(getContext(), "Acceso de Administrador concedido", Toast.LENGTH_SHORT).show();
                navegarSegunRol("ADMIN");
                return;
            }

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(getContext(), "Completa todos los campos", Toast.LENGTH_SHORT).show();
            } else {
                binding.btnLogin.setEnabled(false);
                iniciarSesionVercel(email, password);
            }
        });

        binding.tvRegistrarse.setOnClickListener(v -> {
            FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
            transaction.replace(R.id.fragment_container, new RegistroFragment());
            transaction.addToBackStack(null);
            transaction.commit();
        });
    }

    private void iniciarSesionVercel(String email, String password) {
        new Thread(() -> {
            try {
                String response = VercelService.login(email, password);
                
                if (response != null && !response.startsWith("ERROR:") && !response.startsWith("EXCEPTION:")) {
                    JSONObject json = new JSONObject(response);
                    
                    // Extraemos los datos del perfil y la sesión
                    JSONObject profileJson = json.optJSONObject("profile");
                    JSONObject sessionJson = json.optJSONObject("session");
                    
                    if (profileJson != null && sessionJson != null) {
                        String id = profileJson.optString("id");
                        String nombreStr = profileJson.optString("nombre");
                        String mail = profileJson.optString("email");
                        String gymId = profileJson.optString("gym_id");
                        final String rolFinal = profileJson.optString("rol", "PUBLICO");
                        
                        // Importamos la sesión en el SDK de Supabase para que otras partes de la app funcionen
                        String accessToken = sessionJson.optString("access_token");
                        String refreshToken = sessionJson.optString("refresh_token");
                        if (!accessToken.isEmpty()) {
                            SupabaseInterop.importSessionBlocking(
                                io.github.jan.supabase.gotrue.AuthKt.getAuth(SupabaseManager.getClient()),
                                accessToken,
                                refreshToken
                            );
                        }

                        User loggedUser = new User(id, nombreStr, mail, rolFinal, "");
                        if (!gymId.isEmpty() && !gymId.equals("null")) {
                            loggedUser.setGymId(gymId);
                        }

                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                binding.btnLogin.setEnabled(true);
                                
                                BoxeadorViewModel viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
                                viewModel.setUsuarioLogueado(loggedUser);

                                Toast.makeText(getContext(), "¡Bienvenido a BoxConnect!", Toast.LENGTH_SHORT).show();
                                navegarSegunRol(rolFinal);
                            });
                        }
                    } else {
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                binding.btnLogin.setEnabled(true);
                                Toast.makeText(getContext(), "Error: Respuesta de la API incompleta", Toast.LENGTH_LONG).show();
                            });
                        }
                    }
                } else {
                    final String msgError;
                    if (response == null) {
                        msgError = "Respuesta nula de la API";
                    } else if (response.startsWith("ERROR:")) {
                        msgError = "API Error: " + response.substring(6);
                    } else if (response.startsWith("EXCEPTION:")) {
                        msgError = "Red: " + response.substring(10);
                    } else {
                        msgError = "Error desconocido";
                    }

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> {
                            binding.btnLogin.setEnabled(true);
                            Toast.makeText(getContext(), msgError, Toast.LENGTH_LONG).show();
                        });
                    }
                }
            } catch (Exception e) {
                Log.e("LOGIN_ERROR", e.getMessage(), e);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        binding.btnLogin.setEnabled(true);
                        Toast.makeText(getContext(), "Error al procesar respuesta: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
        } else if (rol.equals("ADMIN")) {
            nextFragment = new AdminMenuFragment();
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
