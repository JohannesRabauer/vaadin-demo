package com.example.financetracker.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Represents a single finance entry (income or expense).
 * Amount is positive for income and negative for expenses.
 */
public record FinanceEntry(
        String id,
        LocalDate date,
        String description,
        BigDecimal amount
) {
    public static FinanceEntry create(LocalDate date, String description, BigDecimal amount) {
        return new FinanceEntry(UUID.randomUUID().toString(), date, description, amount);
    }

    /** Returns true if this entry is an income (positive amount). */
    public boolean isIncome() {
        return amount.compareTo(BigDecimal.ZERO) >= 0;
    }
}
