package com.example.financetracker.finance;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/**
 * Persists {@link FinanceEntry} records to a simple CSV file on disk. This keeps the application
 * dependency-free (no database required) while still surviving restarts.
 */
@Service
public class FinanceStorageService {

    private static final String HEADER = "id;date;description;amount";

    private final Path storageFile;
    private final ReentrantLock lock = new ReentrantLock();

    public FinanceStorageService(@Value("${finance.storage.file:finance-data.csv}") String storageFileName) {
        this.storageFile = Path.of(storageFileName).toAbsolutePath();
        initializeFileIfMissing();
    }

    private void initializeFileIfMissing() {
        try {
            if (!Files.exists(storageFile)) {
                Files.writeString(storageFile, HEADER + System.lineSeparator(), StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize finance storage file at " + storageFile, e);
        }
    }

    public List<FinanceEntry> findAll() {
        lock.lock();
        try {
            List<String> lines = Files.readAllLines(storageFile, StandardCharsets.UTF_8);
            List<FinanceEntry> entries = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                entries.add(parseLine(line));
            }
            entries.sort(Comparator.comparing(FinanceEntry::getDate));
            return entries;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read finance storage file at " + storageFile, e);
        } finally {
            lock.unlock();
        }
    }

    public FinanceEntry save(FinanceEntry entry) {
        lock.lock();
        try {
            List<FinanceEntry> all = findAllUnsorted();
            all.removeIf(e -> e.getId().equals(entry.getId()));
            all.add(entry);
            writeAll(all);
            return entry;
        } finally {
            lock.unlock();
        }
    }

    public void delete(String id) {
        lock.lock();
        try {
            List<FinanceEntry> all = findAllUnsorted();
            all.removeIf(e -> e.getId().equals(id));
            writeAll(all);
        } finally {
            lock.unlock();
        }
    }

    private List<FinanceEntry> findAllUnsorted() {
        try {
            List<String> lines = Files.readAllLines(storageFile, StandardCharsets.UTF_8);
            List<FinanceEntry> entries = new ArrayList<>();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                entries.add(parseLine(line));
            }
            return entries;
        } catch (IOException e) {
            throw new IllegalStateException("Could not read finance storage file at " + storageFile, e);
        }
    }

    private void writeAll(List<FinanceEntry> entries) {
        try {
            List<String> lines = new ArrayList<>();
            lines.add(HEADER);
            entries.stream().sorted(Comparator.comparing(FinanceEntry::getDate)).forEach(e -> lines.add(toLine(e)));
            Files.write(storageFile, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalStateException("Could not write finance storage file at " + storageFile, e);
        }
    }

    private String toLine(FinanceEntry entry) {
        return String.join(
                ";",
                entry.getId(),
                entry.getDate().toString(),
                escape(entry.getDescription()),
                entry.getAmount().toPlainString());
    }

    private FinanceEntry parseLine(String line) {
        String[] parts = line.split(";", -1);
        String id = parts[0];
        LocalDate date = LocalDate.parse(parts[1]);
        String description = unescape(parts[2]);
        BigDecimal amount = new BigDecimal(parts[3]);
        return new FinanceEntry(id, date, description, amount);
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace(";", "\\;").replace("\n", " ").replace("\r", " ");
    }

    private String unescape(String value) {
        StringBuilder result = new StringBuilder();
        boolean escaping = false;
        for (char c : value.toCharArray()) {
            if (escaping) {
                result.append(c);
                escaping = false;
            } else if (c == '\\') {
                escaping = true;
            } else {
                result.append(c);
            }
        }
        return result.toString();
    }
}
