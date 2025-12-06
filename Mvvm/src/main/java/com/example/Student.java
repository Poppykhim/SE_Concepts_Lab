package com.example;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Student model class representing a student entity. This is the Model in the
 * MVVM pattern.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    private String firstName;
    private String lastName;
    private String email;
    private LocalDate birthDate;

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public String toString() {
        return String.format("%-50s %-50s %s",
                getFullName(),
                email,
                birthDate.toString());
    }
}
