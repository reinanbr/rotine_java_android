package com.example.rotine.ui.activities;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.example.rotine.R;
import com.example.rotine.databinding.ActivityAddEditRoutineBinding;
import com.example.rotine.model.Routine;
import com.example.rotine.ui.viewmodels.RoutineViewModel;
import com.google.android.material.chip.Chip;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Atividade para adicionar ou editar uma rotina
 * Permite definir nome, dias da semana e horário da rotina
 */
public class AddEditRoutineActivity extends AppCompatActivity {
    
    public static final String EXTRA_ROUTINE_ID = "routine_id";
    
    private ActivityAddEditRoutineBinding binding;
    private RoutineViewModel viewModel;
    private boolean isEditMode = false;
    private long routineId = -1;
    private String selectedTime = "";
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityAddEditRoutineBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        viewModel = new ViewModelProvider(this).get(RoutineViewModel.class);
        
        setupToolbar();
        setupViews();
        checkEditMode();
    }
    
    /**
     * Configura a toolbar
     */
    private void setupToolbar() {
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
    }
    
    /**
     * Configura os componentes da interface
     */
    private void setupViews() {
        // Configurar seletor de horário
        binding.buttonSelectTime.setOnClickListener(v -> showTimePicker());
        
        // Configurar chips dos dias da semana
        setupDayChips();
    }
    
    /**
     * Configura os chips para seleção dos dias da semana
     */
    private void setupDayChips() {
        String[] dayNames = {"Segunda", "Terça", "Quarta", "Quinta", "Sexta", "Sábado", "Domingo"};
        
        for (int i = 0; i < dayNames.length; i++) {
            Chip chip = new Chip(this);
            chip.setText(dayNames[i]);
            chip.setCheckable(true);
            chip.setTag(i + 1); // 1=Segunda, 2=Terça, etc.
            binding.chipGroupDays.addView(chip);
        }
    }
    
    /**
     * Verifica se está em modo de edição
     */
    private void checkEditMode() {
        routineId = getIntent().getLongExtra(EXTRA_ROUTINE_ID, -1);
        
        if (routineId != -1) {
            isEditMode = true;
            setTitle("Editar Rotina");
            loadRoutineData();
        } else {
            setTitle("Nova Rotina");
        }
    }
    
    /**
     * Carrega dados da rotina para edição
     */
    private void loadRoutineData() {
        viewModel.getRoutineById(routineId).observe(this, routine -> {
            if (routine != null) {
                binding.editTextName.setText(routine.getName());
                selectedTime = routine.getTime();
                binding.buttonSelectTime.setText(selectedTime);
                
                // Marcar chips dos dias selecionados
                List<Integer> selectedDays = routine.getDaysOfWeek();
                if (selectedDays != null) {
                    for (int i = 0; i < binding.chipGroupDays.getChildCount(); i++) {
                        Chip chip = (Chip) binding.chipGroupDays.getChildAt(i);
                        int dayValue = (int) chip.getTag();
                        chip.setChecked(selectedDays.contains(dayValue));
                    }
                }
            }
        });
    }
    
    /**
     * Exibe o seletor de horário
     */
    private void showTimePicker() {
        // Parse do horário atual se existir
        int hour = 9, minute = 0;
        if (!TextUtils.isEmpty(selectedTime)) {
            String[] parts = selectedTime.split(":");
            hour = Integer.parseInt(parts[0]);
            minute = Integer.parseInt(parts[1]);
        }
        
        TimePickerDialog timePickerDialog = new TimePickerDialog(
            this,
            (view, selectedHour, selectedMinute) -> {
                selectedTime = String.format("%02d:%02d", selectedHour, selectedMinute);
                binding.buttonSelectTime.setText(selectedTime);
            },
            hour,
            minute,
            true // Formato 24h
        );
        
        timePickerDialog.show();
    }
    
    /**
     * Obtém os dias da semana selecionados
     */
    private List<Integer> getSelectedDays() {
        List<Integer> selectedDays = new ArrayList<>();
        
        for (int i = 0; i < binding.chipGroupDays.getChildCount(); i++) {
            Chip chip = (Chip) binding.chipGroupDays.getChildAt(i);
            if (chip.isChecked()) {
                selectedDays.add((Integer) chip.getTag());
            }
        }
        
        return selectedDays;
    }
    
    /**
     * Valida os dados inseridos
     */
    private boolean validateInput() {
        String name = binding.editTextName.getText().toString().trim();
        List<Integer> selectedDays = getSelectedDays();
        
        if (TextUtils.isEmpty(name)) {
            binding.editTextName.setError("Nome é obrigatório");
            return false;
        }
        
        if (selectedDays.isEmpty()) {
            Toast.makeText(this, "Selecione pelo menos um dia da semana", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        if (TextUtils.isEmpty(selectedTime)) {
            Toast.makeText(this, "Selecione um horário", Toast.LENGTH_SHORT).show();
            return false;
        }
        
        return true;
    }
    
    /**
     * Salva a rotina
     */
    private void saveRoutine() {
        if (!validateInput()) {
            return;
        }
        
        String name = binding.editTextName.getText().toString().trim();
        List<Integer> selectedDays = getSelectedDays();
        
        if (isEditMode) {
            // Atualizar rotina existente
            viewModel.getRoutineById(routineId).observe(this, routine -> {
                if (routine != null) {
                    routine.setName(name);
                    routine.setDaysOfWeek(selectedDays);
                    routine.setTime(selectedTime);
                    
                    viewModel.updateRoutine(routine);
                    Toast.makeText(this, "Rotina atualizada!", Toast.LENGTH_SHORT).show();
                    finish();
                }
            });
        } else {
            // Criar nova rotina
            Routine newRoutine = new Routine(name, selectedDays, selectedTime);
            viewModel.insertRoutine(newRoutine);
            Toast.makeText(this, "Rotina criada!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
    
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_add_edit_routine, menu);
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_save) {
            saveRoutine();
            return true;
        }
        
        return super.onOptionsItemSelected(item);
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
