package com.example.carconfigurator.ui;

import com.example.carconfigurator.model.CarColor;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.wizard.WizardState;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FlexLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import org.springframework.beans.factory.annotation.Autowired;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Route(value = "color", layout = MainLayout.class)
@PageTitle("Color | Car Configurator")
public class ColorPickerView extends VerticalLayout {

    private final CarConfiguratorService service;
    private final WizardState wizardState;

    private final List<Div> colorTiles = new ArrayList<>();
    private Div carSilhouette;
    private Span selectedColorLabel;

    @Autowired
    public ColorPickerView(CarConfiguratorService service, WizardState wizardState) {
        this.service = service;
        this.wizardState = wizardState;
        buildUI();
    }

    private void buildUI() {
        setSpacing(true);
        setPadding(true);
        setMaxWidth("900px");
        getStyle().set("margin", "0 auto");

        add(new WizardProgressBar(3));
        add(new H2("Step 3: Choose Your Color"));

        // Color tile grid
        H3 colorTitle = new H3("Available Colors");
        FlexLayout colorGrid = new FlexLayout();
        colorGrid.getStyle()
            .set("flex-wrap", "wrap")
            .set("gap", "var(--lumo-space-m)");

        for (CarColor color : service.getAllColors()) {
            Div tile = createColorTile(color);
            colorTiles.add(tile);
            colorGrid.add(tile);
        }

        // SVG car silhouette preview
        carSilhouette = createCarSilhouette();

        selectedColorLabel = new Span("No color selected");
        selectedColorLabel.getStyle()
            .set("font-size", "var(--lumo-font-size-m)")
            .set("font-weight", "bold")
            .set("color", "var(--lumo-secondary-text-color)")
            .set("margin-top", "var(--lumo-space-s)");

        H3 previewTitle = new H3("Preview");
        VerticalLayout previewPanel = new VerticalLayout(previewTitle, carSilhouette, selectedColorLabel);
        previewPanel.setAlignItems(Alignment.CENTER);
        previewPanel.getStyle()
            .set("background", "var(--lumo-contrast-5pct)")
            .set("border-radius", "var(--lumo-border-radius-l)")
            .set("padding", "var(--lumo-space-m)");

        HorizontalLayout navButtons = buildNavButtons();

        add(colorTitle, colorGrid, previewPanel, navButtons);

        // Restore selected color if any
        if (wizardState.getSelectedColor() != null) {
            applyColorSelection(wizardState.getSelectedColor());
        }
    }

    private Div createColorTile(CarColor color) {
        Div tile = new Div();
        tile.getStyle()
            .set("width", "100px")
            .set("cursor", "pointer")
            .set("border-radius", "var(--lumo-border-radius-m)")
            .set("overflow", "hidden")
            .set("border", "3px solid transparent")
            .set("transition", "border-color 0.2s");

        Div swatch = new Div();
        swatch.setHeight("60px");
        swatch.getStyle()
            .set("background-color", color.getHexCode())
            .set("border-bottom", "1px solid var(--lumo-contrast-20pct)");

        Div label = new Div();
        label.getStyle()
            .set("padding", "4px 6px")
            .set("font-size", "var(--lumo-font-size-xs)")
            .set("text-align", "center")
            .set("background", "var(--lumo-base-color)")
            .set("line-height", "1.3");
        label.getElement().setProperty("innerHTML",
            "<span>" + color.getName() + "</span><br/>"
            + "<span>+" + formatPrice(color.getPriceDelta()) + "</span>");

        Span typeBadge = new Span(color.getColorType());
        typeBadge.getStyle()
            .set("display", "block")
            .set("font-size", "var(--lumo-font-size-xxs)")
            .set("background", "var(--lumo-contrast-10pct)")
            .set("padding", "1px 4px")
            .set("text-align", "center")
            .set("color", "var(--lumo-secondary-text-color)");

        tile.add(swatch, label, typeBadge);

        tile.addClickListener(e -> {
            colorTiles.forEach(t -> t.getStyle().set("border-color", "transparent"));
            tile.getStyle().set("border-color", "var(--lumo-primary-color)");
            wizardState.setSelectedColor(color);
            applyColorSelection(color);
        });

        return tile;
    }

    private void applyColorSelection(CarColor color) {
        // Update silhouette fill
        String script = "document.getElementById('car-body-path') && " +
                "(document.getElementById('car-body-path').style.fill = '" + color.getHexCode() + "')";
        carSilhouette.getElement().executeJs(
            "this.querySelector('#car-body-path').style.fill = $0", color.getHexCode()
        );
        selectedColorLabel.setText(color.getName() + " · " + color.getColorType()
                + " · +" + formatPrice(color.getPriceDelta()));
        selectedColorLabel.getStyle().set("color", "var(--lumo-body-text-color)");

        // Update tile borders
        service.getAllColors().stream()
            .filter(c -> c.getId().equals(color.getId()))
            .findFirst()
            .ifPresent(c -> {
                int idx = service.getAllColors().indexOf(c);
                if (idx >= 0 && idx < colorTiles.size()) {
                    colorTiles.forEach(t -> t.getStyle().set("border-color", "transparent"));
                    colorTiles.get(idx).getStyle().set("border-color", "var(--lumo-primary-color)");
                }
            });
    }

