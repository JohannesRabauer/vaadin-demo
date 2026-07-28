package com.example.financetracker.service;

import com.example.financetracker.model.FinanceEntry;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class FinanceService {

    @Value("${finance.storage.file:finance-data.json}")
    private String storageFile;

    private final ObjectMapper objectMapper;
    private List<FinanceEntry> entries = new ArrayList<>();

    public FinanceService() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @PostConstruct
    public void load() {
        File file = new File(storageFile);
        if (file.exists()) {
            try {
                entries = objectMapper.readValue(file, new TypeReference<List<FinanceEntry>>() {});
            } catch (IOException e) {
                entries = new ArrayList<>();
            }
        }
    }

    private void save() {
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(storageFile), entries);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save finance data", e);
        }
    }

    public List<FinanceEntry> getEntries() {
        List<FinanceEntry> sorted = new ArrayList<>(entries);
        sorted.sort(Comparator.comparing(FinanceEntry::getDate));
        return sorted;
    }

    public void addEntry(FinanceEntry entry) {
        entries.add(entry);
        save();
    }

    public void removeEntry(String id) {
        entries.removeIf(e -> e.getId().equals(id));
        save();
    }
}
