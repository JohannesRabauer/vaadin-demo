package com.example.financetracker.ui;

import com.example.financetracker.finance.FinanceEntry;
import com.example.financetracker.finance.FinanceStorageService;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** View for browsing the full history of entries and adding or removing them. */
@Route("")
@PageTitle("History | Personal Finance Tracker")
public class HistoryView extends VerticalLayout {

    private final FinanceStorageService storageService;
    private final Grid<FinanceEntry> grid = new Grid<>(FinanceEntry.class, false);

    private final DatePicker dateField = new DatePicker("Date");
    private final TextField descriptionField = new TextField("Description");
    private final BigDecimalField amountField = new BigDecimalField("Amount");

    public HistoryView(FinanceStorageService storageService) {
        this.storageService = storageService;

        setSizeFull();
        add(new com.vaadin.flow.component.html.H2("History"));
        add(buildForm());
        add(buildGrid());
        refreshGrid();
    }

    private Component buildForm() {
        dateField.setValue(LocalDate.now());
        descriptionField.setPlaceholder("e.g. Groceries, Salary, Rent");
        amountField.setPlaceholder("Positive = income, negative = expense");
        amountField.setWidth("14em");

        Button addButton = new Button("Add entry", VaadinIcon.PLUS.create(), event -> addEntry());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout form = new HorizontalLayout(dateField, descriptionField, amountField, addButton);
        form.setAlignItems(FlexComponent.Alignment.END);
        form.setWidthFull();
        return form;
    }

    private Component buildGrid() {
        grid.addColumn(entry -> entry.getDate().format(DateTimeFormatter.ISO_LOCAL_DATE))
                .setHeader("Date").setSortable(true).setAutoWidth(true);
        grid.addColumn(FinanceEntry::getDescription).setHeader("Description").setAutoWidth(true);
        grid.addColumn(entry -> formatAmount(entry.getAmount()))
                .setHeader("Amount").setAutoWidth(true);
        grid.addComponentColumn(this::buildDeleteButton).setHeader("").setFlexGrow(0).setAutoWidth(true);
        grid.setSizeFull();
        grid.setAllRowsVisible(false);
        return grid;
    }

    private Button buildDeleteButton(FinanceEntry entry) {
        Button delete = new Button(VaadinIcon.TRASH.create(), event -> deleteEntry(entry));
        delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        return delete;
    }

    private void addEntry() {
        LocalDate date = dateField.getValue();
        String description = descriptionField.getValue();
        BigDecimal amount = amountField.getValue();

        if (date == null || description == null || description.isBlank() || amount == null) {
            Notification notification = Notification.show("Please fill in date, description and amount.");
            notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        storageService.add(date, description.trim(), amount);
        descriptionField.clear();
        amountField.clear();
        refreshGrid();
    }

    private void deleteEntry(FinanceEntry entry) {
        storageService.delete(entry.getId());
        refreshGrid();
    }

    private void refreshGrid() {
        grid.setItems(storageService.findAll());
    }

    private String formatAmount(BigDecimal amount) {
        return (amount.signum() >= 0 ? "+" : "") + amount.setScale(2, java.math.RoundingMode.HALF_UP);
    }
}
