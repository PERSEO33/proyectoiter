package com.example.boxred.chat;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.boxred.SupabaseManager;
import com.example.boxred.SupabaseInterop;
import com.example.boxred.databinding.FragmentChatBinding;
import com.example.boxred.entrenador.BoxeadorViewModel;
import com.example.boxred.model.ChatMessage;
import com.example.boxred.model.User;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.util.ArrayList;
import java.util.List;

import io.github.jan.supabase.postgrest.PostgrestKt;

public class ChatFragment extends Fragment {

    private FragmentChatBinding binding;
    private ChatAdapter chatAdapter;
    private UserAdapter userAdapter;
    private List<ChatMessage> messageList = new ArrayList<>();
    private List<User> userList = new ArrayList<>();
    private BoxeadorViewModel viewModel;
    private User currentUser;
    private User selectedRecipient;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean isPolling = false;

    public ChatFragment() {
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(requireActivity()).get(BoxeadorViewModel.class);
        setupListeners();
        
        viewModel.getUsuarioLogueado().observe(getViewLifecycleOwner(), user -> {
            if (user != null) {
                currentUser = user;
                if (chatAdapter == null) {
                    setupRecyclers();
                }
                checkBoardMode();
            }
        });
    }

    private void checkBoardMode() {
        String role = currentUser.getRol();
        if ("ENTRENADOR".equals(role) || "BOXEADOR".equals(role)) {
            // Activar modo tablón automáticamente
            if (chatAdapter != null) {
                chatAdapter.setBoardMode(true);
            }
            selectedRecipient = new User();
            // Usamos el gymId directamente como destinatario (UUID)
            String boardId = currentUser.getGymId() != null ? currentUser.getGymId() : "00000000-0000-0000-0000-000000000000";
            selectedRecipient.setId(boardId);
            selectedRecipient.setNombre("TABLÓN");
            
            startChat();
            
            binding.tvChatTitle.setText("TABLÓN DEL CLUB");
            if ("BOXEADOR".equals(role)) {
                binding.inputCard.setVisibility(View.GONE);
            } else {
                binding.inputCard.setVisibility(View.VISIBLE);
                binding.etMessage.setHint("Escribir anuncio para el club...");
            }
        } else {
            if (chatAdapter != null) {
                chatAdapter.setBoardMode(false);
            }
            binding.inputCard.setVisibility(View.GONE);
            fetchUsers(); // Cargar lista de usuarios para otros roles
        }
    }

    private void setupRecyclers() {
        // Chat Recycler
        chatAdapter = new ChatAdapter(messageList, currentUser.getId());
        LinearLayoutManager chatLayoutManager = new LinearLayoutManager(getContext());
        chatLayoutManager.setStackFromEnd(true);
        binding.rvChat.setLayoutManager(chatLayoutManager);
        binding.rvChat.setAdapter(chatAdapter);

        // User Selection Recycler
        userAdapter = new UserAdapter(userList, user -> {
            selectedRecipient = user;
            if (chatAdapter != null) {
                chatAdapter.setBoardMode(false);
            }
            startChat();
        });
        binding.rvUsers.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvUsers.setAdapter(userAdapter);
    }

    private void startChat() {
        binding.rvUsers.setVisibility(View.GONE);
        binding.rvChat.setVisibility(View.VISIBLE);
        // La visibilidad de inputCard la maneja checkBoardMode()
        
        startPolling();
    }

    private void setupListeners() {
        binding.btnBackHeader.setOnClickListener(v -> {
            String role = currentUser.getRol();
            if (("ENTRENADOR".equals(role) || "BOXEADOR".equals(role))) {
                // En modo tablón, el botón atrás sale del fragmento
                getParentFragmentManager().popBackStack();
            } else if (selectedRecipient != null) {
                // Volver a la lista de usuarios (solo para otros roles)
                stopPolling();
                selectedRecipient = null;
                binding.rvChat.setVisibility(View.GONE);
                binding.inputCard.setVisibility(View.GONE);
                binding.rvUsers.setVisibility(View.VISIBLE);
                binding.tvChatTitle.setText("SELECCIONAR DESTINATARIO");
            } else {
                getParentFragmentManager().popBackStack();
            }
        });

        binding.btnSend.setOnClickListener(v -> {
            String text = binding.etMessage.getText().toString().trim();
            if (!text.isEmpty() && selectedRecipient != null) {
                sendMessage(text);
                binding.etMessage.setText("");
            }
        });
    }

