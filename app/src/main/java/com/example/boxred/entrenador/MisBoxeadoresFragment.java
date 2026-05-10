package com.example.boxred.entrenador;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.boxred.R;
import com.example.boxred.databinding.FragmentMisBoxeadoresBinding;

public class MisBoxeadoresFragment extends Fragment {

    private FragmentMisBoxeadoresBinding binding;
    private BoxeadorViewModel viewModel;

    public MisBoxeadoresFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentMisBoxeadoresBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);

        binding.rvBoxeadoresList.setLayoutManager(new GridLayoutManager(getContext(), 2));
        
        viewModel.getListaBoxeadores().observe(getViewLifecycleOwner(), lista -> {
            BoxeadorAdapter adapter = new BoxeadorAdapter(lista, boxeador -> {
                viewModel.selectBoxeador(boxeador);
                navigateToInformes();
            });
            binding.rvBoxeadoresList.setAdapter(adapter);
        });

        binding.btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });
    }

    private void navigateToInformes() {
        FragmentTransaction transaction = getParentFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, new InformesboxeadorFragment());
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
