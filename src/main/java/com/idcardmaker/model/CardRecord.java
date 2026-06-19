package com.idcardmaker.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

import java.util.Map;

public final class CardRecord {

    private final ObservableMap<String, String> fields = FXCollections.observableHashMap();

    public String getField(String fxId) {
        return fields.getOrDefault(fxId, "");
    }

    public void setField(String fxId, String value) {
        fields.put(fxId, value == null ? "" : value.trim());
    }

    public ObservableMap<String, String> getFields() {
        return fields;
    }

    public StringProperty fieldProperty(String fxId) {
        return new SimpleStringProperty(getField(fxId));
    }

    public String getIdValue() {
        String[] preferred = {"lblIdNumber", "idNumber", "employeeId", "ID", "id"};
        for (String key : preferred) {
            String value = getField(key);
            if (!value.isBlank()) return value;
        }
        return fields.values().stream().findFirst().orElse("");
    }

    public Map<String, String> asMap() {
        return Map.copyOf(fields);
    }
}
