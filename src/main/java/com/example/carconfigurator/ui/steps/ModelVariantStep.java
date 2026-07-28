package com.example.carconfigurator.ui.steps;

import com.example.carconfigurator.domain.CarModel;
import com.example.carconfigurator.service.CarConfiguratorService;
import com.example.carconfigurator.ui.ConfiguratorState;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.radiobutton.RadioGroupVariant;

import java.util.List;

public class ModelVariantStep extends VerticalLayout {

    private final ConfiguratorState state;
    private final Grid<CarModel> modelGrid;
    private final RadioButtonGroup<String> variantGroup;

    public ModelVariantStep(CarConfiguratorService service, ConfiguratorState state) {
        this.state = state;
        setSizeFull();
        setPadding(false);
        setSpacing(true);

        add(new H3("Step 1 — Choose Your Model & Variant"));
        add(new Paragraph("Select a base model from the list, then pick your trim level."));

        // --- Model Grid ---
        List<CarModel> models = service.getAllModels();
        modelGrid = new Grid<>(CarModel.class, false);
        modelGrid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_WRAP_CELL_CONTENT);
        modelGrid.setHeight("220px");

        modelGrid.addColumn(CarModel::getName).setHeader("Model").setAutoWidth(true);
        modelGrid.addColumn(CarModel::getCategory).setHeader("Category").setAutoWidth(true);
        modelGrid.addColumn(m -> String.format("€%,.0f", m.getBasePrice()))
                .setHeader("Base Price").setAutoWidth(true);
        modelGrid.addColumn(CarModel::getDescription).setHeader("Description").setFlexGrow(1);

        modelGrid.setItems(models);
        modelGrid.setSelectionMode(Grid.SelectionMode.SINGLE);

        // Pre-select saved state
        if (state.getCarModel() != null) {
            modelGrid.select(state.getCarModel());
        } else if (!models.isEmpty()) {
            modelGrid.select(models.get(0));
            state.setCarModel(models.get(0));
        }

        modelGrid.addSelectionListener(e -> e.getFirstSelectedItem().ifPresent(state::setCarModel));

        // --- Variant Radio Group ---
        variantGroup = new RadioButtonGroup<>();
        variantGroup.addThemeVariants(RadioGroupVariant.LUMO_VERTICAL);
        variantGroup.setLabel("Trim Level");
        variantGroup.setItems("Base", "Sport", "Luxury");
        variantGroup.setValue(state.getVariant());

        variantGroup.setItemLabelGenerator(variant -> switch (variant) {
            case "Base"   -> "Base — Standard features included";
            case "Sport"  -> "Sport — +€5,000 · Sport suspension, carbon trim";
            case "Luxury" -> "Luxury — +€12,000 · Full premium package";
            default       -> variant;
        });

        variantGroup.addValueChangeListener(e -> state.setVariant(e.getValue()));

        HorizontalLayout content = new HorizontalLayout(variantGroup);
        content.setWidthFull();

        addAndExpand(modelGrid);
        add(content);
    }

    public boolean isValid() {
        if (state.getCarModel() == null) {
            return false;
        }
        return true;
    }
}
