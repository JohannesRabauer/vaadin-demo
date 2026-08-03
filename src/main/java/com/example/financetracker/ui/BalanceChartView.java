package com.example.financetracker.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.example.financetracker.finance.FinanceEntry;
import com.example.financetracker.finance.FinanceStorageService;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Shows a simple line diagram of the running balance (sum of all entries so far) over time.
 * The chart is rendered as a hand-built SVG to avoid any dependency on additional/commercial
 * charting components.
 */
@Route(value = "chart", layout = MainLayout.class)
@PageTitle("Balance Over Time | Personal Finance Tracker")
public class BalanceChartView extends VerticalLayout {

    private static final DateTimeFormatter LABEL_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final int WIDTH = 900;
    private static final int HEIGHT = 400;
    private static final int PADDING = 50;

    private final Div chartContainer = new Div();

    public BalanceChartView(FinanceStorageService storageService) {
        setSizeFull();
        H2 title = new H2("Balance over time");
        add(title);

        List<FinanceEntry> entries = storageService.findAll();
        if (entries.isEmpty()) {
            add(new Paragraph("No entries yet. Add some entries in the History view to see your balance develop over time."));
            return;
        }

        chartContainer.getStyle().set("width", "100%").set("overflow-x", "auto");
        chartContainer.add(new Html(buildChartSvg(entries)));
        add(chartContainer);
    }

    private String buildChartSvg(List<FinanceEntry> entries) {
        // Build cumulative balance points, one per entry, ordered by date.
        List<LocalDate> dates = new ArrayList<>();
        List<BigDecimal> balances = new ArrayList<>();
        BigDecimal running = BigDecimal.ZERO;
        for (FinanceEntry entry : entries) {
            running = running.add(entry.getAmount());
            dates.add(entry.getDate());
            balances.add(running);
        }

        double min = balances.stream().mapToDouble(BigDecimal::doubleValue).min().orElse(0);
        double max = balances.stream().mapToDouble(BigDecimal::doubleValue).max().orElse(0);
        if (min == max) {
            min -= 1;
            max += 1;
        }
        // Add a little breathing room above/below the min/max lines.
        double range = max - min;
        min -= range * 0.1;
        max += range * 0.1;
        range = max - min;

        int n = balances.size();
        double plotWidth = WIDTH - 2.0 * PADDING;
        double plotHeight = HEIGHT - 2.0 * PADDING;

        StringBuilder points = new StringBuilder();
        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < n; i++) {
            double x = PADDING + (n == 1 ? plotWidth / 2 : (plotWidth * i / (double) (n - 1)));
            double y = PADDING + plotHeight - ((balances.get(i).doubleValue() - min) / range) * plotHeight;
            points.append(String.format(Locale.US, "%.1f,%.1f ", x, y));
            dots.append(String.format(Locale.US,
                    "<circle cx='%.1f' cy='%.1f' r='4' fill='#1676f3'><title>%s: %.2f €</title></circle>",
                    x, y, dates.get(i).format(LABEL_FORMAT), balances.get(i).doubleValue()));
        }

        double zeroY = PADDING + plotHeight - ((0 - min) / range) * plotHeight;
        boolean showZeroLine = 0 >= min && 0 <= max;

        String firstLabel = dates.get(0).format(LABEL_FORMAT);
        String lastLabel = dates.get(n - 1).format(LABEL_FORMAT);

        StringBuilder svg = new StringBuilder();
        svg.append("<svg xmlns='http://www.w3.org/2000/svg' width='").append(WIDTH).append("' height='")
                .append(HEIGHT).append("' viewBox='0 0 ").append(WIDTH).append(" ").append(HEIGHT)
                .append("' style='font-family: sans-serif;'>");

        // Axes
        svg.append(String.format(Locale.US, "<line x1='%d' y1='%d' x2='%d' y2='%d' stroke='#ccc' />", PADDING,
                PADDING, PADDING, HEIGHT - PADDING));
        svg.append(String.format(Locale.US, "<line x1='%d' y1='%d' x2='%d' y2='%d' stroke='#ccc' />", PADDING,
                HEIGHT - PADDING, WIDTH - PADDING, HEIGHT - PADDING));

        if (showZeroLine) {
            svg.append(String.format(Locale.US,
                    "<line x1='%d' y1='%.1f' x2='%d' y2='%.1f' stroke='#e0e0e0' stroke-dasharray='4' />", PADDING,
                    zeroY, WIDTH - PADDING, zeroY));
        }

        // Y axis labels (min/max)
        svg.append(String.format(Locale.US, "<text x='%d' y='%d' font-size='12' fill='#666'>%.2f €</text>", 5,
                PADDING + 4, max));
        svg.append(String.format(Locale.US, "<text x='%d' y='%d' font-size='12' fill='#666'>%.2f €</text>", 5,
                HEIGHT - PADDING + 4, min));

        // X axis labels (first/last date)
        svg.append(String.format(Locale.US, "<text x='%d' y='%d' font-size='12' fill='#666'>%s</text>", PADDING,
                HEIGHT - PADDING + 20, firstLabel));
        svg.append(String.format(Locale.US,
                "<text x='%d' y='%d' font-size='12' fill='#666' text-anchor='end'>%s</text>", WIDTH - PADDING,
                HEIGHT - PADDING + 20, lastLabel));

        // Balance line
        svg.append("<polyline fill='none' stroke='#1676f3' stroke-width='2' points='").append(points).append("' />");
        svg.append(dots);

        svg.append("</svg>");
        return svg.toString();
    }
}