    private Div createCarSilhouette() {
        String initialColor = wizardState.getSelectedColor() != null
                ? wizardState.getSelectedColor().getHexCode() : "#cccccc";

        String svgContent = "<svg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 400 160' " +
            "style='width:340px;height:136px;display:block;'>" +
            // Shadow
            "<ellipse cx='200' cy='148' rx='170' ry='10' fill='rgba(0,0,0,0.12)'/>" +
            // Car body - main shape
            "<path id='car-body-path' style='fill:" + initialColor + ";transition:fill 0.3s;' " +
            "d='M 60 110 L 40 110 Q 20 110 20 95 L 20 88 Q 20 80 35 80 " +
            "L 70 80 Q 80 55 110 50 L 160 45 Q 175 35 200 32 Q 225 29 250 30 " +
            "L 295 35 Q 320 40 340 55 L 365 72 Q 380 78 380 88 " +
            "L 380 95 Q 380 110 360 110 Z'/>" +
            // Roof
            "<path style='fill:" + initialColor + ";filter:brightness(0.85);transition:fill 0.3s;' " +
            "d='M 115 78 Q 125 52 155 46 L 200 40 Q 225 37 252 38 " +
            "L 295 44 Q 318 50 330 65 L 340 78 Z' id='car-roof-path'/>" +
            // Windows
            "<path style='fill:rgba(180,210,255,0.6);stroke:#aaa;stroke-width:1' " +
            "d='M 125 76 Q 132 55 155 50 L 195 46 L 195 76 Z'/>" +
            "<path style='fill:rgba(180,210,255,0.6);stroke:#aaa;stroke-width:1' " +
            "d='M 205 46 L 248 43 Q 268 46 284 58 L 295 76 L 205 76 Z'/>" +
            // Door lines
            "<line x1='200' y1='46' x2='200' y2='110' style='stroke:#888;stroke-width:1.5'/>" +
            "<line x1='120' y1='79' x2='120' y2='110' style='stroke:#888;stroke-width:1.5'/>" +
            "<line x1='300' y1='73' x2='300' y2='110' style='stroke:#888;stroke-width:1.5'/>" +
            // Front wheel arch
            "<ellipse cx='100' cy='110' rx='28' ry='28' style='fill:#1a1a1a;stroke:#444;stroke-width:2'/>" +
            "<ellipse cx='100' cy='110' rx='16' ry='16' style='fill:#555'/>" +
            "<ellipse cx='100' cy='110' rx='7' ry='7' style='fill:#999'/>" +
            // Rear wheel arch
            "<ellipse cx='300' cy='110' rx='28' ry='28' style='fill:#1a1a1a;stroke:#444;stroke-width:2'/>" +
            "<ellipse cx='300' cy='110' rx='16' ry='16' style='fill:#555'/>" +
            "<ellipse cx='300' cy='110' rx='7' ry='7' style='fill:#999'/>" +
            // Headlight
            "<ellipse cx='360' cy='85' rx='12' ry='7' style='fill:rgba(255,255,200,0.9);stroke:#aaa;stroke-width:1'/>" +
            // Taillight
            "<rect x='22' y='84' width='12' height='8' rx='2' style='fill:#cc2200;opacity:0.8'/>" +
            // Door handles
            "<rect x='147' y='90' width='16' height='4' rx='2' style='fill:#999'/>" +
            "<rect x='240' y='90' width='16' height='4' rx='2' style='fill:#999'/>" +
            // Grille
            "<rect x='348' y='88' width='14' height='16' rx='2' style='fill:#333'/>" +
            "</svg>";

        Div container = new Div();
        container.getElement().setProperty("innerHTML", svgContent);
        container.getStyle().set("display", "inline-block");
        return container;
    }

    private HorizontalLayout buildNavButtons() {
        Button backBtn = new Button("← Back", e ->
            getUI().ifPresent(ui -> ui.navigate(EngineTransmissionView.class)));
        backBtn.addThemeVariants(ButtonVariant.LUMO_TERTIARY);

        Button nextBtn = new Button("Next: Equipment →", e -> {
            if (!wizardState.isStep3Complete()) {
                Notification.show("Please select a color to continue.", 3000, Notification.Position.MIDDLE);
                return;
            }
            getUI().ifPresent(ui -> ui.navigate(EquipmentView.class));
        });
        nextBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY, ButtonVariant.LUMO_LARGE);

        HorizontalLayout nav = new HorizontalLayout(backBtn, nextBtn);
        nav.setSpacing(true);
        nav.getStyle().set("margin-top", "var(--lumo-space-m)");
        return nav;
    }

    private String formatPrice(java.math.BigDecimal price) {
        return NumberFormat.getCurrencyInstance(Locale.GERMANY).format(price);
    }
}
