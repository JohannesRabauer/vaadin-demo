package com.example.carconfigurator.ui.steps;

import com.example.carconfigurator.domain.CarColor;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.ui.ConfiguratorState;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

import java.util.List;

public class ColorStep extends VerticalLayout {

    private final ConfiguratorState state;
    private Div svgContainer;
    private CarColor selectedColor;
    private Div selectedLabel;

    public ColorStep(CarConfiguratorService service, ConfiguratorState state) {
        this.state = state;
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        add(new H3("Step 3 — Choose Your Color"));
        add(new Paragraph("Select a paint color — the car preview will update instantly."));

        List<CarColor> colors = service.getAllColors();
        selectedColor = state.getColor() != null ? state.getColor() : colors.get(0);
        state.setColor(selectedColor);

        // --- Color Tile Grid ---
        HorizontalLayout colorTiles = new HorizontalLayout();
        colorTiles.setSpacing(true);
        colorTiles.setDefaultVerticalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);

        for (CarColor color : colors) {
            VerticalLayout tile = createColorTile(color);
            colorTiles.add(tile);
        }

        // --- Selected color label ---
        selectedLabel = new Div();
        selectedLabel.getStyle().set("font-weight", "600").set("font-size", "var(--lumo-font-size-m)");
        updateSelectedLabel();

        // --- SVG Car Silhouette Preview ---
        svgContainer = new Div();
        svgContainer.getElement().setProperty("innerHTML", buildCarSvg(selectedColor.getHexCode()));
        svgContainer.getStyle().set("margin-top", "var(--lumo-space-m)");

        add(colorTiles, selectedLabel, svgContainer);
    }

    private VerticalLayout createColorTile(CarColor color) {
        Div tile = new Div();
        tile.getStyle()
                .set("width", "64px")
                .set("height", "64px")
                .set("border-radius", "8px")
                .set("background-color", color.getHexCode())
                .set("cursor", "pointer")
                .set("border", color.equals(selectedColor)
                        ? "3px solid var(--lumo-primary-color)"
                        : "2px solid var(--lumo-contrast-20pct)")
                .set("transition", "transform 0.1s");

        Span tooltip = new Span(color.getName() + " — +"
                + (color.getPriceDelta().compareTo(java.math.BigDecimal.ZERO) == 0
                ? "free" : "€" + color.getPriceDelta().toPlainString()));
        tooltip.getStyle()
                .set("font-size", "var(--lumo-font-size-xs)")
                .set("display", "block")
                .set("text-align", "center")
                .set("max-width", "70px")
                .set("word-wrap", "break-word");

        VerticalLayout tileWrapper = new VerticalLayout(tile, tooltip);
        tileWrapper.setPadding(false);
        tileWrapper.setSpacing(false);
        tileWrapper.setDefaultHorizontalComponentAlignment(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        tileWrapper.getStyle().set("cursor", "pointer");

        tileWrapper.addClickListener(e -> {
            selectedColor = color;
            state.setColor(color);
            updateSelectedLabel();
            svgContainer.getElement().setProperty("innerHTML", buildCarSvg(color.getHexCode()));
        });

        return tileWrapper;
    }

    private void updateSelectedLabel() {
        selectedLabel.setText("Selected: " + selectedColor.getName() + " (" + selectedColor.getHexCode() + ")");
    }

    private String buildCarSvg(String bodyColor) {
        // A simplified car silhouette SVG using the chosen body color
        return """
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 480 200" width="480" height="200" role="img" aria-label="Car preview">
                  <!-- Shadow -->
                  <ellipse cx="240" cy="185" rx="200" ry="12" fill="#ccc" opacity="0.5"/>
                  <!-- Body lower -->
                  <rect x="40" y="120" width="400" height="55" rx="10" fill="%s"/>
                  <!-- Body upper (cabin) -->
                  <path d="M120 120 Q150 70 200 65 L300 65 Q350 70 360 120 Z" fill="%s"/>
                  <!-- Windshield front -->
                  <path d="M200 67 L215 118 L340 118 L355 70 Z" fill="#b8d4f0" opacity="0.8"/>
                  <!-- Windshield rear -->
                  <path d="M130 120 L140 75 L197 67 L210 120 Z" fill="#b8d4f0" opacity="0.7"/>
                  <!-- Front bumper -->
                  <path d="M40 140 Q30 155 35 175 L80 175 L80 140 Z" fill="#555"/>
                  <!-- Rear bumper -->
                  <path d="M440 140 Q450 155 445 175 L400 175 L400 140 Z" fill="#555"/>
                  <!-- Wheels -->
                  <circle cx="120" cy="178" r="22" fill="#222"/>
                  <circle cx="120" cy="178" r="12" fill="#888"/>
                  <circle cx="360" cy="178" r="22" fill="#222"/>
                  <circle cx="360" cy="178" r="12" fill="#888"/>
                  <!-- Door lines -->
                  <line x1="230" y1="120" x2="225" y2="175" stroke="#00000033" stroke-width="2"/>
                  <line x1="290" y1="120" x2="295" y2="175" stroke="#00000033" stroke-width="2"/>
                  <!-- Door handles -->
                  <rect x="240" y="148" width="25" height="5" rx="2" fill="#00000055"/>
                  <rect x="300" y="148" width="25" height="5" rx="2" fill="#00000055"/>
                  <!-- Headlight -->
                  <ellipse cx="55" cy="145" rx="14" ry="8" fill="#fffde7" stroke="#aaa" stroke-width="1"/>
                  <!-- Tail light -->
                  <rect x="428" y="137" width="14" height="18" rx="3" fill="#e53935" opacity="0.8"/>
                </svg>
                """.formatted(bodyColor, bodyColor);
    }

    public boolean isValid() {
        return state.getColor() != null;
    }
}
