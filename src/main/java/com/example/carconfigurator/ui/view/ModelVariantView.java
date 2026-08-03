package com.example.carconfigurator.ui.view;

import java.util.List;

import com.example.carconfigurator.entity.CarModel;
import com.example.carconfigurator.entity.VariantTier;
import com.example.carconfigurator.repository.CarModelRepository;
import com.example.carconfigurator.ui.CarConfiguration;
import com.example.carconfigurator.ui.MainLayout;
import com.example.carconfigurator.ui.WizardProgress;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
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
 * Wizard step 1: choose the base car model and the variant/trim tier.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("Model & Variant | Car Configurator")
public class ModelVariantView extends VerticalLayout implements BeforeEnterObserver {

    private final CarConfiguration configuration;
    private final Grid<CarModel> modelGrid = new Grid<>(CarModel.class, false);
    private final RadioButtonGroup<VariantTier> variantGroup = new RadioButtonGroup<>();

    public ModelVariantView(CarConfiguration configuration, CarModelRepository carModelRepository) {
        this.configuration = configuration;
        setSizeFull();
        setSpacing(false);
        setPadding(false);

        add(new WizardProgress(0));

        VerticalLayout content = new VerticalLayout();
        content.setMaxWidth("900px");
        content.addClassNames(LumoUtility.Margin.Horizontal.AUTO, LumoUtility.Padding.LARGE);

        H2 heading = new H2("Choose your model");
        Paragraph intro = new Paragraph("Start by picking the base model and trim tier for your new car.");

        List<CarModel> models = carModelRepository.findAll();

        modelGrid.addColumn(CarModel::getName).setHeader("Model").setAutoWidth(true);
        modelGrid.addColumn(CarModel::getCategory).setHeader("Category").setAutoWidth(true);
        modelGrid.addColumn(CarModel::getDescription).setHeader("Description").setFlexGrow(1);
        modelGrid.addColumn(carModel -> "$" + carModel.getBasePrice().toPlainString()).setHeader("Base Price")
                .setAutoWidth(true);
        modelGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_NO_BORDER);
        modelGrid.setItems(models);
        modelGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
        modelGrid.setHeight("260px");
        modelGrid.setWidthFull();
        modelGrid.addSelectionListener(event -> event.getFirstSelectedItem().ifPresent(configuration::setModel));

        H2 variantHeading = new H2("Choose your trim");
        variantHeading.addClassNames(LumoUtility.Margin.Top.LARGE);

        variantGroup.setItems(VariantTier.values());
        variantGroup.setItemLabelGenerator(VariantTier::getLabel);
        variantGroup.setValue(configuration.getVariant());
        variantGroup.addValueChangeListener(event -> {
            if (event.getValue() != null) {
                configuration.setVariant(event.getValue());
            }
        });

        Button next = new Button("Next: Engine & Transmission", event -> goNext());
        next.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        next.addClickShortcut(Key.ENTER);

        HorizontalLayout nav = new HorizontalLayout(next);
        nav.setJustifyContentMode(FlexComponent.JustifyContentMode.END);
        nav.setWidthFull();
        nav.addClassNames(LumoUtility.Margin.Top.LARGE);

        content.add(heading, intro, modelGrid, variantHeading, variantGroup, nav);
        add(content);
    }

    private void goNext() {
        if (!configuration.isModelSelected()) {
            Notification notification = Notification.show("Please select a car model to continue.", 3000,
                    Notification.Position.MIDDLE);
            notification.addThemeVariants(NotificationVariant.LUMO_WARNING);
            return;
        }
        getUI().ifPresent(ui -> ui.navigate(EngineTransmissionView.class));
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        if (configuration.getModel() != null) {
            modelGrid.select(configuration.getModel());
        }
    }
}
