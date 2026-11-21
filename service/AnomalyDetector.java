package service;

import model.MeterReading;
import java.util.List;

/**
 * Interface for anomaly detection algorithms (Polymorphism).
 */
public interface AnomalyDetector {
    boolean isAnomaly(MeterReading reading, List<MeterReading> historicalLogs);
}