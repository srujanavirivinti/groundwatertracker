import model.*;
import service.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" Community Groundwater Tracker & Anomaly Auditor  ");
        System.out.println("==================================================\n");

        // 1. Demonstrate Inheritance & Encapsulation
        WaterMeter resMeter = new ResidentialMeter("MTR-RES-01", "North Residential Block");
        WaterMeter indMeter = new IndustrialMeter("MTR-IND-05", "East Industrial Corridor");

        System.out.println("Meter Registered: " + resMeter.getMeterId() + " | Type: " + resMeter.getSectorType());
        System.out.println("Meter Registered: " + indMeter.getMeterId() + " | Type: " + indMeter.getSectorType());
        System.out.println("--------------------------------------------------\n");

        // 2. Populate Historical Sensor Logs
        List<MeterReading> historicalLogs = new ArrayList<>();
        historicalLogs.add(new MeterReading("MTR-RES-01", 20.5, LocalDateTime.now().minusDays(5)));
        historicalLogs.add(new MeterReading("MTR-RES-01", 22.0, LocalDateTime.now().minusDays(4)));
        historicalLogs.add(new MeterReading("MTR-RES-01", 21.8, LocalDateTime.now().minusDays(3)));
        historicalLogs.add(new MeterReading("MTR-RES-01", 23.1, LocalDateTime.now().minusDays(2)));
        historicalLogs.add(new MeterReading("MTR-RES-01", 19.9, LocalDateTime.now().minusDays(1)));

        // 3. Test New Readings through 3-Sigma Anomaly Pipeline
        AnomalyDetector detector = new ThreeSigmaDetector();

        MeterReading normalReading = new MeterReading("MTR-RES-01", 24.0, LocalDateTime.now());
        MeterReading spikeReading = new MeterReading("MTR-RES-01", 95.0, LocalDateTime.now());

        System.out.println("Evaluating Normal Reading (24.0 kL)...");
        boolean isNormalAnomaly = detector.isAnomaly(normalReading, historicalLogs);
        System.out.println("Is Anomaly (3-Sigma Breach): " + isNormalAnomaly);

        System.out.println("\nEvaluating Over-Extraction Spike Reading (95.0 kL)...");
        boolean isSpikeAnomaly = detector.isAnomaly(spikeReading, historicalLogs);
        System.out.println("Is Anomaly (3-Sigma Breach): " + isSpikeAnomaly);

        if (isSpikeAnomaly) {
            System.out.println("\n[ALERT LOG TRIGGERED]: Anomaly detected! Inserting alert entry into Alert_Log table.");
        }
    }
}