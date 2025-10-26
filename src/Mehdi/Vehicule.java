package Mehdi;

public abstract class Vehicule {
    protected int id;
    protected int locationNb;
    protected State vehiculeState;
    protected double price;

    public Vehicule(int id, State vehiculeState, double price) {
        this.id = id;
        this.vehiculeState = vehiculeState;
        this.price = price;
        this.locationNb = 0;
    }

    public abstract double getPrice();

    public void setState(State vehiculeState) {
        this.vehiculeState = vehiculeState;
    }

    public void incrementLocationNb() {
        this.locationNb++;
    }
}
