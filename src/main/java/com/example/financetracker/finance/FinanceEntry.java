package com.example.financetracker.finance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * A single finance transaction. A positive {@code amount} represents money received (income),
 * a negative {@code amount} represents money spent (expense).
 */
public class FinanceEntry {

    private String id;
    private LocalDate date;
    private String description;
    private BigDecimal amount;

    public FinanceEntry() {
        this(UUID.randomUUID().toString(), LocalDate.now(), "", BigDecimal.ZERO);
    }

    public FinanceEntry(String id, LocalDate date, String description, BigDecimal amount) {
        this.id = id;
        this.date = date;
        this.description = description;
        this.amount = amount;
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
}
