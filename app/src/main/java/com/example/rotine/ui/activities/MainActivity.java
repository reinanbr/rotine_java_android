package com.example.rotine.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.NavigationUI;
import com.example.rotine.R;
import com.example.rotine.databinding.ActivityMainBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

/**
 * Atividade principal do aplicativo
 * Gerencia a navegação entre os fragmentos através do BottomNavigationView
 */
public class MainActivity extends AppCompatActivity {
    
    private ActivityMainBinding binding;
    private NavController navController;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setupNavigation();
        setupFab();
    }
    
    /**
     * Configura a navegação com BottomNavigationView
     */
    private void setupNavigation() {
        BottomNavigationView bottomNav = binding.bottomNavigation;
        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        
        NavigationUI.setupWithNavController(bottomNav, navController);
        
        // Listener para controlar visibilidade do FAB
        navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
            if (destination.getId() == R.id.navigation_routine) {
                binding.fabAddRoutine.show();
            } else {
                binding.fabAddRoutine.hide();
            }
        });
    }
    
    /**
     * Configura o FloatingActionButton para adicionar rotinas
     */
    private void setupFab() {
        FloatingActionButton fab = binding.fabAddRoutine;
        fab.setOnClickListener(view -> {
            Intent intent = new Intent(this, AddEditRoutineActivity.class);
            startActivity(intent);
        });
    }
    
    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
