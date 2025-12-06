package com.example;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * UserViewModel class that acts as the ViewModel in the MVVM pattern. This
 * class exposes properties that the View can bind to and handles the
 * presentation logic.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class UserViewModel {

    private final StringProperty firstName = new SimpleStringProperty("");
    private final StringProperty lastName = new SimpleStringProperty("");
    private final StringProperty email = new SimpleStringProperty("");
    private final ObjectProperty<LocalDate> birthDate = new SimpleObjectProperty<>(null);
    // private final ObservableList<Student> users = FXCollections.observableArrayList();
    private final StringProperty searchQuery = new SimpleStringProperty("");
    private final ObservableList<Student> filteredStudents = FXCollections.observableArrayList();
    ObservableList<Student> users = FXCollections.observableArrayList(
            new Student("Roth", "Sovann", "roth.sovann@gmail.com", LocalDate.of(2009, 2, 14)),
            new Student("Dina", "Mouy", "dina.mouy@gmail.com", LocalDate.of(2008, 11, 5)),
            new Student("Vuthy", "Chetra", "vuthy.chetra@yahoo.com", LocalDate.of(2009, 7, 22)),
            new Student("Kanha", "Sreypich", "kanha.sreypich@gmail.com", LocalDate.of(2009, 1, 9)),
            new Student("Sopheak", "Rathana", "sopheak.rathana@gmail.com", LocalDate.of(2008, 12, 30))
    );

    // public UserViewModel() {
    //     // Initialize with empty values
    // }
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

    public ObservableList<Student> getFilteredStudents() {
        return filteredStudents;
    }

    public StringProperty searchQueryProperty() {
        return searchQuery;
    }

    /**
     * Computed property that returns the full name by combining first and last
     * name. This is called whenever the first or last name changes.
     */
    public String getFullName() {
        String first = firstName.get();
        String last = lastName.get();

        if (first == null) {
            first = "";
        }
        if (last == null) {
            last = "";
        }
        return (first + " " + last).trim();
    }

    /**
     * Adds a new user to the collection based on current first and last name
     * values.
     */
    public void addUser(String criteria, boolean ascending) {
        if (isValidUser()) {
            Student newUser = new Student(getFirstName(), getLastName(), getEmail(), getBirthDate());
            users.add(newUser);
            filterStudents(criteria, ascending);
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

        return first != null && !first.trim().isEmpty()
                && last != null && !last.trim().isEmpty()
                && emailVal != null && !emailVal.trim().isEmpty()
                && bd != null;
    }

    /**
     * Gets the count of users in the collection.
     */
    public int getUserCount() {
        return users.size();
    }

    public void filterStudents(String criteria, boolean ascending) {
        filteredStudents.clear();

        String query = searchQuery.get() == null ? "" : searchQuery.get().toLowerCase().trim();

        // Filter
        users.stream()
                .filter(s
                        -> s.getFirstName().toLowerCase().contains(query)
                || s.getLastName().toLowerCase().contains(query)
                || s.getEmail().toLowerCase().contains(query))
                .forEach(filteredStudents::add);

        sortStudents(criteria, ascending);
    }

    public void sortStudents(String criteria, boolean ascending) {
        FXCollections.sort(filteredStudents, (s1, s2) -> {
            int result = 0;

            switch (criteria) {
                case "First Name":
                    result = s1.getFirstName().compareToIgnoreCase(s2.getFirstName());
                    break;

                case "Last Name":
                    result = s1.getLastName().compareToIgnoreCase(s2.getLastName());
                    break;

                case "Email":
                    result = s1.getEmail().compareToIgnoreCase(s2.getEmail());
                    break;

                case "Birthdate":
                    if (s1.getBirthDate() == null && s2.getBirthDate() == null) {
                        result = 0;
                    } else if (s1.getBirthDate() == null) {
                        result = -1;
                    } else if (s2.getBirthDate() == null) {
                        result = 1;
                    } else {
                        result = s1.getBirthDate().compareTo(s2.getBirthDate());
                    }
                    break;
            }

            return ascending ? result : -result;
        });
    }
}
