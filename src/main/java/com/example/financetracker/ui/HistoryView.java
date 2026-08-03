package com.example.financetracker.ui;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.example.financetracker.finance.FinanceEntry;
import com.example.financetracker.finance.FinanceStorageService;
import com.vaadin.flow.component.Key;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

/**
 * Shows the full history of finance entries and allows adding or removing entries.
 */
@Route(value = "", layout = MainLayout.class)
@PageTitle("History | Personal Finance Tracker")
public class HistoryView extends VerticalLayout {

    private final FinanceStorageService storageService;
    private final Grid<FinanceEntry> grid = new Grid<>();

    private final DatePicker dateField = new DatePicker("Date");
    private final TextField descriptionField = new TextField("Description");
    private final NumberField amountField = new NumberField("Amount");
    private final ComboBox<String> typeField = new ComboBox<>("Type");

    public HistoryView(FinanceStorageService storageService) {
        this.storageService = storageService;

        setSizeFull();
        add(buildForm());
        add(buildGrid());

        refreshGrid();
    }

    private HorizontalLayout buildForm() {
        dateField.setValue(LocalDate.now());
        descriptionField.setPlaceholder("e.g. Groceries, Salary...");
        amountField.setPlaceholder("0.00");
        amountField.setMin(0);
        amountField.setStep(0.01);

        typeField.setItems("Income", "Expense");
        typeField.setValue("Expense");
        typeField.setAllowCustomValue(false);

        Button addButton = new Button("Add entry", VaadinIcon.PLUS.create());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addButton.addClickListener(e -> addEntry());
        addButton.addClickShortcut(Key.ENTER);

        HorizontalLayout form = new HorizontalLayout(dateField, descriptionField, amountField, typeField, addButton);
        form.setDefaultVerticalComponentAlignment(FlexComponent.Alignment.END);
        form.setWidthFull();
        return form;
    }

    private Grid<FinanceEntry> buildGrid() {
        grid.addThemeVariants(GridVariant.LUMO_ROW_STRIPES, GridVariant.LUMO_COMPACT);
        grid.setSizeFull();

        grid.addColumn(FinanceEntry::getDate).setHeader("Date").setAutoWidth(true).setSortable(true);
        grid.addColumn(FinanceEntry::getDescription).setHeader("Description").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::createAmountBadge)).setHeader("Amount").setAutoWidth(true);
        grid.addColumn(new ComponentRenderer<>(this::createDeleteButton)).setHeader("").setAutoWidth(true)
                .setFlexGrow(0);

        return grid;
    }

    private Span createAmountBadge(FinanceEntry entry) {
        boolean income = entry.getAmount().signum() >= 0;
        Span span = new Span((income ? "+" : "") + entry.getAmount().toPlainString() + " €");
        span.getStyle().set("color", income ? "var(--lumo-success-text-color)" : "var(--lumo-error-text-color)");
        span.getStyle().set("font-weight", "600");
        return span;
    }

    private Button createDeleteButton(FinanceEntry entry) {
        Button deleteButton = new Button(VaadinIcon.TRASH.create());
        deleteButton.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_TERTIARY_INLINE);
        deleteButton.addClickListener(e -> confirmAndDelete(entry));
        return deleteButton;
    }

    private void confirmAndDelete(FinanceEntry entry) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete entry?");
        dialog.setText("Do you want to delete \"" + entry.getDescription() + "\"? This cannot be undone.");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            storageService.delete(entry.getId());
            refreshGrid();
            showNotification("Entry deleted", false);
        });
        dialog.open();
    }

    private void addEntry() {
        LocalDate date = dateField.getValue();
        String description = descriptionField.getValue();
        Double amountValue = amountField.getValue();

        if (date == null || description == null || description.isBlank() || amountValue == null || amountValue <= 0) {
            showNotification("Please fill in date, description and a positive amount", true);
            return;
        }

        BigDecimal signedAmount = BigDecimal.valueOf(amountValue);
        if ("Expense".equals(typeField.getValue())) {
            signedAmount = signedAmount.negate();
        }

        storageService.save(new FinanceEntry(java.util.UUID.randomUUID().toString(), date, description.trim(), signedAmount));
        refreshGrid();

        descriptionField.clear();
        amountField.clear();
        showNotification("Entry added", false);
    }

    private void refreshGrid() {
        List<FinanceEntry> entries = storageService.findAll();
        entries.sort((a, b) -> b.getDate().compareTo(a.getDate()));
        grid.setItems(entries);
    }

    private void showNotification(String message, boolean error) {
        Notification notification = Notification.show(message, 3000, Notification.Position.BOTTOM_START);
        notification.addThemeVariants(error ? NotificationVariant.LUMO_ERROR : NotificationVariant.LUMO_SUCCESS);
    }
}
