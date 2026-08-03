package com.example.financetracker.finance;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Stores finance entries in a simple, human-readable text file on disk.
 * Each line has the format: id;date;description;amount
 */
@Service
public class FinanceStorageService {

    private static final String DELIMITER = ";";

    private final Path dataFile;

    public FinanceStorageService(@Value("${finance.data.file:finance-data.csv}") String dataFilePath) {
        this.dataFile = Path.of(dataFilePath);
    }

    @PostConstruct
    void init() {
        try {
            if (dataFile.getParent() != null) {
                Files.createDirectories(dataFile.getParent());
            }
            if (!Files.exists(dataFile)) {
                Files.createFile(dataFile);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not initialize finance data file: " + dataFile, e);
        }
    }

    /** Returns all entries sorted by date (oldest first). */
    public synchronized List<FinanceEntry> findAll() {
        try {
            List<String> lines = Files.readAllLines(dataFile, StandardCharsets.UTF_8);
            List<FinanceEntry> entries = new ArrayList<>();
            for (String line : lines) {
                if (line.isBlank()) {
                    continue;
                }
                FinanceEntry entry = parseLine(line);
                if (entry != null) {
                    entries.add(entry);
                }
            }
            entries.sort(Comparator.comparing(FinanceEntry::getDate));
            return entries;
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read finance data file: " + dataFile, e);
        }
    }

    /** Adds a new entry and persists it to the file. */
    public synchronized void add(LocalDate date, String description, BigDecimal amount) {
        List<FinanceEntry> entries = findAll();
        entries.add(new FinanceEntry(java.util.UUID.randomUUID().toString(), date, description, amount));
        writeAll(entries);
    }

    /** Removes an entry by id and persists the change. */
    public synchronized void delete(String id) {
        List<FinanceEntry> entries = findAll().stream()
                .filter(e -> !e.getId().equals(id))
                .collect(Collectors.toList());
        writeAll(entries);
    }

    private void writeAll(List<FinanceEntry> entries) {
        entries.sort(Comparator.comparing(FinanceEntry::getDate));
        List<String> lines = entries.stream().map(this::toLine).collect(Collectors.toList());
        try {
            Files.write(dataFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write finance data file: " + dataFile, e);
        }
    }

    private String toLine(FinanceEntry entry) {
        String safeDescription = entry.getDescription() == null ? ""
                : entry.getDescription().replace(DELIMITER, ",").replace("\n", " ");
        return String.join(DELIMITER,
                entry.getId(),
                entry.getDate().toString(),
                safeDescription,
                entry.getAmount().toPlainString());
    }

    private FinanceEntry parseLine(String line) {
        String[] parts = line.split(DELIMITER, -1);
        if (parts.length < 4) {
            return null;
        }
        try {
            String id = parts[0];
            LocalDate date = LocalDate.parse(parts[1]);
            String description = parts[2];
            BigDecimal amount = new BigDecimal(parts[3]);
            return new FinanceEntry(id, date, description, amount);
        } catch (RuntimeException e) {
            // Skip malformed lines instead of failing the whole app.
            return null;
        }
    }
}
