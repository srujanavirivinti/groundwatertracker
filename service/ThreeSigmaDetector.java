package service;

import model.MeterReading;
import java.util.List;

/**
 * Implementation of 3-Sigma ($3\sigma$) Outlier Detection using Java Streams.
 */
public class ThreeSigmaDetector implements AnomalyDetector {

    @Override
    public boolean isAnomaly(MeterReading reading, List<MeterReading> historicalLogs) {
        if (historicalLogs.isEmpty()) {
            return false;
        }

        // 1. Calculate Mean (\mu) using Java Streams
        double mean = historicalLogs.stream()
                .mapToDouble(MeterReading::getExtractionVolume)
                .average()
                .orElse(0.0);

        // 2. Calculate Variance using Java Streams
        double variance = historicalLogs.stream()
                .mapToDouble(r -> Math.pow(r.getExtractionVolume() - mean, 2))
                .average()
                .orElse(0.0);

        // 3. Calculate Standard Deviation (\sigma)
        double stdDev = Math.sqrt(variance);

        // Avoid division by zero when standard deviation is very small
        if (stdDev == 0) {
            return reading.getExtractionVolume() > (mean * 1.5);
        }

        // 4. Check if reading exceeds mean + 3 * \sigma
        double upperThreshold = mean + (3 * stdDev);
        return reading.getExtractionVolume() > upperThreshold;
    }
}