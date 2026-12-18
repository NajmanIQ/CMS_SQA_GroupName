package com.cms.user_management_service.registration;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

/**
 * One row means "this user is registered for this conference".
 * The unique constraint makes it impossible to store the same pair twice, even if two requests
 * arrive at the same moment (US-06).
 */
@Entity
@Table(name = "registrations",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_registration_conference_user",
                columnNames = { "conference_id", "user_email" }))
public class RegistrationEntity {

    @Id
    private UUID id;

    @Column(name = "conference_id", nullable = false)
    private UUID conferenceId;

    @Column(name = "user_email", nullable = false, length = 254)
    private String userEmail;

    @Column(name = "registered_at", nullable = false)
    private Instant registeredAt;

    protected RegistrationEntity() { }   // JPA needs an empty constructor

    public RegistrationEntity(UUID id, UUID conferenceId, String userEmail, Instant registeredAt) {
        this.id = id;
        this.conferenceId = conferenceId;
        this.userEmail = userEmail;
        this.registeredAt = registeredAt;
    }

    public UUID getId() { return id; }
    public UUID getConferenceId() { return conferenceId; }
    public String getUserEmail() { return userEmail; }
    public Instant getRegisteredAt() { return registeredAt; }
}
