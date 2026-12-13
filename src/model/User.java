package model;

/**
 * Abstract base class representing a user in the Ride Sharing System.
 */
public abstract class User {
    private final String id;
    private final String name;
    private final String email;
    private final String nid;
    private double wallet;

    protected User(String id, String name, String email, String nid, double initialWallet) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.nid = nid;
        this.wallet = initialWallet;
    }

    public abstract String displayProfile();

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getNid() {
        return nid;
    }

    public double getWallet() {
        return wallet;
    }

    public void addToWallet(double amount) {
        this.wallet += amount;
    }

    public void deductFromWallet(double amount) {
        this.wallet -= amount;
    }
}
