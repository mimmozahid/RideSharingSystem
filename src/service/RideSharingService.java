package service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import model.Driver;
import model.Ride;
import model.RideRequest;
import model.Rider;

/**
 * Core service managing riders, drivers, ride requests, and ride history.
 */
public class RideSharingService {
    private final String companyName;
    private final List<Rider> riders;
    private final List<Driver> drivers;
    private final List<Ride> rides;

    public RideSharingService(String companyName) {
        this.companyName = companyName;
        this.riders = new ArrayList<>();
        this.drivers = new ArrayList<>();
        this.rides = new ArrayList<>();
        seedInitialData();
    }

    private void seedInitialData() {
        riders.add(new Rider("Mozahid", "mzhd@gmail.com", "13455", "Ashulia", 5090.0));
        drivers.add(new Driver("Karim", "karim@gmail.com", "12344", "Savar", "car"));
        drivers.add(new Driver("Rahim", "rahim@gmail.com", "22345", "Dhanmondi", "bike"));
        drivers.add(new Driver("Jabbar", "jabbar@gmail.com", "32346", "Mirpur", "cng"));
    }

    public String getCompanyName() {
        return companyName;
    }

    public void addRider(Rider rider) {
        if (rider == null) {
            throw new IllegalArgumentException("Rider cannot be null.");
        }
        riders.add(rider);
    }

    public void addDriver(Driver driver) {
        if (driver == null) {
            throw new IllegalArgumentException("Driver cannot be null.");
        }
        drivers.add(driver);
    }

    public List<Rider> getRiders() {
        return Collections.unmodifiableList(riders);
    }

    public List<Rider> searchRiders(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getRiders();
        }
        String normalized = query.trim().toLowerCase();
        List<Rider> matches = new ArrayList<>();
        for (Rider rider : riders) {
            if (rider.getId().toLowerCase().contains(normalized)
                || rider.getName().toLowerCase().contains(normalized)) {
                matches.add(rider);
            }
        }
        return matches;
    }

    public List<Driver> getDrivers() {
        return Collections.unmodifiableList(drivers);
    }

    public List<Driver> getAvailableDriversByVehicleType(String vehicleType) {
        RideMatching matching = new RideMatching(drivers);
        return matching.getAvailableDriversForVehicle(vehicleType);
    }

    public List<Ride> getRides() {
        return Collections.unmodifiableList(rides);
    }

    public Ride requestRide(Rider rider, String destination, String vehicleType, double distanceKm) {
        return requestRide(rider, destination, vehicleType, distanceKm, null);
    }

    public Ride requestRide(Rider rider, String destination, String vehicleType, double distanceKm, Driver selectedDriver) {
        if (rider == null) {
            throw new IllegalArgumentException("Please select a rider.");
        }
        if (destination == null || destination.trim().isEmpty()) {
            throw new IllegalArgumentException("Destination cannot be empty.");
        }
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Distance must be greater than 0 km.");
        }
        if (rider.getCurrentRide() != null && !rider.getCurrentRide().isCompleted()) {
            throw new IllegalStateException("Rider already has an ongoing ride. Complete it first.");
        }
        if (drivers.isEmpty()) {
            throw new IllegalStateException("No drivers available in the system. Please add a driver.");
        }

        double estimatedFare = Ride.calculateFare(vehicleType, distanceKm);
        if (rider.getWallet() < estimatedFare) {
            throw new IllegalStateException(
                String.format("Insufficient wallet balance. Estimated fare: %.2f, Wallet: %.2f",
                    estimatedFare, rider.getWallet())
            );
        }

        RideRequest rideRequest = new RideRequest(rider, destination.trim());
        RideMatching rideMatching = new RideMatching(drivers);
        Ride ride = rideMatching.findDriver(rideRequest, vehicleType, distanceKm, selectedDriver);
        ride.setRider(rider);
        rider.setCurrentRide(ride);
        rides.add(ride);
        return ride;
    }

    public void completeRide(Rider rider) {
        if (rider == null) {
            throw new IllegalArgumentException("Please select a rider.");
        }
        Ride ride = rider.getCurrentRide();
        if (ride == null) {
            throw new IllegalStateException("Selected rider has no active ride.");
        }
        if (ride.isCompleted()) {
            throw new IllegalStateException("The current ride is already completed.");
        }
        if (ride.getDriver() == null) {
            throw new IllegalStateException("No driver assigned to this ride.");
        }
        ride.getDriver().reachDestination(ride);
    }

    public int getOngoingRideCount() {
        int count = 0;
        for (Ride ride : rides) {
            if (!ride.isCompleted()) {
                count++;
            }
        }
        return count;
    }

    @Override
    public String toString() {
        return "Company Name " + companyName
            + " with riders : " + riders.size()
            + " and Drivers : " + drivers.size();
    }
}
