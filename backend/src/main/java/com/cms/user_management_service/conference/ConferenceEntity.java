package com.cms.user_management_service.conference;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "conferences")
public class ConferenceEntity {

    @Id
    private UUID id;

    // Stored in upper case. The unique constraint is the final guard against duplicate codes.
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(length = 2000)
    private String description;

    @Column(nullable = false, length = 200)
    private String venue;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    // Nullable on purpose: conferences saved before this column existed have no value and count as open.
    @Column(name = "registration_open")
    private Boolean registrationOpen;

    @Column(name = "created_by", nullable = false, length = 254)
    private String createdBy;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ConferenceEntity() { }   // JPA needs an empty constructor

    public ConferenceEntity(UUID id, String code, String title, String description, String venue,
                            LocalDate startDate, String createdBy, Instant now) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.startDate = startDate;
        this.registrationOpen = true;
        this.createdBy = createdBy;
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * The code is the conference's identifier, so it cannot be changed here.
     * Pass null for registrationOpen to leave it unchanged.
     */
    public void update(String title, String description, String venue, LocalDate startDate,
                       Boolean registrationOpen, Instant now) {
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.startDate = startDate;
        if (registrationOpen != null) {
            this.registrationOpen = registrationOpen;
        }
        this.updatedAt = now;
    }

    public UUID getId() { return id; }
    public String getCode() { return code; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getVenue() { return venue; }
    public LocalDate getStartDate() { return startDate; }
    public boolean isRegistrationOpen() { return registrationOpen == null || registrationOpen; }
    public String getCreatedBy() { return createdBy; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
