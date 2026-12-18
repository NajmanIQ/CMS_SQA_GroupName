package com.cms.user_management_service.conference;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Request and response bodies for the Conference API. */
public final class ConferenceDtos {

    private ConferenceDtos() { }

    public record CreateConferenceRequest(

            @NotBlank(message = "Conference code is required")
            @Pattern(regexp = "^[A-Za-z0-9-]{3,20}$",
                     message = "Code must be 3 to 20 letters, digits, or hyphens")
            String code,

            @NotBlank(message = "Title is required")
            @Size(max = 150, message = "Title must be at most 150 characters")
            String title,

            @Size(max = 2000, message = "Description must be at most 2000 characters")
            String description,

            @NotBlank(message = "Venue is required")
            @Size(max = 200, message = "Venue must be at most 200 characters")
            String venue,

            @NotNull(message = "Start date is required")
            @FutureOrPresent(message = "Start date cannot be in the past")
            LocalDate startDate
    ) { }

    /** registrationOpen is optional: leave it out (null) to keep the current value. */
    public record UpdateConferenceRequest(

            @NotBlank(message = "Title is required")
            @Size(max = 150, message = "Title must be at most 150 characters")
            String title,

            @Size(max = 2000, message = "Description must be at most 2000 characters")
            String description,

            @NotBlank(message = "Venue is required")
            @Size(max = 200, message = "Venue must be at most 200 characters")
            String venue,

            @NotNull(message = "Start date is required")
            LocalDate startDate,

            Boolean registrationOpen
    ) { }

    public record ConferenceResponse(
            UUID id,
            String code,
            String title,
            String description,
            String venue,
            LocalDate startDate,
            boolean registrationOpen,
            String createdBy,
            Instant createdAt,
            Instant updatedAt
    ) { }

    /** Returned by create and update so the client can show a confirmation message. */
    public record ActionResponse(String message, ConferenceResponse conference) { }
}
