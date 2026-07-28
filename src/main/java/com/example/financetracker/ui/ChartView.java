package com.example.financetracker.ui;

import com.example.financetracker.service.FinanceService;
import com.vaadin.flow.component.AttachEvent;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Route(value = "chart", layout = MainLayout.class)
@PageTitle("Balance Chart – Finance Tracker")
public class ChartView extends VerticalLayout {

    private final FinanceService financeService;
    private final Div chartContainer = new Div();

    public ChartView(FinanceService financeService) {
        this.financeService = financeService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        chartContainer.setWidthFull();
        chartContainer.getStyle().set("max-width", "900px").set("align-self", "center");

        add(new H2("Balance Over Time"), chartContainer);
    }

    @Override
    protected void onAttach(AttachEvent attachEvent) {
        super.onAttach(attachEvent);
        renderChart();
    }

    private void renderChart() {
        List<FinanceService.BalancePoint> points = financeService.getBalanceHistory();

        if (points.isEmpty()) {
            chartContainer.getElement().setProperty("innerHTML",
                    "<p style=\"color:#57606a\">No data yet. Add some entries in the History view.</p>");
            return;
        }

        chartContainer.getElement().setProperty("innerHTML", buildSvg(points));
    }

    private String buildSvg(List<FinanceService.BalancePoint> points) {
        final int svgW = 860;
        final int svgH = 400;
        final int padL = 90;
        final int padR = 30;
        final int padT = 30;
        final int padB = 55;
        final int cW = svgW - padL - padR;   // chart area width
        final int cH = svgH - padT - padB;   // chart area height

        // Y range
        BigDecimal minBal = points.stream().map(FinanceService.BalancePoint::balance).min(BigDecimal::compareTo).get();
        BigDecimal maxBal = points.stream().map(FinanceService.BalancePoint::balance).max(BigDecimal::compareTo).get();
        BigDecimal range = maxBal.subtract(minBal);
        if (range.compareTo(BigDecimal.ZERO) == 0) range = BigDecimal.ONE;
        BigDecimal pad = range.multiply(new BigDecimal("0.1"));
        BigDecimal yMin = minBal.subtract(pad);
        BigDecimal yMax = maxBal.add(pad);
        BigDecimal yRange = yMax.subtract(yMin);

        // X range
        var firstDate = points.get(0).date();
        var lastDate = points.get(points.size() - 1).date();
        long totalDays = ChronoUnit.DAYS.between(firstDate, lastDate);
        if (totalDays == 0) totalDays = 1;
        final long tDays = totalDays;

        // Coordinate helpers
        double xRight = padL + cW;  // rightmost x coordinate
        double xLeft  = padL;       // leftmost x coordinate
        double yBottom = padT + cH; // bottom y coordinate

        // Build data point coordinates
        double[] xs = new double[points.size()];
        double[] ys = new double[points.size()];
        StringBuilder ptsSb = new StringBuilder();
        for (int i = 0; i < points.size(); i++) {
            var p = points.get(i);
            long days = ChronoUnit.DAYS.between(firstDate, p.date());
            xs[i] = padL + (double) days / tDays * cW;
            double frac = p.balance().subtract(yMin).divide(yRange, 10, RoundingMode.HALF_UP).doubleValue();
            ys[i] = padT + cH - frac * cH;
            ptsSb.append(String.format("%.2f,%.2f ", xs[i], ys[i]));
        }
        String linePoints = ptsSb.toString().trim();

        // Area polygon: data points + bottom-right corner + bottom-left corner
        String areaPoints = linePoints
                + String.format(" %.2f,%.2f %.2f,%.2f", xs[xs.length - 1], yBottom, xs[0], yBottom);

        // Y-axis ticks and grid
        StringBuilder yTicks = new StringBuilder();
        int yTickCount = 5;
        for (int i = 0; i <= yTickCount; i++) {
            double frac = (double) i / yTickCount;
            BigDecimal val = yMin.add(yRange.multiply(BigDecimal.valueOf(frac)));
            double y = padT + cH - frac * cH;
            yTicks.append(String.format(
                    "<line x1=\"%.0f\" y1=\"%.1f\" x2=\"%.0f\" y2=\"%.1f\" stroke=\"#e5e7eb\" stroke-width=\"1\"/>",
                    xLeft, y, xRight, y));
            yTicks.append(String.format(
                    "<text x=\"%.0f\" y=\"%.1f\" text-anchor=\"end\" dominant-baseline=\"middle\" font-size=\"11\" fill=\"#57606a\">%.0f\u20ac</text>",
                    xLeft - 8, y, val.doubleValue()));
        }

        // X-axis labels (up to 7)
        StringBuilder xTicks = new StringBuilder();
        int xTickCount = Math.min(7, points.size());
        for (int i = 0; i < xTickCount; i++) {
            int idx = (points.size() - 1) * i / Math.max(1, xTickCount - 1);
            double x = xs[idx];
            String label = points.get(idx).date().toString();
            xTicks.append(String.format(
                    "<text x=\"%.1f\" y=\"%.0f\" text-anchor=\"middle\" font-size=\"11\" fill=\"#57606a\">%s</text>",
                    x, yBottom + 18, label));
        }

        // Zero line
        String zeroline = "";
        if (yMin.compareTo(BigDecimal.ZERO) < 0 && yMax.compareTo(BigDecimal.ZERO) > 0) {
            double frac = BigDecimal.ZERO.subtract(yMin).divide(yRange, 10, RoundingMode.HALF_UP).doubleValue();
            double y = padT + cH - frac * cH;
            zeroline = String.format(
                    "<line x1=\"%.0f\" y1=\"%.1f\" x2=\"%.0f\" y2=\"%.1f\" stroke=\"#aaa\" stroke-width=\"1\" stroke-dasharray=\"4,3\"/>",
                    xLeft, y, xRight, y);
        }

        // Data circles with SVG title tooltips
        StringBuilder circles = new StringBuilder();
        for (int i = 0; i < points.size(); i++) {
            var p = points.get(i);
            String color = p.balance().compareTo(BigDecimal.ZERO) >= 0 ? "#22863a" : "#cb2431";
            circles.append(String.format(
                    "<circle cx=\"%.2f\" cy=\"%.2f\" r=\"4\" fill=\"%s\" stroke=\"white\" stroke-width=\"1.5\"><title>%s: %.2f \u20ac</title></circle>",
                    xs[i], ys[i], color, p.date(), p.balance().doubleValue()));
        }

        return String.format(
                "<svg width=\"100%%\" viewBox=\"0 0 %d %d\" xmlns=\"http://www.w3.org/2000/svg\" " +
                "style=\"font-family:-apple-system,'Segoe UI',system-ui,sans-serif;display:block\">" +
                // chart background
                "<rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\" fill=\"#f7f8fa\" rx=\"4\"/>" +
                // y grid + labels
                "%s" +
                // zero line
                "%s" +
                // axes
                "<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#ccc\" stroke-width=\"1\"/>" +
                "<line x1=\"%d\" y1=\"%d\" x2=\"%d\" y2=\"%d\" stroke=\"#ccc\" stroke-width=\"1\"/>" +
                // area fill
                "<polygon points=\"%s\" fill=\"#3b82d4\" fill-opacity=\"0.08\"/>" +
                // line
                "<polyline points=\"%s\" fill=\"none\" stroke=\"#3b82d4\" stroke-width=\"2.5\" stroke-linejoin=\"round\" stroke-linecap=\"round\"/>" +
                // x labels
                "%s" +
                // circles
                "%s" +
                "</svg>",
                svgW, svgH,
                padL, padT, cW, cH,
                yTicks,
                zeroline,
                padL, padT, padL, padT + cH,
                padL, padT + cH, padL + cW, padT + cH,
                areaPoints,
                linePoints,
                xTicks,
                circles
        );
    }
}
