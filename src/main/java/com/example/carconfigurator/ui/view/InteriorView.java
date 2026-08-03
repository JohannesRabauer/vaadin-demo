package com.example.carconfigurator.ui.view;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.example.carconfigurator.ui.CarConfiguration;
import com.example.carconfigurator.ui.MainLayout;
import com.example.carconfigurator.ui.WizardProgress;
import com.vaadin.flow.component.accordion.Accordion;
import com.vaadin.flow.component.accordion.AccordionPanel;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.theme.lumo.LumoUtility;

/**
 * Wizard step 5: choose upholstery material(s) and fine-tune interior sub-options
 * (seats, dashboard trim, door panels) via an accordion.
 */
@Route(value = "interior", layout = MainLayout.class)
@PageTitle("Interior | Car Configurator")
public class InteriorView extends VerticalLayout implements BeforeEnterObserver {

    private static final String[] UPHOLSTERY_OPTIONS = {
            "Cloth", "Leatherette", "Full Leather", "Alcantara"
    };

    private static final Map<String, String[]> SUB_OPTIONS = new LinkedHashMap<>();

    static {
        SUB_OPTIONS.put("Seats", new String[] { "Standard", "Sport bucket seats", "Heated & ventilated", "Massage function" });
        SUB_OPTIONS.put("Dashboard Trim", new String[] { "Piano black", "Brushed aluminum", "Wood grain", "Carbon fiber" });
        SUB_OPTIONS.put("Door Panels", new String[] { "Matching upholstery", "Contrast stitching", "Ambient lighting strip" });
    }

    private final CarConfiguration configuration;
    private final MultiSelectComboBox<String> upholsteryComboBox = new MultiSelectComboBox<>("Upholstery material(s)");

    public InteriorView(CarConfiguration configuration) {
        this.configuration = configuration;
        setSizeFull();
        setSpacing(false);
        setPadding(false);

        add(new WizardProgress(4));

        VerticalLayout content = new VerticalLayout();
        content.setMaxWidth("800px");
        content.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.Padding.LARGE);

        H2 heading = new H2("Interior");
        Paragraph intro = new Paragraph("Select your upholstery material and refine the interior details below.");

        upholsteryComboBox.setItems(UPHOLSTERY_OPTIONS);
        upholsteryComboBox.setWidthFull();
        upholsteryComboBox.setValue(new java.util.HashSet<>(configuration.getUpholsteryOptions()));
        upholsteryComboBox.addValueChangeListener(event -> {
            configuration.getUpholsteryOptions().clear();
            configuration.getUpholsteryOptions().addAll(event.getValue());
        });

        Accordion accordion = new Accordion();
        accordion.setWidthFull();
        for (Map.Entry<String, String[]> entry : SUB_OPTIONS.entrySet()) {
            RadioButtonGroup<String> radioGroup = new RadioButtonGroup<>();
            radioGroup.setItems(entry.getValue());
            configuration.getInteriorDetails().putIfAbsent(entry.getKey(), entry.getValue()[0]);
            radioGroup.setValue(configuration.getInteriorDetails().get(entry.getKey()));
            radioGroup.addValueChangeListener(event -> {
                if (event.getValue() != null) {
                    configuration.getInteriorDetails().put(entry.getKey(), event.getValue());
                }
            });

            AccordionPanel panel = accordion.add(entry.getKey(), radioGroup);
            panel.setOpened(false);
        }

        Button back = new Button("Back", event -> getUI().ifPresent(ui -> ui.navigate(EquipmentView.class)));
        Button next = new Button("Next: Summary", event -> getUI().ifPresent(ui -> ui.navigate(SummaryView.class)));
        next.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout nav = new HorizontalLayout(back, next);
        nav.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        nav.setWidthFull();
        nav.addClassNames(LumoUtility.Margin.Top.LARGE);

        content.add(heading, intro, upholsteryComboBox, accordion, nav);
        add(content);
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        Set<String> current = new java.util.HashSet<>(configuration.getUpholsteryOptions());
        upholsteryComboBox.setValue(current);
    }
}
