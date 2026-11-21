package model;

public class AgriculturalMeter extends WaterMeter {
    public AgriculturalMeter(String meterId, String zoneName) {
        super(meterId, zoneName, 60.0); // Baseline limit 60 kL
    }

    @Override
    public String getSectorType() {
        return "Agricultural Sector";
    }
}