package com.example.aerosphere;

import java.io.Serializable;
import java.time.LocalDateTime;

public class Immigration implements Serializable {

    private Passenger passenger;
    private boolean passportValid;
    private boolean visaValid;
    private LocalDateTime checkedTime;

    public Immigration(Passenger passenger, boolean visaValid) {
        this.passenger = passenger;
        this.passportValid = passenger.getPassport().isValid();
        this.visaValid = visaValid;
        this.checkedTime = LocalDateTime.now();
    }

    public boolean isApproved() {
        return passportValid && visaValid;
    }

    @Override
    public String toString() {
        return "\n--- Immigration Check ---" +
                "\nPassenger: " + passenger.getName() +
                "\nPassport Number: " + passenger.getPassport().getPassportNumber() +
                "\nPassport Valid: " + (passportValid ? "YES" : "NO") +
                "\nVisa Valid: " + (visaValid ? "YES" : "NO") +
                "\nFinal Status: " + (isApproved() ? "APPROVED" : "DENIED") +
                "\nChecked On: " + checkedTime + "\n";
    }
}