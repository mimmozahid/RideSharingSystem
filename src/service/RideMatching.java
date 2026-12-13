package service;

import java.util.ArrayList;
import java.util.List;
import model.Bike;
import model.CNG;
import model.Car;
import model.Driver;
import model.Ride;
import model.RideRequest;
import model.Vehicle;

/**
 * Matches incoming ride requests with available drivers matching the requested vehicle type.
 */
public class RideMatching {
    private final List<Driver> availableDrivers;

    public RideMatching(List<Driver> availableDrivers) {
        this.availableDrivers = availableDrivers;
    }

    public List<Driver> getAvailableDriversForVehicle(String vehicleType) {
        List<Driver> matching = new ArrayList<>();
        if (availableDrivers == null || vehicleType == null) {
            return matching;
        }
        String normalized = vehicleType.trim().toLowerCase();
        for (Driver driver : availableDrivers) {
            if (driver.isAvailable() && driver.getVehicleType().equalsIgnoreCase(normalized)) {
                matching.add(driver);
            }
        }
        return matching;
    }

    public Ride findDriver(RideRequest rideRequest, String vehicleType, double distanceKm, Driver preferredDriver) {
        List<Driver> matchingDrivers = getAvailableDriversForVehicle(vehicleType);
        if (matchingDrivers.isEmpty()) {
            throw new IllegalStateException("No available drivers found for vehicle type: " + vehicleType);
        }

        Driver driver;
        if (preferredDriver != null) {
            if (!matchingDrivers.contains(preferredDriver)) {
                throw new IllegalStateException("Selected driver is not available for vehicle type: " + vehicleType);
            }
            driver = preferredDriver;
        } else {
            driver = matchingDrivers.get(0);
        }

        Vehicle vehicle = createVehicle(vehicleType);
        Ride ride = new Ride(
            rideRequest.getRider().getCurrentLocation(),
            rideRequest.getEndLocation(),
            vehicle,
            distanceKm
        );
        driver.acceptRide(ride);
        return ride;
    }

    private Vehicle createVehicle(String vehicleType) {
        String normalized = vehicleType.trim().toLowerCase();
        return switch (normalized) {
            case "car" -> new Car("car", "ABC456", 30);
            case "bike" -> new Bike("bike", "1234BH", 50);
            case "cng" -> new CNG("cng", "1BH", 20);
            default -> throw new IllegalArgumentException("Unsupported vehicle type: " + vehicleType);
        };
    }
}
