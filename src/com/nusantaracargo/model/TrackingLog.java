package com.nusantaracargo.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TrackingLog {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LocalDateTime timestamp;
    private final String location;
    private final String description;

    public TrackingLog(String location, String description) {
        this.timestamp = LocalDateTime.now();
        this.location = (location != null && !location.trim().isEmpty()) ? location.trim() : "Pusat Sortir Utama";
        this.description = (description != null && !description.trim().isEmpty()) ? description.trim() : "Status diperbarui";
    }

    public TrackingLog(LocalDateTime timestamp, String location, String description) {
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
        this.location = (location != null && !location.trim().isEmpty()) ? location.trim() : "Pusat Sortir Utama";
        this.description = (description != null && !description.trim().isEmpty()) ? description.trim() : "Status diperbarui";
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    public String getLocation() {
        return location;
    }

    public String getDescription() {
        return description;
    }

    public String toLogSerialization() {
        return getFormattedTimestamp() + "~" + location.replace("~", "-") + "~" + description.replace("~", "-");
    }

    public static TrackingLog fromLogSerialization(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        String[] parts = raw.split("~");
        if (parts.length >= 3) {
            try {
                LocalDateTime ldt = LocalDateTime.parse(parts[0], FORMATTER);
                return new TrackingLog(ldt, parts[1], parts[2]);
            } catch (Exception e) {
                return new TrackingLog(LocalDateTime.now(), parts[1], parts[2]);
            }
        } else if (parts.length == 2) {
            return new TrackingLog(LocalDateTime.now(), parts[0], parts[1]);
        }
        return new TrackingLog(LocalDateTime.now(), "Lokasi Transit", raw);
    }

    public String toJson() {
        return "{\"timestamp\":\"" + escapeJson(getFormattedTimestamp()) + "\"," +
                "\"location\":\"" + escapeJson(location) + "\"," +
                "\"description\":\"" + escapeJson(description) + "\"}";
    }

    private static String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    @Override
    public String toString() {
        return String.format("[%s] @ %s - %s", getFormattedTimestamp(), location, description);
    }
}

