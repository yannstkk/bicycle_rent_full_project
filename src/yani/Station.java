package yani;

import Mehdi.Vehicule;
import yani.tests.vehicle;

public class Station {

    private int id;
    private int capacity;

    public Station(int id, int capacity) {

        this.id = id;
        this.capacity = capacity;

    }

    public void notifyDepot(vehicle vehicle) {

    }

    public void parkVehicule(Vehicule v) {
    }

    public boolean isEmpty() {
        // NOT IMPLEMENTED
        return false;
    }

    public boolean isFull() {
        // NOT IMPLEMENTED
        return false;
    }

}
