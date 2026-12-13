package model;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Represents a driver in the Ride Sharing System.
 */
public class Driver extends User {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(101);

    private String currentLocation;
    private final String vehicleType;
    private boolean available;

    public Driver(String name, String email, String nid, String currentLocation, String vehicleType) {
        super("D-" + NEXT_ID.getAndIncrement(), name, email, nid, 0.0);
        this.currentLocation = currentLocation;
        this.vehicleType = vehicleType != null ? vehicleType.trim().toLowerCase() : "car";
        this.available = true;
    }

    @Override
    public String displayProfile() {
        return "Driver ID: " + getId()
            + " | Name: " + getName()
            + " | Vehicle: " + vehicleType
            + " | Email: " + getEmail()
            + " | Location: " + currentLocation
            + " | Available: " + (available ? "Yes" : "On Ride")
            + String.format(" | Wallet: %.2f", getWallet());
    }

    public void acceptRide(Ride ride) {
        this.available = false;
        ride.startRide();
        ride.setDriver(this);
    }

    public void reachDestination(Ride ride) {
        if (ride == null) {
            throw new IllegalArgumentException("No active ride to complete.");
        }
        ride.endRide();
    }

    public String getCurrentLocation() {
        return currentLocation;
    }

    public void setCurrentLocation(String currentLocation) {
        this.currentLocation = currentLocation;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return getId() + " - " + getName() + " [" + vehicleType + "] (" + currentLocation + ")";
    }
}
