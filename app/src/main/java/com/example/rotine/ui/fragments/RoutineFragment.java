package com.example.rotine.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuHost;
import androidx.core.view.MenuProvider;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.rotine.R;
import com.example.rotine.databinding.FragmentRoutineBinding;
import com.example.rotine.model.Routine;
import com.example.rotine.ui.activities.AddEditRoutineActivity;
import com.example.rotine.ui.adapters.RoutineAdapter;
import com.example.rotine.ui.viewmodels.RoutineViewModel;
import com.google.android.material.chip.Chip;
import com.google.android.material.snackbar.Snackbar;
import java.util.Calendar;

/**
 * Fragmento para exibir e gerenciar a lista de rotinas
 * Aba principal com lista de rotinas e filtros por dia
 */
public class RoutineFragment extends Fragment implements MenuProvider {
    
    private FragmentRoutineBinding binding;
    private RoutineViewModel viewModel;
    private RoutineAdapter adapter;
    private int currentDayFilter = 0; // 0 = todos os dias
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentRoutineBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(RoutineViewModel.class);
        
        setupRecyclerView();
        setupDayFilter();
        setupMenu();
        observeData();
        
        // Definir filtro inicial para o dia atual
        setCurrentDayFilter();
    }
    
    /**
     * Configura o RecyclerView com adapter e ItemTouchHelper
     */
    private void setupRecyclerView() {
        adapter = new RoutineAdapter();
        binding.recyclerViewRoutines.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewRoutines.setAdapter(adapter);
        
        // Configurar listeners do adapter
        adapter.setOnRoutineClickListener(new RoutineAdapter.OnRoutineClickListener() {
            @Override
            public void onRoutineClick(Routine routine) {
                // Abrir atividade de edição
                Intent intent = new Intent(getContext(), AddEditRoutineActivity.class);
                intent.putExtra(AddEditRoutineActivity.EXTRA_ROUTINE_ID, routine.getId());
                startActivity(intent);
            }
            
            @Override
            public void onRoutineChecked(Routine routine, boolean isChecked) {
                // Atualizar status de conclusão
                viewModel.toggleRoutineCompletion(routine.getId(), isChecked);
                
                String message = isChecked ? "Rotina concluída!" : "Rotina desmarcada";
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
            }
            
            @Override
            public void onRoutineLongClick(Routine routine) {
                // Exibir opções (editar/deletar)
                showRoutineOptionsDialog(routine);
            }
        });
        
        // Configurar swipe para deletar
        setupSwipeToDelete();
    }
    
    /**
     * Configura o filtro por dias da semana
     */
    private void setupDayFilter() {
        String[] dayNames = {"Todos", "Seg", "Ter", "Qua", "Qui", "Sex", "Sáb", "Dom"};
        
        for (int i = 0; i < dayNames.length; i++) {
            Chip chip = new Chip(getContext());
            chip.setText(dayNames[i]);
            chip.setCheckable(true);
            chip.setTag(i); // 0 = todos, 1 = segunda, etc.
            
            final int dayValue = i;
            chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (isChecked) {
                    // Desmarcar outros chips
                    uncheckOtherChips(dayValue);
                    // Aplicar filtro
                    applyDayFilter(dayValue);
                }
            });
            
            binding.chipGroupDayFilter.addView(chip);
        }
    }
    
    /**
     * Configura o menu da toolbar
     */
    private void setupMenu() {
        MenuHost menuHost = requireActivity();
        menuHost.addMenuProvider(this, getViewLifecycleOwner(), Lifecycle.State.RESUMED);
    }
    
    /**
     * Define o filtro para o dia atual
     */
    private void setCurrentDayFilter() {
        Calendar cal = Calendar.getInstance();
        int dayOfWeek = cal.get(Calendar.DAY_OF_WEEK);
        
        // Converter para nosso formato (1=Segunda)
        int currentDay = dayOfWeek == Calendar.SUNDAY ? 7 : dayOfWeek - 1;
        
        // Marcar chip correspondente
        Chip todayChip = (Chip) binding.chipGroupDayFilter.getChildAt(currentDay);
        if (todayChip != null) {
            todayChip.setChecked(true);
        }
    }
    
    /**
     * Observa mudanças nos dados
     */
    private void observeData() {
        // Observar lista inicial (todos os dias)
        viewModel.getAllRoutines().observe(getViewLifecycleOwner(), routines -> {
            if (currentDayFilter == 0) {
                updateUI(routines);
            }
        });
    }
    
    /**
     * Desmarca outros chips quando um é selecionado
     */
    private void uncheckOtherChips(int selectedDay) {
        for (int i = 0; i < binding.chipGroupDayFilter.getChildCount(); i++) {
            if (i != selectedDay) {
                Chip chip = (Chip) binding.chipGroupDayFilter.getChildAt(i);
                chip.setOnCheckedChangeListener(null);
                chip.setChecked(false);
                final int dayIndex = i; // Criar variável final para usar na lambda
                chip.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        uncheckOtherChips(dayIndex);
                        applyDayFilter(dayIndex);
                    }
                });
            }
        }
    }
    
    /**
     * Aplica filtro por dia da semana
     */
    private void applyDayFilter(int dayValue) {
        currentDayFilter = dayValue;
        
        if (dayValue == 0) {
            // Todos os dias
            viewModel.getAllRoutines().observe(getViewLifecycleOwner(), this::updateUI);
        } else {
            // Dia específico
            viewModel.getRoutinesByDay(dayValue).observe(getViewLifecycleOwner(), this::updateUI);
        }
    }
    
    /**
     * Atualiza a interface com a lista de rotinas
     */
    private void updateUI(java.util.List<Routine> routines) {
        adapter.submitList(routines);
        
        if (routines == null || routines.isEmpty()) {
            binding.textViewEmptyState.setVisibility(View.VISIBLE);
            binding.recyclerViewRoutines.setVisibility(View.GONE);
        } else {
            binding.textViewEmptyState.setVisibility(View.GONE);
            binding.recyclerViewRoutines.setVisibility(View.VISIBLE);
        }
    }
    
    /**
     * Configura swipe para deletar rotinas
     */
    private void setupSwipeToDelete() {
        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, 
                                @NonNull RecyclerView.ViewHolder viewHolder, 
                                @NonNull RecyclerView.ViewHolder target) {
                return false;
            }
            
            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                Routine routine = adapter.getRoutineAt(position);
                
                // Deletar rotina
                viewModel.deleteRoutine(routine);
                
                // Mostrar Snackbar com opção de desfazer
                Snackbar.make(binding.getRoot(), "Rotina deletada", Snackbar.LENGTH_LONG)
                    .setAction("Desfazer", v -> viewModel.insertRoutine(routine))
                    .show();
            }
        });
        
        itemTouchHelper.attachToRecyclerView(binding.recyclerViewRoutines);
    }
    
    /**
     * Exibe dialog com opções para a rotina
     */
    private void showRoutineOptionsDialog(Routine routine) {
        String[] options = {"Editar", "Deletar"};
        
        new AlertDialog.Builder(requireContext())
            .setTitle(routine.getName())
            .setItems(options, (dialog, which) -> {
                switch (which) {
                    case 0: // Editar
                        Intent intent = new Intent(getContext(), AddEditRoutineActivity.class);
                        intent.putExtra(AddEditRoutineActivity.EXTRA_ROUTINE_ID, routine.getId());
                        startActivity(intent);
                        break;
                    case 1: // Deletar
                        showDeleteConfirmationDialog(routine);
                        break;
                }
            })
            .show();
    }
    
    /**
     * Exibe dialog de confirmação para deletar
     */
    private void showDeleteConfirmationDialog(Routine routine) {
        new AlertDialog.Builder(requireContext())
            .setTitle("Deletar Rotina")
            .setMessage("Tem certeza que deseja deletar \"" + routine.getName() + "\"?")
            .setPositiveButton("Deletar", (dialog, which) -> {
                viewModel.deleteRoutine(routine);
                Toast.makeText(getContext(), "Rotina deletada", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("Cancelar", null)
            .show();
    }
    
    // === MenuProvider Implementation ===
    
    @Override
    public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {
        menuInflater.inflate(R.menu.menu_routine_fragment, menu);
        
        // Configurar SearchView
        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();
        
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false;
            }
            
            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    applyDayFilter(currentDayFilter);
                } else {
                    viewModel.searchRoutines(newText).observe(getViewLifecycleOwner(), 
                        RoutineFragment.this::updateUI);
                }
                return true;
            }
        });
    }
    
    @Override
    public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();
        
        if (id == R.id.action_reset_completions) {
            viewModel.resetDailyCompletions();
            Toast.makeText(getContext(), "Status resetado", Toast.LENGTH_SHORT).show();
            return true;
        }
        
        return false;
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
