package com.example.financetracker.service;

import com.example.financetracker.domain.FinanceEntry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Stores finance entries in a simple CSV file.
 * Format: id,date,description,amount
 */
@Service
public class FinanceService {

    private static final String DELIMITER = ",";
    private static final String HEADER = "id,date,description,amount";

    private final Path storagePath;

    public FinanceService(@Value("${finance.storage-file:finance-data.csv}") String storageFile) {
        this.storagePath = Paths.get(storageFile);
        initFile();
    }

    private void initFile() {
        if (!Files.exists(storagePath)) {
            try {
                Files.createDirectories(storagePath.getParent() == null ? Paths.get(".") : storagePath.getParent());
                Files.writeString(storagePath, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                throw new UncheckedIOException("Cannot initialise storage file", e);
            }
        }
    }

    public List<FinanceEntry> findAll() {
        try {
            return Files.lines(storagePath, StandardCharsets.UTF_8)
                    .skip(1) // skip header
                    .filter(line -> !line.isBlank())
                    .map(this::parseLine)
                    .filter(Objects::nonNull)
                    .sorted(Comparator.comparing(FinanceEntry::date))
                    .collect(Collectors.toCollection(ArrayList::new));
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read storage file", e);
        }
    }

    public void add(FinanceEntry entry) {
        String line = escape(entry.id()) + DELIMITER
                + entry.date() + DELIMITER
                + escape(entry.description()) + DELIMITER
                + entry.amount();
        try {
            Files.writeString(storagePath, line + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot write to storage file", e);
        }
    }

    public void remove(String id) {
        try {
            List<String> lines = Files.readAllLines(storagePath, StandardCharsets.UTF_8);
            List<String> filtered = lines.stream()
                    .filter(l -> l.equals(HEADER) || !l.startsWith(id + DELIMITER))
                    .collect(Collectors.toList());
            Files.write(storagePath, filtered, StandardCharsets.UTF_8,
                    StandardOpenOption.TRUNCATE_EXISTING);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot remove entry from storage file", e);
        }
    }

    /** Computes running balance: chronological list of (date, cumulativeAmount). */
    public List<BalancePoint> getBalanceHistory() {
        List<FinanceEntry> entries = findAll();
        List<BalancePoint> result = new ArrayList<>();
        BigDecimal running = BigDecimal.ZERO;
        for (FinanceEntry entry : entries) {
            running = running.add(entry.amount());
            result.add(new BalancePoint(entry.date(), running));
        }
        return result;
    }

    public BigDecimal currentBalance() {
        return findAll().stream()
                .map(FinanceEntry::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // ---- helpers ----

    private FinanceEntry parseLine(String line) {
        // Simple split — descriptions must not contain commas (they are escaped)
        // id,date,description,amount
        int first = line.indexOf(DELIMITER);
        if (first < 0) return null;
        int second = line.indexOf(DELIMITER, first + 1);
        if (second < 0) return null;
        int third = line.lastIndexOf(DELIMITER);
        if (third <= second) return null;

        String id = unescape(line.substring(0, first));
        LocalDate date = LocalDate.parse(line.substring(first + 1, second));
        String description = unescape(line.substring(second + 1, third));
        BigDecimal amount = new BigDecimal(line.substring(third + 1));
        return new FinanceEntry(id, date, description, amount);
    }

    /** Simple quoting: replace comma in text with &#44; */
    private String escape(String s) {
        return s == null ? "" : s.replace(",", "&#44;");
    }

    private String unescape(String s) {
        return s == null ? "" : s.replace("&#44;", ",");
    }

    public record BalancePoint(LocalDate date, BigDecimal balance) {}
}
