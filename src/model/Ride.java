package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;

/**
 * Represents a ride between a start location and an end location using a vehicle.
 */
public class Ride {
    private static final double DEFAULT_DISTANCE_KM = 10.0;
    private static final Map<String, Double> FARE_PER_KM = Map.of(
        "car", 30.0,
        "bike", 20.0,
        "cng", 15.0
    );
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String startLocation;
    private final String endLocation;
    private final Vehicle vehicle;
    private final double distanceKm;
    private final double estimatedFare;
    private Driver driver;
    private Rider rider;
    private LocalDateTime startTime;
    private LocalDateTime endTime;

    public Ride(String startLocation, String endLocation, Vehicle vehicle, double distanceKm) {
        this.startLocation = startLocation;
        this.endLocation = endLocation;
        this.vehicle = vehicle;
        this.distanceKm = distanceKm > 0 ? distanceKm : DEFAULT_DISTANCE_KM;
        this.estimatedFare = calculateFare(vehicle.getVehicleType(), this.distanceKm);
    }

    public static double calculateFare(String vehicleType, double distanceKm) {
        if (vehicleType == null) {
            return 0.0;
        }
        double rate = FARE_PER_KM.getOrDefault(vehicleType.toLowerCase(), 0.0);
        return distanceKm * rate;
    }

    public void startRide() {
        this.startTime = LocalDateTime.now();
    }

    public void endRide() {
        if (this.endTime != null) {
            throw new IllegalStateException("This ride has already been completed.");
        }
        this.endTime = LocalDateTime.now();
        if (this.rider != null) {
            this.rider.deductFromWallet(this.estimatedFare);
            this.rider.updateLocation(this.endLocation);
        }
        if (this.driver != null) {
            this.driver.addToWallet(this.estimatedFare);
            this.driver.setCurrentLocation(this.endLocation);
            this.driver.setAvailable(true);
        }
    }

    public boolean isCompleted() {
        return endTime != null;
    }

    public String getStartLocation() {
        return startLocation;
    }

    public String getEndLocation() {
        return endLocation;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }

    public Driver getDriver() {
        return driver;
    }

    public void setDriver(Driver driver) {
        this.driver = driver;
    }

    public Rider getRider() {
        return rider;
    }

    public void setRider(Rider rider) {
        this.rider = rider;
    }

    public String getFormattedStartTime() {
        return startTime != null ? startTime.format(TIME_FORMATTER) : "-";
    }

    public String getFormattedEndTime() {
        return endTime != null ? endTime.format(TIME_FORMATTER) : "Ongoing";
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getEstimatedFare() {
        return estimatedFare;
    }

    @Override
    public String toString() {
        return "Ride Details. Started from " + startLocation + " to " + endLocation;
    }
}
