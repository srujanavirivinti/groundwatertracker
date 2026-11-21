package model;

public class IndustrialMeter extends WaterMeter {
    public IndustrialMeter(String meterId, String zoneName) {
        super(meterId, zoneName, 100.0); // Baseline limit 100 kL
    }

    @Override
    public String getSectorType() {
        return "Industrial Sector";
    }
}