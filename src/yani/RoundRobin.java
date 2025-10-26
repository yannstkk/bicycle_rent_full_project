package yani;

import Mehdi.*;

import java.util.ArrayList;
import java.util.List;

public class RoundRobin implements Distribution {


    @Override
    public void distribute(List<Station> stations) {


        List<Vehicule> vehiculesToRedistribute = new ArrayList<>();

        for (Station station : stations) {
            if (station.isFull()) {


                Vehicule v;
                while ((v = station.removeVehiculeForRedistribution()) != null) {
                    vehiculesToRedistribute.add(v);
                }
            }
        }


        int index = 0;

        for (Vehicule v : vehiculesToRedistribute) {

            Station target = stations.get(index % stations.size());
            while (target.isFull() || v.getVehiculeState() == State.UNDER_REPAIR) {
                index++;
                target = stations.get(index % stations.size());
            }


            
            target.parkVehicule(v);
            index++;
        }
    }
}