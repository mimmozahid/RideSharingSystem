package model;

import java.util.concurrent.atomic.AtomicInteger;
import service.RideSharingService;

/**
 * Represents a rider in the Ride Sharing System.
 */
public class Rider extends User {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(101);

    private Ride currentRide;
    private String currentLocation;

    public Rider(String name, String email, String nid, String currentLocation, double initialAmount) {
        super("R-" + NEXT_ID.getAndIncrement(), name, email, nid, initialAmount);
        this.currentRide = null;
        this.currentLocation = currentLocation;
    }

    @Override
    public String displayProfile() {
        return "Rider ID: " + getId()
            + " | Name: " + getName()
            + " | Email: " + getEmail()
            + " | Location: " + currentLocation
            + String.format(" | Wallet: %.2f", getWallet());
    }

    public void loadCash(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0.");
        }
        addToWallet(amount);
    }

    public void updateLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public Ride requestRide(RideSharingService rideSharing, String destination, String vehicleType) {
        return rideSharing.requestRide(this, destination, vehicleType, 10.0);
    }

    public String showCurrentRide() {
        if (currentRide == null) {
            return "No ride found for rider " + getName() + ".";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Ride Details\n");
        sb.append("Rider: ").append(getId()).append(" - ").append(getName()).append("\n");
        sb.append("Driver: ").append(currentRide.getDriver() != null
            ? currentRide.getDriver().getId() + " - " + currentRide.getDriver().getName()
            : "Unassigned").append("\n");
        sb.append("Selected Vehicle: ").append(currentRide.getVehicle().getVehicleType())
          .append(" (").append(currentRide.getVehicle().getLicensePlate()).append(")\n");
        sb.append("Start Location: ").append(currentRide.getStartLocation()).append("\n");
        sb.append("End Location: ").append(currentRide.getEndLocation()).append("\n");
        sb.append("Distance: ").append(String.format("%.1f km", currentRide.getDistanceKm())).append("\n");
        sb.append("Total Cost: ").append(String.format("%.2f", currentRide.getEstimatedFare())).append("\n");
        sb.append("Status: ").append(currentRide.isCompleted() ? "Completed" : "Ongoing");
        return sb.toString();
    }

    public Ride getCurrentRide() {
        return currentRide;
    }

    public void setCurrentRide(Ride currentRide) {
        this.currentRide = currentRide;
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    @Override
    public String toString() {
        return getId() + " - " + getName() + " (" + currentLocation + ")";
    }
}
