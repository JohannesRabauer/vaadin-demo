package com.example.carconfigurator.ui.view;

import com.example.carconfigurator.entity.EngineType;
import com.example.carconfigurator.entity.TransmissionType;
import com.example.carconfigurator.ui.CarConfiguration;
import com.example.carconfigurator.ui.MainLayout;
import com.example.carconfigurator.ui.WizardProgress;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Wizard step 2: choose the engine/powertrain type and the transmission/gearbox.
 */
@Route(value = "engine", layout = MainLayout.class)
@PageTitle("Engine & Transmission | Car Configurator")
public class EngineTransmissionView extends VerticalLayout implements BeforeEnterObserver {

    private final CarConfiguration configuration;
    private final ComboBox<EngineType> engineComboBox = new ComboBox<>("Engine type");
    private final Select<TransmissionType> transmissionSelect = new Select<>();

    public EngineTransmissionView(CarConfiguration configuration) {
        this.configuration = configuration;
        setSizeFull();
        setSpacing(false);
        setPadding(false);

        add(new WizardProgress(1));

        VerticalLayout content = new VerticalLayout();
        content.setMaxWidth("700px");
        content.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.Padding.LARGE);

        H2 heading = new H2("Powertrain");
        Paragraph intro = new Paragraph("Select the engine and transmission that best suits your driving style.");

        engineComboBox.setItems(EngineType.values());
        engineComboBox.setItemLabelGenerator(engine -> engine.getLabel() + " (" + engine.getDescription() + ")"
                + (engine.getPriceDelta().signum() > 0 ? " +$" + engine.getPriceDelta().toPlainString() : ""));
        engineComboBox.setWidthFull();
        engineComboBox.setValue(configuration.getEngine());
        engineComboBox.setAllowCustomValue(false);
        engineComboBox.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                configuration.setEngine(event.getValue());
            }
        });

        transmissionSelect.setLabel("Transmission / Gearbox");
        transmissionSelect.setItems(TransmissionType.values());
        transmissionSelect.setItemLabelGenerator(t -> t.getLabel()
                + (t.getPriceDelta().signum() > 0 ? " (+$" + t.getPriceDelta().toPlainString() + ")" : ""));
        transmissionSelect.setWidthFull();
        transmissionSelect.setValue(configuration.getTransmission());
        transmissionSelect.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                configuration.setTransmission(event.getValue());
            }
        });

        Button back = new Button("Back", event -> getUI().ifPresent(ui -> ui.navigate(ModelVariantView.class)));
        Button next = new Button("Next: Color", event -> getUI().ifPresent(ui -> ui.navigate(ColorView.class)));
        next.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout nav = new HorizontalLayout(back, next);
        nav.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        nav.setWidthFull();
        nav.addClassNames(LumoUtility.Margin.Top.LARGE);

        content.add(heading, intro, engineComboBox, transmissionSelect, nav);
        add(content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        engineComboBox.setValue(configuration.getEngine());
        transmissionSelect.setValue(configuration.getTransmission());
    }
}
