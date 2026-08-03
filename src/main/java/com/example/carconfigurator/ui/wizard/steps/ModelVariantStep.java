package com.example.carconfigurator.ui.wizard.steps;

import com.example.carconfigurator.domain.CarModel;
import com.example.carconfigurator.domain.VariantTier;
import com.example.carconfigurator.repository.CarModelRepository;
import com.example.carconfigurator.service.CarConfigurationState;
import com.example.carconfigurator.ui.wizard.AbstractWizardStep;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.data.renderer.NumberRenderer;

import java.util.List;
import java.util.Locale;

/**
 * Step 1: choose the base car model and the trim/variant tier.
 */
public class ModelVariantStep extends AbstractWizardStep {

    private final List<CarModel> models;
    private final Grid<CarModel> modelGrid = new Grid<>(CarModel.class, false);
    private final RadioButtonGroup<VariantTier> variantGroup = new RadioButtonGroup<>();

    public ModelVariantStep(CarConfigurationState state, CarModelRepository modelRepository) {
        super(state);
        this.models = modelRepository.findAll();

        H3 heading = new H3("Choose your model");
        Paragraph info = new Paragraph("Select a base model and a trim level.");

        modelGrid.addColumn(CarModel::getName).setHeader("Model").setAutoWidth(true);
        modelGrid.addColumn(CarModel::getDescription).setHeader("Description").setFlexGrow(1);
        modelGrid.addColumn(new NumberRenderer<>(CarModel::getBasePrice, createPriceFormat()))
                .setHeader("Base price").setAutoWidth(true);
        modelGrid.setItems(models);
        modelGrid.setSelectionMode(Grid.SelectionMode.SINGLE);
        modelGrid.setHeight("220px");
        modelGrid.asSingleSelect().addValueChangeListener(e -> state.setModel(e.getValue()));

        variantGroup.setLabel("Variant tier");
        variantGroup.setItems(VariantTier.values());
        variantGroup.setItemLabelGenerator(VariantTier::getLabel);
        variantGroup.addValueChangeListener(e -> state.setVariant(e.getValue() != null ? e.getValue() : VariantTier.BASE));

        VerticalLayout content = new VerticalLayout(heading, info, modelGrid, variantGroup);
        content.setPadding(false);
        add(content);
    }

    private static java.text.NumberFormat createPriceFormat() {
        java.text.NumberFormat format = java.text.NumberFormat.getCurrencyInstance(Locale.US);
        format.setMaximumFractionDigits(0);
        return format;
    }

    @Override
    public String getStepTitle() {
        return "Model & Variant";
    }

    @Override
    public void onEnter() {
        if (state.getModel() == null && !models.isEmpty()) {
            state.setModel(models.get(0));
        }
        modelGrid.asSingleSelect().setValue(state.getModel());
        variantGroup.setValue(state.getVariant());
    }

    @Override
    public boolean isValid() {
        return state.getModel() != null;
    }

    @Override
    public String getValidationMessage() {
        return "Please select a car model to continue.";
    }
}