    private void fetchUsers() {
        new Thread(() -> {
            try {
                String json = SupabaseInterop.getUsersBlocking(PostgrestKt.getPostgrest(SupabaseManager.getClient()));
                List<User> allUsers = new Gson().fromJson(json, new TypeToken<List<User>>(){}.getType());
                
                List<User> filteredUsers = new ArrayList<>();
                for (User u : allUsers) {
                    if (u.getId().equals(currentUser.getId())) continue; // No chatear consigo mismo

                    boolean canChat = false;
                    String myRole = currentUser.getRol();
                    String userRole = u.getRol();

                    if ("BOXEADOR".equals(myRole)) {
                        // Boxeadores solo a sus entrenadores (mismo gym)
                        if ("ENTRENADOR".equals(userRole) && currentUser.getGymId() != null && currentUser.getGymId().equals(u.getGymId())) {
                            canChat = true;
                        }
                    } else if ("ENTRENADOR".equals(myRole)) {
                        // Entrenadores a otros entrenadores, scouters y boxeadores
                        if ("ENTRENADOR".equals(userRole) || "SCOUTER".equals(userRole) || "BOXEADOR".equals(userRole)) {
                            canChat = true;
                        }
                    } else if ("SCOUTER".equals(myRole)) {
                        // Scouters a todo el mundo
                        canChat = true;
                    } else if ("ADMIN".equals(myRole)) {
                        canChat = true;
                    }

                    if (canChat) filteredUsers.add(u);
                }

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        userAdapter.updateUsers(filteredUsers);
                        binding.tvChatTitle.setText("SELECCIONAR DESTINATARIO (" + filteredUsers.size() + ")");
                    });
                }
            } catch (Exception e) {
                android.util.Log.e("CHAT_ERROR", "Error al cargar usuarios: " + e.getMessage());
            }
        }).start();
    }

    private void sendMessage(String text) {
        new Thread(() -> {
            try {
                ChatMessage msg = new ChatMessage(
                        currentUser.getId(), 
                        currentUser.getNombre(), 
                        selectedRecipient.getId(), 
                        selectedRecipient.getNombre(), 
                        text
                );
                
                if (selectedRecipient.getNombre().equals("TABLÓN")) {
                    String token = viewModel.getAccessToken();
                    if (token != null) {
                        boolean success = com.example.boxred.model.VercelService.postAnuncio(selectedRecipient.getId(), msg, token);
                        if (getActivity() != null) {
                            getActivity().runOnUiThread(() -> {
                                if (success) {
                                    Toast.makeText(getContext(), "¡Anuncio publicado!", Toast.LENGTH_SHORT).show();
                                } else {
                                    Toast.makeText(getContext(), "Error: Comprueba que la API esté desplegada en Vercel", Toast.LENGTH_LONG).show();
                                }
                            });
                        }
                    }
                } else {
                    SupabaseInterop.insertChatMessageBlocking(
                            PostgrestKt.getPostgrest(SupabaseManager.getClient()),
                            msg
                    );
                }
                fetchMessages(); 
            } catch (Exception e) {
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> 
                        Toast.makeText(getContext(), "Error al enviar: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
                }
            }
        }).start();
    }

    private void fetchMessages() {
        if (selectedRecipient == null) return;
        
        new Thread(() -> {
            try {
                String json;
                if (selectedRecipient.getNombre().equals("TABLÓN")) {
                    String token = viewModel.getAccessToken();
                    if (token != null) {
                        String gId = selectedRecipient.getId();
                        java.util.List<com.example.boxred.model.ChatMessage> list = com.example.boxred.model.VercelService.getClubAnuncios(gId, token);
                        displayMessages(list);
                    }
                } else {
                    json = SupabaseInterop.getChatMessagesFilteredBlocking(
                            PostgrestKt.getPostgrest(SupabaseManager.getClient()),
                            currentUser.getId(),
                            selectedRecipient.getId()
                    );
                    List<ChatMessage> messageList = new Gson().fromJson(json, new TypeToken<List<ChatMessage>>(){}.getType());
                    displayMessages(messageList);
                }
            } catch (Exception e) {
                android.util.Log.e("CHAT_ERROR", "Error en fetchMessages: " + e.getMessage());
            }
        }).start();
    }

    private void displayMessages(List<ChatMessage> list) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                if (list != null) {
                    chatAdapter.updateMessages(list);
                    if (list.size() > 0) {
                        binding.rvChat.scrollToPosition(list.size() - 1);
                    }
                }
            });
        }
    }

    private void startPolling() {
        if (isPolling) return; // Ya está en marcha
        isPolling = true;
        handler.post(new Runnable() {
            @Override
            public void run() {
                if (isPolling) {
                    fetchMessages();
                    handler.postDelayed(this, 3000); 
                }
            }
        });
    }

    private void stopPolling() {
        isPolling = false;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        stopPolling();
        binding = null;
    }
}
