package com.example.rotine.ui.fragments;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.example.rotine.databinding.FragmentStatisticsBinding;
import com.example.rotine.model.WeeklyStats;
import com.example.rotine.ui.viewmodels.RoutineViewModel;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Fragmento para exibir estatísticas e progresso das rotinas
 * Mostra gráficos de progresso semanal e estatísticas gerais
 */
public class StatisticsFragment extends Fragment {
    
    private FragmentStatisticsBinding binding;
    private RoutineViewModel viewModel;
    private ExecutorService executor = Executors.newSingleThreadExecutor();
    
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentStatisticsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        viewModel = new ViewModelProvider(this).get(RoutineViewModel.class);
        
        setupCharts();
        loadStatistics();
    }
    
    /**
     * Configura os gráficos
     */
    private void setupCharts() {
        setupBarChart();
        setupPieChart();
    }
    
    /**
     * Configura o gráfico de barras para progresso semanal
     */
    private void setupBarChart() {
        BarChart barChart = binding.barChartWeeklyProgress;
        
        // Configurações gerais
        barChart.getDescription().setEnabled(false);
        barChart.setDrawGridBackground(false);
        barChart.setDrawBarShadow(false);
        barChart.setHighlightFullBarEnabled(false);
        barChart.setPinchZoom(false);
        barChart.setDrawValueAboveBar(true);
        
        // Configurar eixo X
        XAxis xAxis = barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        
        // Configurar eixo Y
        barChart.getAxisLeft().setAxisMinimum(0f);
        barChart.getAxisLeft().setAxisMaximum(100f);
        barChart.getAxisRight().setEnabled(false);
        
        // Configurar legenda
        barChart.getLegend().setEnabled(false);
    }
    
    /**
     * Configura o gráfico de pizza para estatísticas da semana atual
     */
    private void setupPieChart() {
        PieChart pieChart = binding.pieChartCurrentWeek;
        
        // Configurações gerais
        pieChart.getDescription().setEnabled(false);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.setDrawCenterText(true);
        pieChart.setCenterText("Semana Atual");
        pieChart.setRotationAngle(0);
        pieChart.setRotationEnabled(true);
        pieChart.setHighlightPerTapEnabled(true);
        
        // Configurar legenda
        pieChart.getLegend().setEnabled(true);
        pieChart.getLegend().setVerticalAlignment(com.github.mikephil.charting.components.Legend.LegendVerticalAlignment.BOTTOM);
        pieChart.getLegend().setHorizontalAlignment(com.github.mikephil.charting.components.Legend.LegendHorizontalAlignment.CENTER);
        pieChart.getLegend().setOrientation(com.github.mikephil.charting.components.Legend.LegendOrientation.HORIZONTAL);
    }
    
    /**
     * Carrega as estatísticas
     */
    private void loadStatistics() {
        // Mostrar indicador de carregamento
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.scrollViewContent.setVisibility(View.GONE);
        
        // Carregar estatísticas da semana atual
        loadCurrentWeekStats();
        
        // Carregar histórico das últimas 4 semanas
        loadWeeklyHistory();
    }
    
    /**
     * Carrega estatísticas da semana atual
     */
    private void loadCurrentWeekStats() {
        executor.execute(() -> {
            try {
                WeeklyStats currentWeek = viewModel.getCurrentWeekStats().get();
                
                requireActivity().runOnUiThread(() -> {
                    updateCurrentWeekUI(currentWeek);
                    updatePieChart(currentWeek);
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() -> {
                    binding.textViewCurrentWeekTitle.setText("Erro ao carregar dados");
                });
            }
        });
    }
    
    /**
     * Carrega histórico semanal
     */
    private void loadWeeklyHistory() {
        executor.execute(() -> {
            try {
                List<WeeklyStats> weeklyStats = viewModel.getWeeklyStats(4).get();
                
                requireActivity().runOnUiThread(() -> {
                    updateBarChart(weeklyStats);
                    updateWeeklyHistoryUI(weeklyStats);
                    
                    // Esconder carregamento
                    binding.progressBar.setVisibility(View.GONE);
                    binding.scrollViewContent.setVisibility(View.VISIBLE);
                });
                
            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() -> {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.scrollViewContent.setVisibility(View.VISIBLE);
                });
            }
        });
    }
    
    /**
     * Atualiza a UI da semana atual
     */
    private void updateCurrentWeekUI(WeeklyStats stats) {
        binding.textViewCurrentWeekTitle.setText("Semana " + stats.getWeekOfYear() + "/" + stats.getYear());
        binding.textViewWeekRange.setText(stats.getWeekRange());
        binding.textViewCompletionRate.setText(
            String.format("%.1f%%", stats.getCompletionPercentage()));
        binding.textViewCompletedCount.setText(
            stats.getCompletedRoutines() + "/" + stats.getTotalRoutines() + " rotinas");
    }
    
    /**
     * Atualiza o gráfico de pizza
     */
    private void updatePieChart(WeeklyStats stats) {
        PieChart pieChart = binding.pieChartCurrentWeek;
        
        ArrayList<PieEntry> entries = new ArrayList<>();
        entries.add(new PieEntry(stats.getCompletedRoutines(), "Concluídas"));
        entries.add(new PieEntry(stats.getTotalRoutines() - stats.getCompletedRoutines(), "Pendentes"));
        
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueFormatter(new PercentFormatter(pieChart));
        
        PieData data = new PieData(dataSet);
        pieChart.setData(data);
        pieChart.invalidate();
    }
    
    /**
     * Atualiza o gráfico de barras
     */
    private void updateBarChart(List<WeeklyStats> weeklyStats) {
        BarChart barChart = binding.barChartWeeklyProgress;
        
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        
        for (int i = 0; i < weeklyStats.size(); i++) {
            WeeklyStats stats = weeklyStats.get(i);
            entries.add(new BarEntry(i, stats.getCompletionPercentage()));
            labels.add("Sem " + stats.getWeekOfYear());
        }
        
        BarDataSet dataSet = new BarDataSet(entries, "Progresso Semanal (%)");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(10f);
        
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.8f);
        
        barChart.setData(data);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setLabelCount(labels.size());
        barChart.invalidate();
    }
    
    /**
     * Atualiza a UI do histórico semanal
     */
    private void updateWeeklyHistoryUI(List<WeeklyStats> weeklyStats) {
        // Limpar lista anterior
        binding.linearLayoutWeeklyHistory.removeAllViews();
        
        // Adicionar item para cada semana
        for (WeeklyStats stats : weeklyStats) {
            View weekItem = LayoutInflater.from(getContext())
                .inflate(android.R.layout.simple_list_item_2, binding.linearLayoutWeeklyHistory, false);
            
            android.widget.TextView text1 = weekItem.findViewById(android.R.id.text1);
            android.widget.TextView text2 = weekItem.findViewById(android.R.id.text2);
            
            text1.setText("Semana " + stats.getWeekOfYear() + "/" + stats.getYear());
            text2.setText(String.format("%.1f%% - %s", 
                stats.getCompletionPercentage(), stats.getWeekRange()));
            
            binding.linearLayoutWeeklyHistory.addView(weekItem);
        }
    }
    
    @Override
    public void onResume() {
        super.onResume();
        // Recarregar estatísticas quando o fragmento volta ao foco
        loadStatistics();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        if (!executor.isShutdown()) {
            executor.shutdown();
        }
    }
}
