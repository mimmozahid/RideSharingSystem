package model;

/**
 * Abstract base class representing a vehicle available for rides.
 */
public abstract class Vehicle {
    private final String vehicleType;
    private final String licensePlate;
    private final double rate;

    protected Vehicle(String vehicleType, String licensePlate, double rate) {
        this.vehicleType = vehicleType;
        this.licensePlate = licensePlate;
        this.rate = rate;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public double getRate() {
        return rate;
    }

    @Override
    public String toString() {
        return vehicleType.toUpperCase() + " (" + licensePlate + ")";
    }
}
