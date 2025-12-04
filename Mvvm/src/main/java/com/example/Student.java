package com.example;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

/**
 * Student model class representing a student entity. Uses Lombok to generate
 * boilerplate code.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Student {

    private String firstName;
    private String lastName;
    @SuppressWarnings("unused")
    private String email;
    @SuppressWarnings("unused")
    private LocalDate birthDate;

    public String getFullName() {
        return (firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName);
    }

    @Override
    public String toString() {
        return getFullName();
    }
}
