package yani;

import Mehdi.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;




public class Station {
    private int id;
    private int capacity;
    private List<Slot> slotList = new ArrayList<>();
    private List<Observer> observers = new ArrayList<>();
    private int emptyIntervals = 0;
    private int fullIntervals = 0;
    private int unusedIntervalsForTheft = 0; 
    


    public Station(int id, int capacity) {

        this.id = id;
        
        this.capacity = capacity;
        
        
        for (int i = 0; i < capacity; i++) {
            slotList.add(new Slot(i));
        }
    }

    public void attach(Observer observer) {
        observers.add(observer);
    }

    private void notifyObservers(String action) {

        for (Observer o : observers) {
            o.update(this, action);
        }
    }



    public boolean isEmpty() {
        return getOccupiedCount() == 0; }



    public boolean isFull() {
        return getOccupiedCount() == capacity; }




        
    public int getOccupiedCount() {

        int count = 0;

        for (Slot slot : slotList) {
            if (slot.getIsOccupied()) count++;
        }

        return count;
    }

    public int getCapacity() {
        return capacity;
    }

    public void parkVehicule(Vehicule vehicule) {

        if (!isFull() && vehicule.getVehiculeState() != State.UNDER_REPAIR && vehicule.getVehiculeState() != State.STOLEN) {


            for (Slot slot : slotList) {

                if (!slot.getIsOccupied()) {

                    slot.setActualVehicule(vehicule);
                    slot.setIsOccupied(true);
                    vehicule.setState(State.PARKED);
                    notifyObservers("park");
                    resetCountersIfChanged();

                    break;
                }
            }
        }
    }

    public Vehicule rentVehicule() {

    if (!isEmpty()) {
        for (Slot slot : slotList) {

            if (slot.getIsOccupied() && slot.getActualVehicule().getVehiculeState() == State.PARKED) {

                Vehicule v = slot.getActualVehicule();
                slot.setActualVehicule(null);
                slot.setIsOccupied(false);
                v.setState(State.IN_USE);
                v.incrementLocationNb();




                System.out.println("Vélo ID " + v.getId() + " loué, locations totales = " + v.getLocationNb());
                notifyObservers("rent");
                resetCountersIfChanged();
                return v;
            }
        }
    }
    return null;
}

    public Vehicule removeVehiculeForRedistribution() {

        if (!isEmpty()) {

            for (Slot slot : slotList) {

                if (slot.getIsOccupied() && slot.getActualVehicule().getVehiculeState() == State.PARKED) {

                    Vehicule v = slot.getActualVehicule();
                    slot.setActualVehicule(null);
                    slot.setIsOccupied(false);
                    notifyObservers("redistribute_remove");
                    resetCountersIfChanged();


                    return v;
                }
            }
        }
        return null;
    }

    public void verifyStolen() {

        if (getOccupiedCount() == 1) {
            Slot slot = slotList.stream().filter(Slot::getIsOccupied).findFirst().orElse(null);

            if (slot != null && slot.getActualVehicule().getVehiculeState() == State.PARKED) {

                unusedIntervalsForTheft++;

                System.out.println("Station " + id + " : Compteur vol (1 vélo seul et non loué) = " + unusedIntervalsForTheft);
                
                if (unusedIntervalsForTheft > 2) {

                    Vehicule v = slot.getActualVehicule();
                    System.out.println("Station " + id + " : Vélo ID " + v.getId() + " volé ! État changé à STOLEN.");
                    
                    
                    
                    v.setState(State.STOLEN);
                    slot.setActualVehicule(null);
                    slot.setIsOccupied(false);
                    notifyObservers("stolen");
                    unusedIntervalsForTheft = 0;


                }


            } else {
                unusedIntervalsForTheft = 0;

                System.out.println("Station " + id + " : Vélo seul mais loué, pas de vol possible.");
            }
        } else {

            unusedIntervalsForTheft = 0;

            System.out.println("Station " + id + " : Pas de condition pour vol (occupation = " + getOccupiedCount() + ")");
        }
    }






    public void incrementEmptyFullCounters() {

        if (isEmpty()) {
            emptyIntervals++;
        
        } else { emptyIntervals = 0; }


        if (isFull()) {
            fullIntervals++;
        } else { fullIntervals = 0; }


        System.out.println("Station " + id + " : Compteur vide = " + emptyIntervals + ", Compteur plein = " + fullIntervals + ", Occupation = " + getOccupiedCount() + "/" + getCapacity());
    }

    public boolean needsRedistribution() {
        return emptyIntervals > 2 || fullIntervals > 2;
    }






    private void resetCountersIfChanged() {
        if (!isEmpty()) emptyIntervals = 0;
        if (!isFull()) fullIntervals = 0;
        if (getOccupiedCount() != 1) unusedIntervalsForTheft = 0;
    }



    public int getId() {
        return id;
    }


    
    public List<Slot> getSlotList() {
        return slotList;
    }
}