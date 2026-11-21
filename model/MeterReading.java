package model;

import java.time.LocalDateTime;

public class MeterReading {
    private String meterId;
    private double extractionVolume;
    private LocalDateTime timestamp;

    public MeterReading(String meterId, double extractionVolume, LocalDateTime timestamp) {
        this.meterId = meterId;
        this.extractionVolume = extractionVolume;
        this.timestamp = timestamp;
    }

    public String getMeterId() {
        return meterId;
    }

    public double getExtractionVolume() {
        return extractionVolume;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}