package Mehdi;

import yani.Station;

public class User {
    private String firstName;
    private String lastName;
    private double balance;
    private Vehicule rentedVehicule;

    public void rent(Station station, Vehicule vehicule) {
        double price = vehicule.getPrice();
        if (!station.isEmpty()) {
            if (this.balance >= price) {
                this.balance -= price;
                this.rentedVehicule = vehicule;

                // check if user already has a vehicule
            }
        } else {
            // he doesn't have sufficient money to rent
        }
    }

    public void park(Station s) {
        if (rentedVehicule != null) {
            if (!s.isFull()) {
                s.parkVehicule(this.rentedVehicule);
                this.rentedVehicule = null;
            }
        }
    }
}
