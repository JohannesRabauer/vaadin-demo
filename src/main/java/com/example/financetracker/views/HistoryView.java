package com.example.financetracker.views;

import com.example.financetracker.model.FinanceEntry;
import com.example.financetracker.service.FinanceService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.BigDecimalField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouteAlias;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Route(value = "history", layout = MainLayout.class)
@RouteAlias(value = "", layout = MainLayout.class)
@PageTitle("Transaction History | Finance Tracker")
public class HistoryView extends VerticalLayout {

    private final FinanceService financeService;

    private final Grid<FinanceEntry> grid = new Grid<>(FinanceEntry.class, false);
    private final TextField descriptionField = new TextField("Description");
    private final BigDecimalField amountField = new BigDecimalField("Amount (€)");
    private final DatePicker datePicker = new DatePicker("Date");
    private final ComboBox<FinanceEntry.EntryType> typeCombo = new ComboBox<>("Type");

    public HistoryView(FinanceService financeService) {
        this.financeService = financeService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        add(new H2("Transaction History"));
        add(buildForm());
        add(buildGrid());
        refreshGrid();
    }

    private FormLayout buildForm() {
        descriptionField.setPlaceholder("e.g. Grocery shopping");
        descriptionField.setWidth("250px");

        amountField.setPlaceholder("0.00");
        amountField.setWidth("160px");

        datePicker.setValue(LocalDate.now());
        datePicker.setWidth("160px");

        typeCombo.setItems(FinanceEntry.EntryType.values());
        typeCombo.setValue(FinanceEntry.EntryType.EXPENSE);
        typeCombo.setItemLabelGenerator(t -> t == FinanceEntry.EntryType.INCOME ? "Income" : "Expense");
        typeCombo.setWidth("140px");

        Button addBtn = new Button("Add Entry", e -> addEntry());
        addBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        addBtn.getStyle().set("align-self", "flex-end");

        FormLayout form = new FormLayout(descriptionField, amountField, datePicker, typeCombo, addBtn);
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("600px", 5)
        );
        return form;
    }

    private Grid<FinanceEntry> buildGrid() {
        grid.addColumn(FinanceEntry::getDate).setHeader("Date").setAutoWidth(true).setSortable(true);
        grid.addColumn(FinanceEntry::getDescription).setHeader("Description").setFlexGrow(1);
        grid.addColumn(e -> e.getType() == FinanceEntry.EntryType.INCOME ? "Income" : "Expense")
                .setHeader("Type").setAutoWidth(true);
        grid.addComponentColumn(e -> {
            String text = String.format("%.2f €", e.getAmount());
            Span span = new Span(text);
            if (e.getType() == FinanceEntry.EntryType.INCOME) {
                span.getStyle().set("color", "var(--lumo-success-color)");
            } else {
                span.getStyle().set("color", "var(--lumo-error-color)");
            }
            return span;
        }).setHeader("Amount").setAutoWidth(true);
        grid.addComponentColumn(entry -> {
            Button deleteBtn = new Button("Delete");
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            deleteBtn.addClickListener(e -> confirmDelete(entry));
            return deleteBtn;
        }).setHeader("").setAutoWidth(true);

        grid.setSizeFull();
        return grid;
    }

    private void addEntry() {
        String desc = descriptionField.getValue().trim();
        BigDecimal amount = amountField.getValue();
        LocalDate date = datePicker.getValue();
        FinanceEntry.EntryType type = typeCombo.getValue();

        if (desc.isEmpty() || amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 || date == null || type == null) {
            Notification.show("Please fill in all fields with valid values.", 3000, Notification.Position.MIDDLE)
                    .addThemeVariants(NotificationVariant.LUMO_ERROR);
            return;
        }

        financeService.addEntry(new FinanceEntry(date, desc, amount, type));
        descriptionField.clear();
        amountField.clear();
        datePicker.setValue(LocalDate.now());
        typeCombo.setValue(FinanceEntry.EntryType.EXPENSE);
        refreshGrid();

        Notification.show("Entry added.", 2000, Notification.Position.BOTTOM_END)
                .addThemeVariants(NotificationVariant.LUMO_SUCCESS);
    }

    private void confirmDelete(FinanceEntry entry) {
        ConfirmDialog dialog = new ConfirmDialog();
        dialog.setHeader("Delete entry?");
        dialog.setText("Delete \"" + entry.getDescription() + "\" on " + entry.getDate() + "?");
        dialog.setCancelable(true);
        dialog.setConfirmText("Delete");
        dialog.setConfirmButtonTheme("error primary");
        dialog.addConfirmListener(e -> {
            financeService.removeEntry(entry.getId());
            refreshGrid();
            Notification.show("Entry deleted.", 2000, Notification.Position.BOTTOM_END);
        });
        dialog.open();
    }

    private void refreshGrid() {
        List<FinanceEntry> entries = financeService.getEntries();
        grid.setItems(entries);
    }
}
