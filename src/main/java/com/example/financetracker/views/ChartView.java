package com.example.financetracker.views;

import com.example.financetracker.model.FinanceEntry;
import com.example.financetracker.service.FinanceService;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.TreeMap;

@Route(value = "chart", layout = MainLayout.class)
@PageTitle("Balance Over Time | Finance Tracker")
public class ChartView extends VerticalLayout {

    private final FinanceService financeService;

    public ChartView(FinanceService financeService) {
        this.financeService = financeService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("Balance Over Time"));
        buildChart();
    }

    private void buildChart() {
        List<FinanceEntry> entries = financeService.getEntries();

        if (entries.isEmpty()) {
            add(new Span("No transactions yet. Add some entries in the History view."));
            return;
        }

        // Accumulate balance per day
        TreeMap<LocalDate, BigDecimal> dailyBalance = new TreeMap<>();
        for (FinanceEntry entry : entries) {
            dailyBalance.merge(entry.getDate(), entry.getSignedAmount(), BigDecimal::add);
        }

        // Build running balance series
        TreeMap<LocalDate, BigDecimal> runningBalanceMap = new TreeMap<>();
        BigDecimal runningBalance = BigDecimal.ZERO;
        for (var entry : dailyBalance.entrySet()) {
            runningBalance = runningBalance.add(entry.getValue());
            runningBalanceMap.put(entry.getKey(), runningBalance);
        }

        if (runningBalanceMap.isEmpty()) {
            add(new Span("No data to display."));
            return;
        }

        Div chartContainer = new Div();
        chartContainer.setWidthFull();
        chartContainer.setHeight("500px");
        chartContainer.getElement().setProperty("innerHTML", generateSvgChart(runningBalanceMap));

        add(chartContainer);
    }

    private String generateSvgChart(TreeMap<LocalDate, BigDecimal> data) {
        int width = 1000;
        int height = 500;
        int padding = 60;

        LocalDate minDate = data.firstKey();
        LocalDate maxDate = data.lastKey();
        long dayRange = ChronoUnit.DAYS.between(minDate, maxDate);
        if (dayRange == 0) {
            dayRange = 1;
        }

        BigDecimal minValue = data.values().stream().min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal maxValue = data.values().stream().max(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
        BigDecimal valueRange = maxValue.subtract(minValue);
        if (valueRange.compareTo(BigDecimal.ZERO) == 0) {
            valueRange = BigDecimal.ONE;
        }

        StringBuilder svg = new StringBuilder();
        svg.append(String.format("<svg width=\"100%%\" height=\"100%%\" viewBox=\"0 0 %d %d\" xmlns=\"http://www.w3.org/2000/svg\">", width, height));
        
        // Background
        svg.append("<rect width=\"100%\" height=\"100%\" fill=\"#fafafa\"/>");
        
        // Grid lines
        svg.append("<g stroke=\"#e0e0e0\" stroke-width=\"1\">");
        for (int i = 0; i <= 5; i++) {
            int y = padding + (height - 2 * padding) * i / 5;
            svg.append(String.format("<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\"/>", padding, y, width - padding, y));
        }
        svg.append("</g>");

        // Build path
        StringBuilder pathData = new StringBuilder();
        boolean first = true;
        for (var entry : data.entrySet()) {
            LocalDate date = entry.getKey();
            BigDecimal value = entry.getValue();

            long dayOffset = ChronoUnit.DAYS.between(minDate, date);
            double xRatio = (double) dayOffset / dayRange;
            int x = padding + (int) (xRatio * (width - 2 * padding));

            double valueOffset = value.subtract(minValue).doubleValue();
            double yRatio = valueOffset / valueRange.doubleValue();
            int y = height - padding - (int) (yRatio * (height - 2 * padding));

            if (first) {
                pathData.append(String.format("M %d %d", x, y));
                first = false;
            } else {
                pathData.append(String.format(" L %d %d", x, y));
            }
        }

        // Area fill
        if (!first) {
            LocalDate lastDate = data.lastKey();
            long lastDayOffset = ChronoUnit.DAYS.between(minDate, lastDate);
            double lastXRatio = (double) lastDayOffset / dayRange;
            int lastX = padding + (int) (lastXRatio * (width - 2 * padding));
            
            svg.append(String.format("<path d=\"%s L %d %d L %d %d Z\" fill=\"#bbdefb\" opacity=\"0.5\"/>",
                    pathData.toString(), lastX, height - padding, padding, height - padding));
        }

        // Line
        svg.append(String.format("<path d=\"%s\" stroke=\"#2196f3\" stroke-width=\"2\" fill=\"none\"/>", pathData.toString()));

        // Data points
        for (var entry : data.entrySet()) {
            LocalDate date = entry.getKey();
            BigDecimal value = entry.getValue();

            long dayOffset = ChronoUnit.DAYS.between(minDate, date);
            double xRatio = (double) dayOffset / dayRange;
            int x = padding + (int) (xRatio * (width - 2 * padding));

            double valueOffset = value.subtract(minValue).doubleValue();
            double yRatio = valueOffset / valueRange.doubleValue();
            int y = height - padding - (int) (yRatio * (height - 2 * padding));

            svg.append(String.format("<circle cx=\"%d\" cy=\"%d\" r=\"4\" fill=\"#1976d2\"/>", x, y));
        }

        // Axes
        svg.append(String.format("<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#000\" stroke-width=\"2\"/>",
                padding, height - padding, width - padding, height - padding));
        svg.append(String.format("<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#000\" stroke-width=\"2\"/>",
                padding, padding, padding, height - padding));

        // Axis labels
        svg.append("<g font-family=\"Arial\" font-size=\"12\" fill=\"#333\">");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd");
        svg.append(String.format("<text x=\"%d\" y=\"%d\" text-anchor=\"middle\">%s</text>",
                padding, height - padding + 20, minDate.format(formatter)));
        svg.append(String.format("<text x=\"%d\" y=\"%d\" text-anchor=\"middle\">%s</text>",
                width - padding, height - padding + 20, maxDate.format(formatter)));
        
        svg.append(String.format("<text x=\"%d\" y=\"%d\" text-anchor=\"end\">%.2f €</text>",
                padding - 10, height - padding + 5, minValue.doubleValue()));
        svg.append(String.format("<text x=\"%d\" y=\"%d\" text-anchor=\"end\">%.2f €</text>",
                padding - 10, padding + 5, maxValue.doubleValue()));
        svg.append("</g>");

        svg.append("</svg>");
        return svg.toString();
    }
}
