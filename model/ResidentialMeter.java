package model;

public class ResidentialMeter extends WaterMeter {
    public ResidentialMeter(String meterId, String zoneName) {
        super(meterId, zoneName, 25.0); // Baseline limit 25 kL
    }

    @Override
    public String getSectorType() {
        return "Residential Sector";
    }
}