package com.discuss.discuss.dto.user;

import com.discuss.discuss.enums.Gender;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateProfileRequestDTO(
        @Size(max = 50) String displayName,
        // Clear IO -> UI send request bio = ""
        @Size(max = 500) String bio,
        @Past LocalDate dateOfBirth,
        Gender gender,
        @Size(max = 100) String location,
        @Size(max = 255) String website,
        @Size(max = 100) String occupation,
        @Size(max = 300) String interests,
        Boolean showDateOfBirth,
        Boolean showLocation
) {
    public UpdateProfileRequestDTO {
        displayName = trim(displayName);
        bio = trim(bio);
        location = trim(location);
        website = trim(website);
        occupation = trim(occupation);
        interests = trim(interests);
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }
}
