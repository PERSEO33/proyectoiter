package com.example.boxred.boxeador;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.boxred.databinding.FragmentBoxeaodorBinding;
import com.example.boxred.entrenador.BoxeadorViewModel;
import com.example.boxred.model.User;
import com.example.boxred.model.PeleaBoxeadorAdapter;

public class BoxeaodorFragment extends Fragment {

    private FragmentBoxeaodorBinding binding;
    private BoxeadorViewModel viewModel;

    public BoxeaodorFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBoxeaodorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);

        // Observamos los datos del ViewModel para que la UI se actualice automáticamente
        viewModel.getNombreBoxeadorLogueado().observe(getViewLifecycleOwner(), nombre -> {
            binding.tvNombreBoxeador.setText("¡HOLA, " + nombre + "!");
        });

        viewModel.getRecordPropio().observe(getViewLifecycleOwner(), record -> {
            binding.tvRecordPropio.setText(record);
        });

        viewModel.getEstadoLicencia().observe(getViewLifecycleOwner(), estado -> {
            binding.tvEstadoLicencia.setText("● " + estado);
        });

        viewModel.getEstadoMedico().observe(getViewLifecycleOwner(), estado -> {
            binding.tvEstadoMedico.setText(estado);
        });
        
        viewModel.getNombreClub().observe(getViewLifecycleOwner(), club -> {
            binding.tvClubBoxeador.setText(club);
        });

        // Configurar RecyclerView de Mis Peleas (Personalizado)
        binding.rvMisVeladas.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        viewModel.getMisPeleas().observe(getViewLifecycleOwner(), peleas -> {
            if (peleas != null && !peleas.isEmpty()) {
                PeleaBoxeadorAdapter adapter = new PeleaBoxeadorAdapter(peleas, p -> {
                    // Abrir Cuadro de Torneo para esta velada
                    android.os.Bundle args = new android.os.Bundle();
                    args.putInt("velada_id", p.getVeladaId());
                    com.example.boxred.CuadroTorneoFragment fragment = new com.example.boxred.CuadroTorneoFragment();
                    fragment.setArguments(args);
                    
                    getParentFragmentManager().beginTransaction()
                            .replace(com.example.boxred.R.id.fragment_container, fragment)
                            .addToBackStack(null)
                            .commit();
                });
                binding.rvMisVeladas.setAdapter(adapter);
                binding.rvMisVeladas.setVisibility(View.VISIBLE);
            } else {
                binding.rvMisVeladas.setVisibility(View.GONE);
            }
        });

        // Compañeros
        binding.rvCompaneros.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext(), androidx.recyclerview.widget.LinearLayoutManager.HORIZONTAL, false));
        viewModel.getClubMates().observe(getViewLifecycleOwner(), mates -> {
            if (mates != null && !mates.isEmpty()) {
                com.example.boxred.model.BoxeadorHorizontalAdapter adapter = new com.example.boxred.model.BoxeadorHorizontalAdapter(mates, b -> {
                    showDetalleBoxeador(b);
                });
                binding.rvCompaneros.setAdapter(adapter);
                binding.rvCompaneros.setVisibility(View.VISIBLE);
            } else {
                binding.rvCompaneros.setVisibility(View.GONE);
            }
        });

        // Configurar RecyclerView de Ranking Global (Sigue usando la API externa)
        binding.rvRankingGlobal.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        viewModel.getRankingGlobal().observe(getViewLifecycleOwner(), fighters -> {
            if (fighters != null && !fighters.isEmpty()) {
                com.example.boxred.model.RankingAdapter adapter = new com.example.boxred.model.RankingAdapter(fighters);
                binding.rvRankingGlobal.setAdapter(adapter);
                binding.rvRankingGlobal.setVisibility(View.VISIBLE);
            } else {
                binding.rvRankingGlobal.setVisibility(View.GONE);
            }
        });

        binding.btnLogout.setOnClickListener(v -> logout());
        binding.btnBack.setOnClickListener(v -> logout());

        binding.btnNotifications.setOnClickListener(v -> {
            showNotificacionesDialog();
        });

        binding.btnSolicitarRevision.setOnClickListener(v -> {
            android.widget.Toast.makeText(getContext(), "Conectando con Vercel...", android.widget.Toast.LENGTH_SHORT).show();
            viewModel.solicitarRevisionMedicaReal();
            android.widget.Toast.makeText(getContext(), "Solicitud enviada. Recibirás una alerta en breve.", android.widget.Toast.LENGTH_LONG).show();
        });

        binding.btnHome.setOnClickListener(v -> {
            // Ya estamos en Home
        });

        binding.btnHistorial.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(com.example.boxred.R.id.fragment_container, new com.example.boxred.VeladasPublicasFragment())
                    .addToBackStack(null)
                    .commit();
        });

        binding.btnChat.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(com.example.boxred.R.id.fragment_container, new com.example.boxred.chat.ChatFragment())
                    .addToBackStack(null)
                    .commit();
        });

        // Al pulsar el récord personal, mostramos el historial
        binding.tvRecordPropio.setOnClickListener(v -> {
            User current = viewModel.getUsuarioLogueado().getValue();
            if (current != null) {
                com.example.boxred.model.Boxeador yo = new com.example.boxred.model.Boxeador();
                yo.setUserId(current.getId());
                yo.setNombre(current.getNombre());
                yo.setRecord(viewModel.getRecordPropio().getValue());
                showDetalleBoxeador(yo);
            }
        });
    }

    private void showNotificacionesDialog() {
        viewModel.getNotificacionesReales().observe(getViewLifecycleOwner(), notifs -> {
            if (notifs == null || notifs.isEmpty()) {
                android.widget.Toast.makeText(getContext(), "No tienes notificaciones nuevas", android.widget.Toast.LENGTH_SHORT).show();
                return;
            }

            String[] titulos = new String[notifs.size()];
            for (int i = 0; i < notifs.size(); i++) titulos[i] = "🔔 " + notifs.get(i).titulo;

            new android.app.AlertDialog.Builder(getContext())
                    .setTitle("Centro de Notificaciones")
                    .setItems(titulos, (dialog, which) -> {
                        com.example.boxred.model.VercelService.Notificacion n = notifs.get(which);
                        new android.app.AlertDialog.Builder(getContext())
                                .setTitle(n.titulo)
                                .setMessage(n.mensaje)
                                .setPositiveButton("OK", null)
                                .show();
                    })
                    .setPositiveButton("CERRAR", null)
                    .show();
        });
    }

    private void showDetalleBoxeador(com.example.boxred.model.Boxeador b) {
        if (b == null) return;
        
        android.view.View dialogView = getLayoutInflater().inflate(com.example.boxred.R.layout.dialog_boxeador_detalle, null);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(getContext(), com.example.boxred.R.style.RoundedCornersDialog)
                .setView(dialogView)
                .create();

        // Bind data
        android.widget.TextView tvNombre = dialogView.findViewById(com.example.boxred.R.id.tvNombreDetalle);
        android.widget.TextView tvRecord = dialogView.findViewById(com.example.boxred.R.id.tvRecordDetalle);
        android.widget.TextView tvInitial = dialogView.findViewById(com.example.boxred.R.id.tvInitialLarge);
        androidx.recyclerview.widget.RecyclerView rvVeladas = dialogView.findViewById(com.example.boxred.R.id.rvVeladasDetalle);
        android.widget.Button btnCerrar = dialogView.findViewById(com.example.boxred.R.id.btnCerrar);

        tvNombre.setText(b.getNombre());
        tvRecord.setText("Récord: " + (b.getRecord() != null ? b.getRecord() : "0-0-0"));
        if (b.getNombre() != null && !b.getNombre().isEmpty()) {
            tvInitial.setText(b.getNombre().substring(0, 1).toUpperCase());
        }

        // Cargar veladas del compañero (opcional, por ahora mostramos una lista vacía o estática)
        rvVeladas.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));
        
        // Usamos una pequeña lógica para simular carga o fetching si el ViewModel lo permite
        viewModel.getVeladasPorBoxeador(b.getUserId()).observe(getViewLifecycleOwner(), veladas -> {
            if (veladas != null && !veladas.isEmpty()) {
                rvVeladas.setAdapter(new PeleaBoxeadorAdapter(veladas, p -> {
                    // También podemos abrir el cuadro desde aquí
                    android.os.Bundle args = new android.os.Bundle();
                    args.putInt("velada_id", p.getVeladaId());
                    com.example.boxred.CuadroTorneoFragment fragment = new com.example.boxred.CuadroTorneoFragment();
                    fragment.setArguments(args);
                    dialog.dismiss(); // Cerramos el detalle
                    getParentFragmentManager().beginTransaction()
                            .replace(com.example.boxred.R.id.fragment_container, fragment)
                            .addToBackStack(null)
                            .commit();
                }));
            }
        });

        btnCerrar.setOnClickListener(v -> dialog.dismiss());
        
        dialog.show();
    }

    private void logout() {
        getParentFragmentManager().beginTransaction()
                .replace(com.example.boxred.R.id.fragment_container, new com.example.boxred.login_registro.IniciosesionFragment())
                .commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
