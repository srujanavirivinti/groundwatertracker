package model;

/**
 * Abstract Base Class representing Encapsulation and Abstraction.
 */
public abstract class WaterMeter {
    private String meterId;
    private String zoneName;
    private double baselineLimit;

    public WaterMeter(String meterId, String zoneName, double baselineLimit) {
        this.meterId = meterId;
        this.zoneName = zoneName;
        this.baselineLimit = baselineLimit;
    }

    public String getMeterId() {
        return meterId;
    }

    public String getZoneName() {
        return zoneName;
    }

    public double getBaselineLimit() {
        return baselineLimit;
    }

    // Abstract method to be overridden by subclasses (Polymorphism)
    public abstract String getSectorType();
}