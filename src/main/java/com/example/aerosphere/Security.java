package com.example.aerosphere;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Security implements Serializable {

    private Passenger passenger;
    private LocalDateTime checkedTime;

    // Constructor using a Passenger object
    public Security(Passenger passenger) {
        this.passenger = passenger;
        this.checkedTime = LocalDateTime.now();
    }

    // Constructor using a passenger ID
    public Security(String passengerId) {
        this.passenger = new Passenger(passengerId); // assumes Passenger has a constructor that accepts ID
        this.checkedTime = LocalDateTime.now();
    }

    // Security clearance status
    public boolean isCleared() {
        // You can later add real logic here, e.g., metal or baggage checks
        return true;
    }


    public String getPassengerId() {
        return passenger.getPassengerId();
    }

    @Override
    public String toString() {
        return "\n--- Security Screening ---" +
                "\nPassenger: " + passenger.getName() +
                "\nFinal Status: " + (isCleared() ? "CLEARED" : "FLAGGED") +
                "\nChecked On: " + checkedTime + "\n";
    }
}
