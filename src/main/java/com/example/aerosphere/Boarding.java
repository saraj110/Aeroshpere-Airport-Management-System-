package com.example.aerosphere;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Set;

public class Boarding implements Serializable {

    private static final long serialVersionUID = 1L;

    // ---------------- Check-in / Security queues ----------------
    public LinkedList<Passenger> vipQueue = new LinkedList<>();
    public LinkedList<Passenger> regularQueue = new LinkedList<>();



    // ---------------- Boarding queues ----------------
    public LinkedList<Passenger> vipBoardingQueue = new LinkedList<>();
    public LinkedList<Passenger> regularBoardingQueue = new LinkedList<>();

    // ---------------- Already boarded ----------------
    private ArrayList<Passenger> boardedPassengers = new ArrayList<>();

    // ------------------ Add passenger (Check-in) ------------------
    public void checkInPassenger(Passenger p) {
        if (p.isVip()) vipQueue.add(p);
        else regularQueue.add(p);
    }



    public void moveToBoarding(Passenger p) {
        if (p.isVip()) {
            // Remove from VIP security queue if present
            vipQueue.remove(p);
            // Add to boarding
            vipBoardingQueue.add(p);
        } else {
            // Remove from Regular security queue if present
            regularQueue.remove(p);
            // Add to boarding
            regularBoardingQueue.add(p);
        }
    }

    // ------------------ Boarding ------------------
    public Passenger getNextBoardingPassenger() {
        if (!vipBoardingQueue.isEmpty()) return vipBoardingQueue.getFirst();
        if (!regularBoardingQueue.isEmpty()) return regularBoardingQueue.getFirst();
        return null;
    }

    public void boardNextPassenger(Passenger p) {
        if (p.isVip()) vipBoardingQueue.remove(p);
        else regularBoardingQueue.remove(p);
        boardedPassengers.add(p);
    }

    // ------------------ Status ------------------
    public String getBoardingStatus() {
        StringBuilder sb = new StringBuilder("===== Boarded Passengers =====\n");
        for (Passenger p : boardedPassengers) {
            sb.append(p.getPassengerId())
                    .append(" - ")
                    .append(p.getPassport().getFullName())
                    .append(p.isVip() ? " [VIP]" : "")
                    .append("\n");
        }
        return sb.toString();
    }

    // ------------------ Helper: Show Waiting for Security (with blacklist) ------------------
    public String getWaitingSecurity(Set<String> blacklist) {
        StringBuilder sb = new StringBuilder("===== VIP Waiting =====\n");
        vipQueue.forEach(p -> {
            if (!p.isSecurityCleared() && !blacklist.contains(p.getPassengerId())) {
                sb.append(p.getPassengerId())
                        .append(" - ").append(p.getPassport().getFullName()).append("\n");
            }
        });

        sb.append("\n===== REGULAR Waiting =====\n");
        regularQueue.forEach(p -> {
            if (!p.isSecurityCleared() && !blacklist.contains(p.getPassengerId())) {
                sb.append(p.getPassengerId())
                        .append(" - ").append(p.getPassport().getFullName()).append("\n");
            }
        });

        return sb.toString();
    }

    public String getWaitingBoarding() {
        StringBuilder sb = new StringBuilder("===== VIP Waiting =====\n");
        vipBoardingQueue.forEach(p -> sb.append(p.getPassengerId())
                .append(" - ").append(p.getPassport().getFullName()).append("\n"));
        sb.append("\n===== REGULAR Waiting =====\n");
        regularBoardingQueue.forEach(p -> sb.append(p.getPassengerId())
                .append(" - ").append(p.getPassport().getFullName()).append("\n"));
        return sb.toString();
    }

    /*// Removes a passenger from VIP or Regular queue
    public void removePassenger(Passenger p) {
        // Remove from VIP queue if present
        vipQueue.remove(p);

        // Remove from Regular queue if present
        regularQueue.remove(p);
    }*/

    public void removePassenger(Passenger p) {
        vipQueue.remove(p);
        regularQueue.remove(p);

        vipBoardingQueue.remove(p);
        regularBoardingQueue.remove(p);
    }

    // Returns next passenger for security, skipping cleared and blacklisted passengers
    public Passenger getNextSecurityPassenger(Set<String> blacklist) {
        // Check VIP queue first
        for (Passenger p : vipQueue) {
            if (!p.isSecurityCleared() && !blacklist.contains(p.getPassengerId())) {
                return p;
            }
        }
        // Then check Regular queue
        for (Passenger p : regularQueue) {
            if (!p.isSecurityCleared() && !blacklist.contains(p.getPassengerId())) {
                return p;
            }
        }
        return null; // no passenger available
    }

    public int getTotalPassengers() {
        return vipQueue.size()
                + regularQueue.size()
                + vipBoardingQueue.size()
                + regularBoardingQueue.size()
                + boardedPassengers.size();
    }


}
