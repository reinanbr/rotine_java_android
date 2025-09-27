package com.example.rotine.ui.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;
import com.example.rotine.databinding.ItemRoutineBinding;
import com.example.rotine.model.Routine;
import com.example.rotine.ui.activities.AddEditRoutineActivity;

/**
 * Adapter para exibir lista de rotinas no RecyclerView
 * Utiliza ListAdapter para performance otimizada com DiffUtil
 */
public class RoutineAdapter extends ListAdapter<Routine, RoutineAdapter.RoutineViewHolder> {
    
    private OnRoutineClickListener listener;
    
    public RoutineAdapter() {
        super(DIFF_CALLBACK);
    }
    
    // DiffUtil para comparar items e otimizar atualizações
    private static final DiffUtil.ItemCallback<Routine> DIFF_CALLBACK = 
        new DiffUtil.ItemCallback<Routine>() {
            @Override
            public boolean areItemsTheSame(@NonNull Routine oldItem, @NonNull Routine newItem) {
                return oldItem.getId() == newItem.getId();
            }
            
            @Override
            public boolean areContentsTheSame(@NonNull Routine oldItem, @NonNull Routine newItem) {
                return oldItem.getName().equals(newItem.getName()) &&
                       oldItem.getTime().equals(newItem.getTime()) &&
                       oldItem.isCompleted() == newItem.isCompleted() &&
                       oldItem.getDaysOfWeek().equals(newItem.getDaysOfWeek());
            }
        };
    
    @NonNull
    @Override
    public RoutineViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoutineBinding binding = ItemRoutineBinding.inflate(
            LayoutInflater.from(parent.getContext()), parent, false);
        return new RoutineViewHolder(binding);
    }
    
    @Override
    public void onBindViewHolder(@NonNull RoutineViewHolder holder, int position) {
        Routine routine = getItem(position);
        holder.bind(routine);
    }
    
    /**
     * ViewHolder para cada item de rotina
     */
    class RoutineViewHolder extends RecyclerView.ViewHolder {
        
        private ItemRoutineBinding binding;
        
        public RoutineViewHolder(@NonNull ItemRoutineBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
            
            // Configurar listeners
            setupClickListeners();
        }
        
        /**
         * Configura os listeners dos componentes
         */
        private void setupClickListeners() {
            // Checkbox para marcar conclusão
            binding.checkboxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Routine routine = getItem(position);
                    listener.onRoutineChecked(routine, isChecked);
                }
            });
            
            // Click no item para editar
            binding.getRoot().setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Routine routine = getItem(position);
                    listener.onRoutineClick(routine);
                }
            });
            
            // Long click para opções
            binding.getRoot().setOnLongClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    Routine routine = getItem(position);
                    listener.onRoutineLongClick(routine);
                    return true;
                }
                return false;
            });
        }
        
        /**
         * Vincula os dados da rotina ao layout
         */
        public void bind(Routine routine) {
            binding.textViewName.setText(routine.getName());
            binding.textViewTime.setText(routine.getTime());
            binding.textViewDays.setText(routine.getDaysOfWeekString());
            
            // Atualizar checkbox sem disparar listener
            binding.checkboxCompleted.setOnCheckedChangeListener(null);
            binding.checkboxCompleted.setChecked(routine.isCompleted());
            
            // Restaurar listener
            binding.checkboxCompleted.setOnCheckedChangeListener((buttonView, isChecked) -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION && listener != null) {
                    listener.onRoutineChecked(routine, isChecked);
                }
            });
            
            // Estilo visual baseado no status
            updateItemStyle(routine);
        }
        
        /**
         * Atualiza o estilo visual do item baseado no status
         */
        private void updateItemStyle(Routine routine) {
            Context context = binding.getRoot().getContext();
            
            if (routine.isCompleted()) {
                // Estilo para rotina concluída
                binding.textViewName.setAlpha(0.6f);
                binding.textViewTime.setAlpha(0.6f);
                binding.textViewDays.setAlpha(0.6f);
            } else {
                // Estilo para rotina pendente
                binding.textViewName.setAlpha(1.0f);
                binding.textViewTime.setAlpha(1.0f);
                binding.textViewDays.setAlpha(1.0f);
            }
        }
    }
    
    /**
     * Interface para callbacks de clique
     */
    public interface OnRoutineClickListener {
        void onRoutineClick(Routine routine);
        void onRoutineChecked(Routine routine, boolean isChecked);
        void onRoutineLongClick(Routine routine);
    }
    
    /**
     * Define o listener para eventos de clique
     */
    public void setOnRoutineClickListener(OnRoutineClickListener listener) {
        this.listener = listener;
    }
    
    /**
     * Obtém a rotina em uma posição específica
     */
    public Routine getRoutineAt(int position) {
        return getItem(position);
    }
}
