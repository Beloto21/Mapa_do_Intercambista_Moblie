package com.example.mapadointercambista.util;

import android.content.Context;
import android.graphics.Color;

import androidx.core.content.ContextCompat;

import com.example.mapadointercambista.R;
import com.example.mapadointercambista.model.pacote.PacoteIntercambio;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.HorizontalBarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public final class DashboardChartUtils {

    private DashboardChartUtils() {
        // Classe utilitária
    }

    public static void configurarGraficoVisualizacoes(Context context,
                                                      BarChart chart,
                                                      List<PacoteIntercambio> pacotes) {
        if (chart == null) {
            return;
        }

        aplicarBaseChart(chart);
        chart.setNoDataText("Sem visualizações registradas ainda");

        List<PacoteIntercambio> topPacotes = topPorVisualizacoes(pacotes, 5);

        if (topPacotes.isEmpty() || somaVisualizacoes(topPacotes) <= 0) {
            chart.clear();
            chart.invalidate();
            return;
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < topPacotes.size(); i++) {
            PacoteIntercambio pacote = topPacotes.get(i);
            entries.add(new BarEntry(i, Math.max(pacote.getVisualizacoes(), 0)));
            labels.add(abreviar(sanitizar(pacote.getTitulo()), 14));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Visualizações");
        dataSet.setColor(ContextCompat.getColor(context, R.color.brand_blue));
        dataSet.setValueTextColor(ContextCompat.getColor(context, R.color.text_primary));
        dataSet.setValueTextSize(10f);
        dataSet.setDrawValues(true);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.55f);

        chart.setData(data);
        chart.setFitBars(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-18f);
        xAxis.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        xAxis.setTextSize(9f);
        xAxis.setDrawGridLines(false);
        xAxis.setValueFormatter(new LabelFormatter(labels));

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setGranularity(1f);
        leftAxis.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(ContextCompat.getColor(context, R.color.divider_color));

        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(false);

        chart.animateY(700);
        chart.invalidate();
    }

    public static void configurarGraficoStatus(Context context,
                                               PieChart chart,
                                               int ativos,
                                               int inativos) {
        if (chart == null) {
            return;
        }

        chart.setNoDataText("Sem pacotes cadastrados");
        chart.setUsePercentValues(false);
        chart.setDrawEntryLabels(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(58f);
        chart.setTransparentCircleRadius(62f);
        chart.setRotationEnabled(false);
        chart.setHighlightPerTapEnabled(true);
        chart.setCenterTextColor(ContextCompat.getColor(context, R.color.text_primary));
        chart.setCenterTextSize(14f);
        chart.setCenterText("Status\ndos pacotes");

        Description description = new Description();
        description.setText("");
        chart.setDescription(description);

        int total = Math.max(ativos, 0) + Math.max(inativos, 0);

        if (total <= 0) {
            chart.clear();
            chart.invalidate();
            return;
        }

        List<PieEntry> entries = new ArrayList<>();

        if (ativos > 0) {
            entries.add(new PieEntry(ativos, "Ativos"));
        }

        if (inativos > 0) {
            entries.add(new PieEntry(inativos, "Inativos"));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(6f);

        List<Integer> cores = new ArrayList<>();
        cores.add(ContextCompat.getColor(context, R.color.green_like_active));
        cores.add(ContextCompat.getColor(context, R.color.text_secondary));
        dataSet.setColors(cores);

        PieData data = new PieData(dataSet);
        data.setValueTextSize(12f);
        data.setValueTextColor(Color.WHITE);
        data.setValueFormatter(new IntegerValueFormatter());

        chart.setData(data);

        Legend legend = chart.getLegend();
        legend.setEnabled(true);
        legend.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        legend.setTextSize(11f);
        legend.setForm(Legend.LegendForm.CIRCLE);
        legend.setHorizontalAlignment(Legend.LegendHorizontalAlignment.CENTER);
        legend.setVerticalAlignment(Legend.LegendVerticalAlignment.BOTTOM);
        legend.setOrientation(Legend.LegendOrientation.HORIZONTAL);
        legend.setDrawInside(false);

        chart.animateY(700);
        chart.invalidate();
    }

    public static void configurarGraficoEngajamento(Context context,
                                                    HorizontalBarChart chart,
                                                    List<PacoteIntercambio> pacotes) {
        if (chart == null) {
            return;
        }

        aplicarBaseChart(chart);
        chart.setNoDataText("Sem avaliações ou visualizações registradas");

        List<PacoteIntercambio> topPacotes = topPorEngajamento(pacotes, 5);

        if (topPacotes.isEmpty() || somaEngajamento(topPacotes) <= 0) {
            chart.clear();
            chart.invalidate();
            return;
        }

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();

        for (int i = 0; i < topPacotes.size(); i++) {
            PacoteIntercambio pacote = topPacotes.get(i);
            int engajamento = calcularEngajamento(pacote);
            entries.add(new BarEntry(i, engajamento));
            labels.add(abreviar(sanitizar(pacote.getTitulo()), 16));
        }

        BarDataSet dataSet = new BarDataSet(entries, "Engajamento");
        dataSet.setColor(ContextCompat.getColor(context, R.color.color_accent));
        dataSet.setValueTextColor(ContextCompat.getColor(context, R.color.text_primary));
        dataSet.setValueTextSize(10f);
        dataSet.setDrawValues(true);

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.55f);

        chart.setData(data);
        chart.setFitBars(true);

        XAxis xAxis = chart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        xAxis.setTextSize(9f);
        xAxis.setDrawGridLines(false);
        xAxis.setValueFormatter(new LabelFormatter(labels));

        YAxis leftAxis = chart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setGranularity(1f);
        leftAxis.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(ContextCompat.getColor(context, R.color.divider_color));

        chart.getAxisRight().setEnabled(false);
        chart.getLegend().setEnabled(false);

        chart.animateY(700);
        chart.invalidate();
    }

    private static void aplicarBaseChart(BarChart chart) {
        chart.setScaleEnabled(false);
        chart.setDoubleTapToZoomEnabled(false);
        chart.setPinchZoom(false);
        chart.setDrawBarShadow(false);
        chart.setDrawGridBackground(false);
        chart.setExtraOffsets(8f, 8f, 8f, 8f);

        Description description = new Description();
        description.setText("");
        chart.setDescription(description);
    }

    private static List<PacoteIntercambio> topPorVisualizacoes(List<PacoteIntercambio> pacotes, int limite) {
        List<PacoteIntercambio> lista = copiarListaSegura(pacotes);

        Collections.sort(lista, (a, b) -> {
            int porViews = Integer.compare(
                    Math.max(b.getVisualizacoes(), 0),
                    Math.max(a.getVisualizacoes(), 0)
            );

            if (porViews != 0) {
                return porViews;
            }

            return Float.compare(Math.max(b.getNota(), 0f), Math.max(a.getNota(), 0f));
        });

        return limitar(lista, limite);
    }

    private static List<PacoteIntercambio> topPorEngajamento(List<PacoteIntercambio> pacotes, int limite) {
        List<PacoteIntercambio> lista = copiarListaSegura(pacotes);

        Collections.sort(lista, (a, b) ->
                Integer.compare(calcularEngajamento(b), calcularEngajamento(a))
        );

        return limitar(lista, limite);
    }

    private static List<PacoteIntercambio> copiarListaSegura(List<PacoteIntercambio> pacotes) {
        List<PacoteIntercambio> lista = new ArrayList<>();

        if (pacotes == null) {
            return lista;
        }

        for (PacoteIntercambio pacote : pacotes) {
            if (pacote != null) {
                lista.add(pacote);
            }
        }

        return lista;
    }

    private static List<PacoteIntercambio> limitar(List<PacoteIntercambio> pacotes, int limite) {
        if (pacotes.size() <= limite) {
            return pacotes;
        }

        return new ArrayList<>(pacotes.subList(0, limite));
    }

    private static int somaVisualizacoes(List<PacoteIntercambio> pacotes) {
        int soma = 0;

        for (PacoteIntercambio pacote : pacotes) {
            soma += Math.max(pacote.getVisualizacoes(), 0);
        }

        return soma;
    }

    private static int somaEngajamento(List<PacoteIntercambio> pacotes) {
        int soma = 0;

        for (PacoteIntercambio pacote : pacotes) {
            soma += calcularEngajamento(pacote);
        }

        return soma;
    }

    private static int calcularEngajamento(PacoteIntercambio pacote) {
        if (pacote == null) {
            return 0;
        }

        int visualizacoes = Math.max(pacote.getVisualizacoes(), 0);
        int avaliacoes = Math.max(pacote.getAvaliacoes(), 0);
        int nota = Math.round(Math.max(pacote.getNota(), 0f));

        return visualizacoes + (avaliacoes * 5) + nota;
    }

    private static String sanitizar(String valor) {
        return InputSecurityUtils.sanitizeUserText(valor != null ? valor : "").trim();
    }

    private static String abreviar(String texto, int max) {
        if (texto == null || texto.trim().isEmpty()) {
            return "Pacote";
        }

        String limpo = texto.trim();

        if (limpo.length() <= max) {
            return limpo;
        }

        return limpo.substring(0, Math.max(0, max - 1)) + "…";
    }

    private static class LabelFormatter extends ValueFormatter {

        private final List<String> labels;

        LabelFormatter(List<String> labels) {
            this.labels = labels != null ? labels : new ArrayList<>();
        }

        @Override
        public String getFormattedValue(float value) {
            int index = Math.round(value);

            if (index < 0 || index >= labels.size()) {
                return "";
            }

            return labels.get(index);
        }
    }

    private static class IntegerValueFormatter extends ValueFormatter {
        @Override
        public String getFormattedValue(float value) {
            return String.format(Locale.getDefault(), "%d", Math.round(value));
        }
    }
}