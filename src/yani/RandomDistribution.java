package yani;
import Mehdi.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;


public class RandomDistribution implements Distribution {

    private Random random = new Random();

    @Override
    public void distribute(List<Station> stations) {


        List<Vehicule> vehiculesToRedistribute = new ArrayList<>();

        for (Station station : stations) {

            if (station.isFull()) {

                Vehicule v;
                while ((v = station.removeVehiculeForRedistribution()) != null) {
                    vehiculesToRedistribute.add(v);
                }
            }   }




        for (Vehicule v : vehiculesToRedistribute) {

            Station target = stations.get(random.nextInt(stations.size()));

            while (target.isFull() || v.getVehiculeState() == State.UNDER_REPAIR) {
                target = stations.get(random.nextInt(stations.size()));

            }
            target.parkVehicule(v);



        }
    }
}
