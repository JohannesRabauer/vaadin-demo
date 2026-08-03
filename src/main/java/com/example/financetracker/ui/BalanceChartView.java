package com.example.financetracker.ui;

import com.example.financetracker.finance.FinanceEntry;
import com.example.financetracker.finance.FinanceStorageService;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/** View showing the cumulative account balance over time as a simple line chart. */
@Route("chart")
@PageTitle("Balance Over Time | Personal Finance Tracker")
public class BalanceChartView extends VerticalLayout {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 400;
    private static final int PADDING_LEFT = 70;
    private static final int PADDING_RIGHT = 20;
    private static final int PADDING_TOP = 20;
    private static final int PADDING_BOTTOM = 50;

    private final FinanceStorageService storageService;

    public BalanceChartView(FinanceStorageService storageService) {
        this.storageService = storageService;

        setSizeFull();
        add(new H2("Balance Over Time"));
        renderChart();
    }

    private void renderChart() {
        List<FinanceEntry> entries = storageService.findAll();

        if (entries.isEmpty()) {
            add(new Paragraph("No entries yet. Add some entries in the History view to see your balance evolve."));
            return;
        }

        BigDecimal running = BigDecimal.ZERO;
        java.util.List<String> dates = new java.util.ArrayList<>();
        java.util.List<BigDecimal> balances = new java.util.ArrayList<>();
        for (FinanceEntry entry : entries) {
            running = running.add(entry.getAmount());
            dates.add(entry.getDate().format(DateTimeFormatter.ofPattern("MM-dd")));
            balances.add(running);
        }

        add(new Html(buildSvg(dates, balances)));
    }

    private String buildSvg(List<String> dates, List<BigDecimal> balances) {
        double min = balances.stream().mapToDouble(BigDecimal::doubleValue).min().orElse(0);
        double max = balances.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
        // Always include zero so the chart shows where the balance crosses zero.
        min = Math.min(min, 0);
        max = Math.max(max, 0);
        if (max - min < 1e-9) {
            max = min + 1;
        }
        // Add a little breathing room above/below.
        double range = max - min;
        min -= range * 0.1;
        max += range * 0.1;
        range = max - min;

        int chartWidth = WIDTH - PADDING_LEFT - PADDING_RIGHT;
        int chartHeight = HEIGHT - PADDING_TOP - PADDING_BOTTOM;
        int n = balances.size();

        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 ").append(WIDTH).append(' ').append(HEIGHT)
                .append("' style='width:100%;max-width:").append(WIDTH).append("px;height:auto;font-family:sans-serif;font-size:12px;'>");

        // Background
        svg.append("<rect x='0' y='0' width='").append(WIDTH).append("' height='").append(HEIGHT)
                .append("' fill='var(--lumo-base-color, #fff)' />");

        // Y axis grid lines + labels (5 steps)
        int steps = 5;
        for (int i = 0; i <= steps; i++) {
            double value = min + range * i / steps;
            int y = PADDING_TOP + chartHeight - (int) ((value - min) / range * chartHeight);
            svg.append("<line x1='").append(PADDING_LEFT).append("' y1='").append(y)
                    .append("' x2='").append(WIDTH - PADDING_RIGHT).append("' y2='").append(y)
                    .append("' stroke='#e0e0e0' stroke-width='1' />");
            svg.append("<text x='").append(PADDING_LEFT - 8).append("' y='").append(y + 4)
                    .append("' text-anchor='end' fill='#666'>")
                    .append(String.format(Locale.US, "%.2f", value)).append("</text>");
        }

        // Zero line, highlighted
        int zeroY = PADDING_TOP + chartHeight - (int) ((0 - min) / range * chartHeight);
        svg.append("<line x1='").append(PADDING_LEFT).append("' y1='").append(zeroY)
                .append("' x2='").append(WIDTH - PADDING_RIGHT).append("' y2='").append(zeroY)
                .append("' stroke='#999' stroke-width='1' stroke-dasharray='4 2' />");

        // Data line + points
        StringBuilder points = new StringBuilder();
        int labelEvery = Math.max(1, n / 8);
        for (int i = 0; i < n; i++) {
            int x = PADDING_LEFT + (n == 1 ? chartWidth / 2 : (int) ((double) i / (n - 1) * chartWidth));
            double value = balances.get(i).doubleValue();
            int y = PADDING_TOP + chartHeight - (int) ((value - min) / range * chartHeight);
            points.append(x).append(',').append(y).append(' ');

            if (i % labelEvery == 0 || i == n - 1) {
                svg.append("<text x='").append(x).append("' y='").append(HEIGHT - PADDING_BOTTOM + 20)
                        .append("' text-anchor='middle' fill='#666'>").append(dates.get(i)).append("</text>");
            }
        }
        svg.append("<polyline fill='none' stroke='#1676f3' stroke-width='2' points='")
                .append(points.toString().trim()).append("' />");

        for (int i = 0; i < n; i++) {
            int x = PADDING_LEFT + (n == 1 ? chartWidth / 2 : (int) ((double) i / (n - 1) * chartWidth));
            double value = balances.get(i).doubleValue();
            int y = PADDING_TOP + chartHeight - (int) ((value - min) / range * chartHeight);
            svg.append("<circle cx='").append(x).append("' cy='").append(y).append("' r='3' fill='#1676f3'>")
                    .append("<title>").append(dates.get(i)).append(": ")
                    .append(String.format(Locale.US, "%.2f", value)).append("</title></circle>");
        }

        // Axes
        svg.append("<line x1='").append(PADDING_LEFT).append("' y1='").append(PADDING_TOP)
                .append("' x2='").append(PADDING_LEFT).append("' y2='").append(PADDING_TOP + chartHeight)
                .append("' stroke='#333' stroke-width='1' />");
        svg.append("<line x1='").append(PADDING_LEFT).append("' y1='").append(PADDING_TOP + chartHeight)
                .append("' x2='").append(WIDTH - PADDING_RIGHT).append("' y2='").append(PADDING_TOP + chartHeight)
                .append("' stroke='#333' stroke-width='1' />");

        svg.append("</svg>");
        return svg.toString();
    }
}
