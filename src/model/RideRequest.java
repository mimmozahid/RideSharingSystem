package model;

/**
 * Represents a ride request created by a rider for a destination.
 */
public class RideRequest {
    private final Rider rider;
    private final String endLocation;

    public RideRequest(Rider rider, String endLocation) {
        this.rider = rider;
        this.endLocation = endLocation;
    }

    public Rider getRider() {
        return rider;
    }

    public String getEndLocation() {
        return endLocation;
    }
}
