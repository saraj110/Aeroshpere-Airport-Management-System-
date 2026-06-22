package com.example.aerosphere;

import java.io.Serializable;

public class Passenger implements Serializable {
    private static final long serialVersionUID = 1L;

    // NOTE: static fields are NOT serialized. If you want to persist the counter across runs,
    // store it separately (e.g., in a file) or generate IDs differently (timestamp+random).
    private static int counter = 1000;

    private String passengerId;
    private String name;
    private Passport passport;


    // NEW: VIP flag
    private boolean vip;

    // ---------- Constructor for Name + Passport ----------
    public Passenger(String name, Passport passport) {
        this.passengerId = generateId();
        this.name = name;
        this.passport = passport;

    }

    // ---------- Constructor for ID-only (legacy compatibility) ----------
    public Passenger(String passengerId) {
        this.passengerId = passengerId;
        this.name = "";
        this.passport = null;
    }

    // ---------- ID generator ----------
    private String generateId() {
        return "P-" + (counter++);
    }

    // ---------- Passport verification ----------
    public boolean verifyPassport(String passportNumber) {
        return passport != null && passport.getPassportNumber().equals(passportNumber);
    }

    // ---------- Getters ----------
    public String getPassengerId() {
        return passengerId;
    }

    public String getName() {
        return name != null ? name : "";
    }

    public Passport getPassport() {
        return passport;
    }

    // NEW: VIP getter
    public boolean isVip() {
        return vip;
    }

    // ---------- Setters ----------
    public void setName(String name) {
        this.name = name;
    }

    public void setPassport(Passport passport) {
        this.passport = passport;
    }

    // NEW: VIP setter
    public void setVip(boolean vip) {
        this.vip = vip;
    }

    private boolean immigrationCleared = false;
    private boolean securityCleared = false;

    public boolean isImmigrationCleared() { return immigrationCleared; }
    public void setImmigrationCleared(boolean cleared) { this.immigrationCleared = cleared; }

    public boolean isSecurityCleared() { return securityCleared; }
    public void setSecurityCleared(boolean cleared) { this.securityCleared = cleared; }


    // ---------- ToString ----------
    @Override
    public String toString() {
        String passportNo = (passport != null) ? passport.getPassportNumber() : "N/A";
        String fullName = (passport != null && passport.getFullName() != null && !passport.getFullName().isEmpty())
                ? passport.getFullName() : name;
        return "Passenger ID: " + passengerId +
                "\nName: " + (fullName != null ? fullName : "") +
                "\nPassport No: " + passportNo +
                "\nVIP: " + (vip ? "YES" : "NO");
    }
}