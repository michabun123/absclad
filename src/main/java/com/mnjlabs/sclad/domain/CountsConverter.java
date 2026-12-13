package com.mnjlabs.sclad.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Stores the per-load counts of a line as {@code "15,15,,12"} — an empty slot is a column not filled yet.
 * The number of columns is open-ended (config), so a fixed c1..cN schema would not fit.
 */
@Converter
public class CountsConverter implements AttributeConverter<List<Integer>, String> {

    @Override
    public String convertToDatabaseColumn(List<Integer> counts) {
        if (counts == null || counts.isEmpty()) {
            return null;
        }
        return counts.stream().map(c -> c == null ? "" : c.toString()).collect(Collectors.joining(","));
    }

    @Override
    public List<Integer> convertToEntityAttribute(String db) {
        if (db == null || db.isBlank()) {
            return new ArrayList<>();
        }
        return Arrays.stream(db.split(",", -1))
                .map(String::strip)
                .map(s -> s.isEmpty() ? null : Integer.valueOf(s))
                .collect(Collectors.toCollection(ArrayList::new));
    }
}
