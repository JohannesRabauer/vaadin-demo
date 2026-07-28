package com.example.financetracker.ui;

import com.example.financetracker.domain.FinanceEntry;
import com.example.financetracker.service.FinanceService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.confirmdialog.ConfirmDialog;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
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
@PageTitle("History – Finance Tracker")
public class HistoryView extends VerticalLayout {

    private final FinanceService financeService;
    private final Grid<FinanceEntry> grid = new Grid<>(FinanceEntry.class, false);
    private final Span balanceLabel = new Span();

    public HistoryView(FinanceService financeService) {
        this.financeService = financeService;
        setSizeFull();
        setPadding(true);
        setSpacing(true);

        H2 heading = new H2("Transaction History");

        configureGrid();

        Button addButton = new Button("Add Entry", e -> openAddDialog());
        addButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        HorizontalLayout toolbar = new HorizontalLayout(addButton, balanceLabel);
        toolbar.setAlignItems(Alignment.CENTER);
        toolbar.setWidthFull();
        toolbar.setJustifyContentMode(JustifyContentMode.BETWEEN);

        add(heading, toolbar, grid);
        refresh();
    }

    private void configureGrid() {
        grid.addColumn(FinanceEntry::date).setHeader("Date").setSortable(true).setWidth("120px").setFlexGrow(0);
        grid.addColumn(FinanceEntry::description).setHeader("Description").setFlexGrow(1);
        grid.addComponentColumn(entry -> {
            Span span = new Span(formatAmount(entry.amount()));
            span.getStyle().set("font-weight", "600");
            if (entry.isIncome()) {
                span.getStyle().set("color", "var(--lumo-success-color)");
            } else {
                span.getStyle().set("color", "var(--lumo-error-color)");
            }
            return span;
        }).setHeader("Amount (€)").setWidth("130px").setFlexGrow(0);

        grid.addComponentColumn(entry -> {
            Button deleteBtn = new Button("Delete");
            deleteBtn.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL, ButtonVariant.LUMO_TERTIARY);
            deleteBtn.addClickListener(e -> confirmDelete(entry));
            return deleteBtn;
        }).setHeader("").setWidth("90px").setFlexGrow(0);

        grid.setSizeFull();
    }

    private void openAddDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Add Transaction");

        DatePicker datePicker = new DatePicker("Date");
        datePicker.setValue(LocalDate.now());
        datePicker.setRequired(true);
        datePicker.setWidthFull();

        TextField descField = new TextField("Description");
        descField.setRequired(true);
        descField.setWidthFull();

        BigDecimalField amountField = new BigDecimalField("Amount (€)");
        amountField.setHelperText("Use negative for expenses, positive for income");
        amountField.setRequired(true);
        amountField.setWidthFull();

        FormLayout form = new FormLayout(datePicker, descField, amountField);
        form.setResponsiveSteps(new FormLayout.ResponsiveStep("0", 1));

        Button saveBtn = new Button("Save", e -> {
            if (datePicker.isEmpty() || descField.isEmpty() || amountField.isEmpty()) {
                Notification.show("Please fill in all fields.", 3000, Notification.Position.MIDDLE);
                return;
            }
            String desc = descField.getValue().trim();
            if (desc.isBlank()) {
                Notification.show("Description cannot be empty.", 3000, Notification.Position.MIDDLE);
                return;
            }
            FinanceEntry entry = FinanceEntry.create(
                    datePicker.getValue(),
                    desc,
                    amountField.getValue()
            );
            financeService.add(entry);
            dialog.close();
            refresh();
            Notification n = Notification.show("Entry added.", 2000, Notification.Position.BOTTOM_END);
            n.addThemeVariants(NotificationVariant.LUMO_SUCCESS);
        });
        saveBtn.addThemeVariants(ButtonVariant.LUMO_PRIMARY);

        Button cancelBtn = new Button("Cancel", e -> dialog.close());
        dialog.add(form);
        dialog.getFooter().add(cancelBtn, saveBtn);
        dialog.open();
    }

    private void confirmDelete(FinanceEntry entry) {
        ConfirmDialog confirm = new ConfirmDialog();
        confirm.setHeader("Delete Entry");
        confirm.setText("Delete \"" + entry.description() + "\" on " + entry.date() + "?");
        confirm.setConfirmText("Delete");
        confirm.setConfirmButtonTheme("error primary");
        confirm.setCancelable(true);
        confirm.addConfirmListener(e -> {
            financeService.remove(entry.id());
            refresh();
            Notification n = Notification.show("Entry deleted.", 2000, Notification.Position.BOTTOM_END);
            n.addThemeVariants(NotificationVariant.LUMO_CONTRAST);
        });
        confirm.open();
    }

    private void refresh() {
        List<FinanceEntry> entries = financeService.findAll();
        grid.setItems(entries);
        BigDecimal balance = financeService.currentBalance();
        balanceLabel.setText("Current Balance: " + formatAmount(balance) + " €");
        balanceLabel.getStyle().set("font-size", "var(--lumo-font-size-l)")
                .set("font-weight", "700")
                .set("color", balance.compareTo(BigDecimal.ZERO) >= 0
                        ? "var(--lumo-success-color)"
                        : "var(--lumo-error-color)");
    }

    private String formatAmount(BigDecimal amount) {
        return String.format("%.2f", amount);
    }
}
