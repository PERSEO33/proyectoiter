package com.example.boxred;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.example.boxred.databinding.FragmentTournamentBracketBinding;
import com.example.boxred.model.Combate;
import com.example.boxred.model.VercelService;
import java.util.ArrayList;
import java.util.List;

import io.github.jan.supabase.gotrue.Auth;
import io.github.jan.supabase.gotrue.AuthKt;

/**
 * Fragmento que visualiza el cuadro del torneo (bracket).
 * Ahora soporta desde Octavos hasta la Final, consumiendo datos de la API de Vercel.
 */
public class CuadroTorneoFragment extends Fragment {
    private FragmentTournamentBracketBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentTournamentBracketBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        int veladaId = 1; // Por defecto
        if (getArguments() != null) {
            veladaId = getArguments().getInt("velada_id", 1);
        }

        binding.btnBack.setOnClickListener(v -> {
            if (getParentFragmentManager().getBackStackEntryCount() > 0) {
                getParentFragmentManager().popBackStack();
            }
        });

        fetchBracketFromAPI(veladaId);
    }

    private void fetchBracketFromAPI(int veladaId) {
        new Thread(() -> {
            try {
                String token = getAccessToken();
                if (token == null) return;

                List<Combate> listCombates = VercelService.getTournamentBracket(veladaId, token);

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        if (listCombates != null && !listCombates.isEmpty()) {
                            populateBracket(listCombates);
                        } else {
                            // Si no hay datos, podríamos mostrar un mensaje o mock
                            populateBracket(generateMockData());
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }

    private String getAccessToken() {
        try {
            Auth auth = AuthKt.getAuth(SupabaseManager.getClient());
            return com.example.boxred.SupabaseInterop.getCurrentToken(auth);
        } catch (Exception e) {
            return null;
        }
    }

    private void populateBracket(List<Combate> combates) {
        for (Combate c : combates) {
            View matchView = null;
            String fase = c.getFase().toUpperCase();
            int orden = c.getOrdenLlave();

            if (fase.contains("OCTAVOS")) {
                switch (orden) {
                    case 1: matchView = binding.octavos1.getRoot(); break;
                    case 2: matchView = binding.octavos2.getRoot(); break;
                    case 3: matchView = binding.octavos3.getRoot(); break;
                    case 4: matchView = binding.octavos4.getRoot(); break;
                    case 5: matchView = binding.octavos5.getRoot(); break;
                    case 6: matchView = binding.octavos6.getRoot(); break;
                    case 7: matchView = binding.octavos7.getRoot(); break;
                    case 8: matchView = binding.octavos8.getRoot(); break;
                }
            } else if (fase.contains("CUARTOS")) {
                switch (orden) {
                    case 1: matchView = binding.cuartos1.getRoot(); break;
                    case 2: matchView = binding.cuartos2.getRoot(); break;
                    case 3: matchView = binding.cuartos3.getRoot(); break;
                    case 4: matchView = binding.cuartos4.getRoot(); break;
                }
            } else if (fase.contains("SEMIFINAL")) {
                if (orden == 1) matchView = binding.semi1.getRoot();
                else matchView = binding.semi2.getRoot();
            } else if (fase.contains("FINAL")) {
                matchView = binding.combateFinal.getRoot();
            }

            if (matchView != null) {
                fillMatchData(matchView, c);
            }
        }
    }

    private void fillMatchData(View v, Combate c) {
        TextView tvRojo = v.findViewById(R.id.tvBoxeadorRojo);
        TextView tvAzul = v.findViewById(R.id.tvBoxeadorAzul);
        TextView resRojo = v.findViewById(R.id.tvRojoResultado);
        TextView resAzul = v.findViewById(R.id.tvAzulResultado);

        tvRojo.setText(c.getBoxeadorRojoNombre());
        tvAzul.setText(c.getBoxeadorAzulNombre());
        
        if (c.isFinalizado()) {
            if (c.getGanadorNombre() != null && c.getGanadorNombre().equalsIgnoreCase(c.getBoxeadorRojoNombre())) {
                resRojo.setText("W");
                resRojo.setTextColor(getResources().getColor(android.R.color.holo_green_light));
                resAzul.setText("L");
                resAzul.setTextColor(getResources().getColor(android.R.color.holo_red_light));
            } else if (c.getGanadorNombre() != null) {
                resRojo.setText("L");
                resRojo.setTextColor(getResources().getColor(android.R.color.holo_red_light));
                resAzul.setText("W");
                resAzul.setTextColor(getResources().getColor(android.R.color.holo_green_light));
            }
        } else {
            resRojo.setText("-");
            resAzul.setText("-");
        }
    }

    private List<Combate> generateMockData() {
        List<Combate> list = new ArrayList<>();
        // Mock Final
        Combate finalMatch = new Combate();
        finalMatch.setFase("FINAL");
        finalMatch.setBoxeadorRojoNombre("BOXEADOR A");
        finalMatch.setBoxeadorAzulNombre("BOXEADOR B");
        finalMatch.setFinalizado(false);
        list.add(finalMatch);

        // Mock Semis
        Combate s1 = new Combate();
        s1.setFase("SEMIFINAL");
        s1.setOrdenLlave(1);
        s1.setBoxeadorRojoNombre("Ganador Q1");
        s1.setBoxeadorAzulNombre("Ganador Q2");
        list.add(s1);

        Combate s2 = new Combate();
        s2.setFase("SEMIFINAL");
        s2.setOrdenLlave(2);
        s2.setBoxeadorRojoNombre("Ganador Q3");
        s2.setBoxeadorAzulNombre("Ganador Q4");
        list.add(s2);

        return list;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
