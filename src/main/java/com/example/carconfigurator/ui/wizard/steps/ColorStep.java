package com.example.carconfigurator.ui.wizard.steps;

import com.example.carconfigurator.domain.CarColor;
import com.example.carconfigurator.repository.CarColorRepository;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.dom.Style;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 3: pick an exterior color from a grid of color tiles. The selection
 * is previewed live on an inline SVG car silhouette.
 */
public class ColorStep extends AbstractWizardStep {

    private static final String SVG_TEMPLATE =
            "<div style='display:flex;justify-content:center;padding:16px 0;'>"
            + "<svg width='340' height='150' viewBox='0 0 340 150' xmlns='http://www.w3.org/2000/svg'>"
            + "<path id='car-shadow' d='M15,120 L325,120 L325,124 L15,124 Z' fill='#00000022'/>"
            + "<path id='car-body' d='M20,110 C15,110 10,105 12,95 L28,65 C32,55 45,45 60,45 L110,45"
            + " C118,35 135,28 155,28 L215,28 C232,28 245,35 252,45 L280,45 C300,45 315,58 320,75"
            + " L322,95 C324,105 318,110 310,110 Z' fill='#CCCCCC' stroke='#222222' stroke-width='3'/>"
            + "<path d='M118,45 L128,32 C133,29 150,26 165,26 L210,26 C224,26 238,30 246,45 Z'"
            + " fill='#AEE3F5' fill-opacity='0.55' stroke='#222222' stroke-width='2'/>"
            + "<circle cx='85' cy='112' r='22' fill='#161616' stroke='#000' stroke-width='2'/>"
            + "<circle cx='85' cy='112' r='9' fill='#8a8a8a'/>"
            + "<circle cx='262' cy='112' r='22' fill='#161616' stroke='#000' stroke-width='2'/>"
            + "<circle cx='262' cy='112' r='9' fill='#8a8a8a'/>"
            + "</svg></div>";

    private final List<CarColor> colors;
    private final Map<CarColor, Div> tilesByColor = new HashMap<>();
    private final Html carSvg = new Html(SVG_TEMPLATE);
    private final Span selectedColorLabel = new Span();

    public ColorStep(CarConfigurationState state, CarColorRepository colorRepository) {
        super(state);
        this.colors = colorRepository.findAll();

        H3 heading = new H3("Exterior color");
        Paragraph info = new Paragraph("Choose a finish for your car. The preview updates instantly.");

        HorizontalLayout tileRow = new HorizontalLayout();
        tileRow.setWidthFull();
        tileRow.getStyle().set("flex-wrap", "wrap");
        for (CarColor color : colors) {
            Div tile = createColorTile(color);
            tilesByColor.put(color, tile);
            tileRow.add(tile);
        }

        selectedColorLabel.getStyle().set("font-weight", "600");

        VerticalLayout previewPanel = new VerticalLayout(carSvg, selectedColorLabel);
        previewPanel.setAlignItems(com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment.CENTER);
        previewPanel.setPadding(false);

        add(heading, info, tileRow, previewPanel);
    }

    private Div createColorTile(CarColor color) {
        Div tile = new Div();
        tile.setWidth("64px");
        tile.setHeight("64px");
        Style style = tile.getStyle();
        style.set("background-color", color.getHexCode());
        style.set("border-radius", "8px");
        style.set("margin", "6px");
        style.set("cursor", "pointer");
        style.set("border", "3px solid transparent");
        style.set("box-shadow", "0 1px 3px rgba(0,0,0,0.3)");
        tile.getElement().setAttribute("title", color.getName()
                + (color.getPriceDelta() != null && color.getPriceDelta().signum() > 0
                        ? " (+$" + color.getPriceDelta().toBigInteger() + ")" : ""));
        tile.addClickListener(e -> selectColor(color));
        return tile;
    }

    private void selectColor(CarColor color) {
        state.setColor(color);
        refreshSelection();
    }

    private void refreshSelection() {
        CarColor selected = state.getColor();
        tilesByColor.forEach((color, tile) ->
                tile.getStyle().set("border", color.equals(selected)
                        ? "3px solid var(--lumo-primary-color)" : "3px solid transparent"));
        if (selected != null) {
            carSvg.getElement().executeJs(
                    "this.querySelector('#car-body').setAttribute('fill', $0)", selected.getHexCode());
            String priceInfo = selected.getPriceDelta() != null && selected.getPriceDelta().signum() > 0
                    ? " (+$" + selected.getPriceDelta().toBigInteger() + ")" : "";
            selectedColorLabel.setText("Selected: " + selected.getName() + priceInfo);
        }
    }

    @Override
    public String getStepTitle() {
        return "Color";
    }

    @Override
    public void onEnter() {
        if (state.getColor() == null && !colors.isEmpty()) {
            state.setColor(colors.get(0));
        }
        refreshSelection();
    }

    @Override
    public boolean isValid() {
        return state.getColor() != null;
    }

    @Override
    public String getValidationMessage() {
        return "Please pick an exterior color to continue.";
    }
}
