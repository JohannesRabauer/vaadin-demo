package com.example.carconfigurator.ui.view;

import java.util.List;

import com.example.carconfigurator.entity.ColorOption;
import com.example.carconfigurator.repository.ColorOptionRepository;
import com.example.carconfigurator.ui.CarConfiguration;
import com.example.carconfigurator.ui.MainLayout;
import com.example.carconfigurator.ui.WizardProgress;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Wizard step 3: choose the exterior color. Colors are shown as a grid of clickable tiles;
 * the chosen color is previewed live on an inline SVG car silhouette.
 */
@Route(value = "color", layout = MainLayout.class)
@PageTitle("Color | Car Configurator")
public class ColorView extends VerticalLayout implements BeforeEnterObserver {

    private final CarConfiguration configuration;
    private final HorizontalLayout tilesLayout = new HorizontalLayout();
    private final Html silhouette;
    private List<ColorOption> colors = List.of();
    private static final String DEFAULT_HEX = "#c8c8c8";

    public ColorView(CarConfiguration configuration, ColorOptionRepository colorOptionRepository) {
        this.configuration = configuration;
        setSizeFull();
        setSpacing(false);
        setPadding(false);

        add(new WizardProgress(2));

        VerticalLayout content = new VerticalLayout();
        content.setMaxWidth("900px");
        content.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.Padding.LARGE);

        H2 heading = new H2("Pick a color");
        Paragraph intro = new Paragraph("Choose an exterior finish. The preview below updates instantly.");

        silhouette = new Html(buildSvg(configuration.getColor() != null ? configuration.getColor().getHex() : DEFAULT_HEX));
        Div silhouetteWrapper = new Div(silhouette);
        silhouetteWrapper.addClassNames(LumoUtility.Padding.MEDIUM, LumoUtility.Background.CONTRAST_5,
                LumoUtility.BorderRadius.LARGE);
        silhouetteWrapper.getStyle().set("text-align", "center");

        colors = colorOptionRepository.findAll();
        tilesLayout.getStyle().set("flex-wrap", "wrap");
        renderTiles();

        Button back = new Button("Back", event -> getUI().ifPresent(ui -> ui.navigate(EngineTransmissionView.class)));
        Button next = new Button("Next: Equipment", event -> getUI().ifPresent(ui -> ui.navigate(EquipmentView.class)));
        next.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout nav = new HorizontalLayout(back, next);
        nav.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        nav.setWidthFull();
        nav.addClassNames(LumoUtility.Margin.Top.LARGE);

        content.add(heading, intro, silhouetteWrapper, tilesLayout, nav);
        add(content);
    }

    private void renderTiles() {
        tilesLayout.removeAll();
        for (ColorOption color : colors) {
            tilesLayout.add(createTile(color));
        }
    }

    private Div createTile(ColorOption color) {
        Div tile = new Div();
        tile.setWidth("90px");
        tile.getStyle().set("cursor", "pointer");
        tile.getStyle().set("text-align", "center");

        Div swatch = new Div();
        swatch.setWidth("70px");
        swatch.setHeight("70px");
        swatch.getStyle().set("background", color.getHex());
        swatch.getStyle().set("border-radius", "50%");
        swatch.getStyle().set("margin", "0 auto");
        swatch.getStyle().set("border", isSelected(color) ? "3px solid var(--lumo-primary-color)"
                : "3px solid var(--lumo-contrast-20pct)");
        swatch.getStyle().set("box-sizing", "border-box");
        swatch.getStyle().set("transition", "border 0.15s ease-in-out");

        Span label = new Span(color.getName());
        label.getStyle().set("display", "block");
        label.getStyle().set("font-size", "0.8rem");
        label.getStyle().set("margin-top", "4px");

        tile.add(swatch, label);
        tile.addClickListener(event -> selectColor(color));
        return tile;
    }

    private boolean isSelected(ColorOption color) {
        return configuration.getColor() != null && configuration.getColor().getId().equals(color.getId());
    }

    private void selectColor(ColorOption color) {
        configuration.setColor(color);
        updateSilhouette(color.getHex());
        renderTiles();
    }

    private void updateSilhouette(String hex) {
        silhouette.getElement().executeJs(
                "const svg = this; const body = svg.querySelector('#carBody'); if (body) { body.setAttribute('fill', $0); }",
                hex);
    }

    private String buildSvg(String hex) {
        return "<svg id='carSvg' width='420' height='160' viewBox='0 0 420 160' xmlns='http://www.w3.org/2000/svg'>"
                + "<ellipse cx='210' cy='140' rx='190' ry='10' fill='rgba(0,0,0,0.15)'/>"
                + "<path id='carBody' fill='" + hex + "' stroke='#333' stroke-width='2' "
                + "d='M40,120 L40,95 Q45,70 90,65 L130,45 Q160,30 220,30 L270,45 L330,65 Q380,70 385,95 L385,120 "
                + "Q385,128 375,128 L360,128 Q358,110 340,110 Q322,110 320,128 L120,128 "
                + "Q118,110 100,110 Q82,110 80,128 L45,128 Q40,128 40,120 Z'/>"
                + "<circle cx='100' cy='128' r='18' fill='#222'/><circle cx='100' cy='128' r='8' fill='#888'/>"
                + "<circle cx='340' cy='128' r='18' fill='#222'/><circle cx='340' cy='128' r='8' fill='#888'/>"
                + "<path d='M135,48 Q165,33 220,33 L262,46 L270,64 L128,64 Z' fill='rgba(200,230,255,0.55)' stroke='#333' stroke-width='1.5'/>"
                + "</svg>";
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (configuration.getColor() != null) {
            updateSilhouette(configuration.getColor().getHex());
        }
    }
}
