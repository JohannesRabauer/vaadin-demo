package com.example.financetracker.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class FinanceEntry {

    private String id;
    private LocalDate date;
    private String description;
    private BigDecimal amount;
    private EntryType type;

    public enum EntryType {
        INCOME, EXPENSE
    }

    public FinanceEntry() {
    }

    public FinanceEntry(LocalDate date, String description, BigDecimal amount, EntryType type) {
        this.id = UUID.randomUUID().toString();
        this.date = date;
        this.description = description;
        this.amount = amount;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public EntryType getType() {
        return type;
    }

    public void setType(EntryType type) {
        this.type = type;
    }

    /** Returns the signed value: positive for INCOME, negative for EXPENSE. */
    public BigDecimal getSignedAmount() {
        if (type == EntryType.EXPENSE) {
            return amount.negate();
        }
        return amount;
    }
}
