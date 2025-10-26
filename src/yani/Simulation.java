package yani;
import Mehdi.*;


import java.util.ArrayList;

import java.util.List;
import java.util.Random;




public class Simulation {




    
    private List<Station> stations = new ArrayList<>();
    private List<User> users = new ArrayList<>();
    private ControlCenter controlCenter;
    private Random random = new Random();
    private Technician technician = new Technician();

    private static final String RESET = "\u001B[0m";
    private static final String GREEN = "\u001B[32m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BLUE = "\u001B[34m";

    public Simulation() {


        
        for (int i = 1; i <= 5; i++) {
            stations.add(new Station(i, random.nextInt(11) + 10)); 
        }


        for (Station s : stations) {

            for (int j = 0; j < random.nextInt(6) + 5; j++) {

                double basePrice = 10;
                Vehicule v = new ClassicBicycle(j, State.PARKED, basePrice);

                if (random.nextBoolean()) v = new Basket(v);
                s.parkVehicule(v); }
        }

        for (int i = 0; i < 10; i++) {
            User u = new User("First" + i, "Last" + i, 100.0);
            users.add(u);
        }

        controlCenter = new ControlCenter(stations, new RoundRobin());
    }

    public void runSimulation() {


        int cycle = 1;
        while (true) {


            System.out.println(YELLOW + "=== Début du cycle " + cycle + " ===" + RESET);
            System.out.println(GREEN + "----------------------------------------" + RESET);

            int numActions = random.nextInt(5) + 1;
            System.out.println("Début des actions aléatoires (" + numActions + " actions)...");

            for (int i = 0; i < numActions; i++) {
                User u = users.get(random.nextInt(users.size()));

                Station s = stations.get(random.nextInt(stations.size()));

                if (u.getRentedVehicule() == null) { u.rent(s);
                } else { u.park(s); }
            }




            System.out.println("Fin des actions aléatoires. Résumé des stations :");
            for (Station s : stations) {
                System.out.println("Station " + s.getId() + " : Occupation = " + s.getOccupiedCount() + "/" + s.getCapacity());
            }





            System.out.println("Vérification des vols...");

            for (Station s : stations) {
                s.verifyStolen();
            }




            System.out.println("Mise à jour des compteurs vide/plein...");

            for (Station s : stations) {
                s.incrementEmptyFullCounters();
            }

            System.out.println("Vérification de la redistribution...");

            controlCenter.checkAndRedistribute();

            System.out.println("Vérification des réparations...");

            boolean repairTriggered = false;
            for (Station s : stations) {

                for (Slot slot : s.getSlotList()) {


                    if (slot.getIsOccupied()) {
                        Vehicule v = slot.getActualVehicule();
                        if (v.getLocationNb() > 5 && v.getVehiculeState() == State.PARKED) { 

                            System.out.println("Velo ID " + v.getId() + " en station " + s.getId() + " : Declenche reparation (locations = " + v.getLocationNb() + "). État changé à UNDER_REPAIR ");
                            v.setState(State.UNDER_REPAIR);

                            v.setRepairIntervalsRemaining(1);
                            repairTriggered = true;





                        } else if (v.getVehiculeState() == State.UNDER_REPAIR) {



                            int remaining = v.getRepairIntervalsRemaining();

                            System.out.println("Velo ID " + v.getId() + " en station " + s.getId() + " : Temps de réparation restant = " + remaining);
                            if (remaining > 0) {
                                v.setRepairIntervalsRemaining(remaining - 1); }



                            if (remaining <= 1) {
                                technician.repair(v);

                                System.out.println("Velo ID " + v.getId() + " en station " + s.getId() + " : Réparé ! État changé à PARKED");
                            }
                            repairTriggered = true;
                        }
                    }





                }
            }
            if (!repairTriggered) {
                System.out.println("Aucune réparation en cours ou déclenchée.");
            }

            System.out.println(BLUE + "----------------------------------------" + RESET);
            System.out.println("intervalle de 20s passé. etat du système mis à jour\n");

            cycle++;










            try {
                Thread.sleep(20000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}