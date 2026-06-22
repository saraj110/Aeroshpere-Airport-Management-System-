package com.example.aerosphere;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

public class Passport implements Serializable {

    private static final long serialVersionUID = 1L;

    private String passportNumber;
    private String firstName;
    private String lastName;
    private LocalDate dateOfBirth;
    private String gender;
    private String nationality;
    private String countryOfIssue;
    private LocalDate issueDate;
    private LocalDate expiryDate;
    private String placeOfBirth;

    public Passport() {}

    // Setters
    public void setPassportNumber(String passportNumber) { this.passportNumber = passportNumber; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setDateOfBirth(LocalDate dob) { this.dateOfBirth = dob; }
    public void setGender(String gender) { this.gender = gender; }
    public void setNationality(String nationality) { this.nationality = nationality; }
    public void setCountryOfIssue(String countryOfIssue) { this.countryOfIssue = countryOfIssue; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public void setExpiryDate(LocalDate expiryDate) { this.expiryDate = expiryDate; }
    public void setPlaceOfBirth(String placeOfBirth) { this.placeOfBirth = placeOfBirth; }

    // Getters
    public String getPassportNumber() { return passportNumber; }
    public String getFullName() { return firstName + " " + lastName; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }
    public String getGender() { return gender; }
    public String getNationality() { return nationality; }
    public String getCountryOfIssue() { return countryOfIssue; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getPlaceOfBirth() { return placeOfBirth; }

    public int getAge() {
        return Period.between(dateOfBirth, LocalDate.now()).getYears();
    }

    public boolean isValid() {
        return LocalDate.now().isBefore(expiryDate);
    }

    @Override
    public String toString() {
        return "\nPassport Details:" +
                "\nPassport No: " + passportNumber +
                "\nName: " + getFullName() +
                "\nDOB: " + dateOfBirth + " (Age: " + getAge() + ")" +
                "\nGender: " + gender +
                "\nNationality: " + nationality +
                "\nCountry of Issue: " + countryOfIssue +
                "\nIssue Date: " + issueDate +
                "\nExpiry Date: " + expiryDate +
                "\nPlace of Birth: " + placeOfBirth +
                "\nValid: " + (isValid() ? "Yes" : "Expired");
    }
}
