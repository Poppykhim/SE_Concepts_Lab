package com.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;

/**
 * UserViewModel class that acts as the ViewModel in the MVVM pattern.
 * This class exposes properties that the View can bind to and handles
 * the presentation logic.
 */
public class UserViewModel {
    private final StringProperty firstName = new SimpleStringProperty("");
    private final StringProperty lastName = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final ObjectProperty<LocalDate> birthDate = new SimpleObjectProperty<>(null);
    private final ObservableList<Student> users = FXCollections.observableArrayList();

    public UserViewModel() {
        // Initialize with empty values
    }

    // Property accessors for data binding
    public StringProperty firstNameProperty() {
        return firstName;
    }

    public StringProperty lastNameProperty() {
        return lastName;
    }

    public ObservableList<Student> getUsers() {
        return users;
    }

    // Email property
    public StringProperty emailProperty() {
        return email;
    }

    public String getEmail() {
        return email.get();
    }

    public void setEmail(String email) {
        this.email.set(email);
    }

    // BirthDate property
    public ObjectProperty<LocalDate> birthDateProperty() {
        return birthDate;
    }

    public LocalDate getBirthDate() {
        return birthDate.get();
    }

    public void setBirthDate(LocalDate date) {
        this.birthDate.set(date);
    }

    // Getter and setter methods for convenience
    public String getFirstName() {
        return firstName.get();
    }

    public void setFirstName(String firstName) {
        this.firstName.set(firstName);
    }

    public String getLastName() {
        return lastName.get();
    }

    public void setLastName(String lastName) {
        this.lastName.set(lastName);
    }

    /**
     * Computed property that returns the full name by combining first and last name.
     * This is called whenever the first or last name changes.
     */
    public String getFullName() {
        String first = firstName.get();
        String last = lastName.get();
        
        if (first == null) first = "";
        if (last == null) last = "";
        
        return (first + " " + last).trim();
    }

    /**
     * Adds a new user to the collection based on current first and last name values.
     */
    public void addUser() {
        if (isValidUser()) {
            Student newUser = new Student(getFirstName(), getLastName(), getEmail(), getBirthDate());
            users.add(newUser);
            clearForm();
        }
    }

    /**
     * Removes a user from the collection.
     */
    public void removeUser(Student user) {
        if (user != null) {
            users.remove(user);
        }
    }

    /**
     * Clears the form by resetting first and last name properties.
     */
    public void clearForm() {
        setFirstName("");
        setLastName("");
        setEmail("");
        setBirthDate(null);
    }

    /**
     * Validates if the current first and last name form a valid user.
     */
    public boolean isValidUser() {
        String first = getFirstName();
        String last = getLastName();
         String emailVal = getEmail();
         LocalDate bd = getBirthDate();

         return first != null && !first.trim().isEmpty() &&
             last != null && !last.trim().isEmpty() &&
             emailVal != null && !emailVal.trim().isEmpty() &&
             bd != null;
    }

    /**
     * Gets the count of users in the collection.
     */
    public int getUserCount() {
        return users.size();
    }
}