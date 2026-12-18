package com.cms.user_management_service.registration;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.cms.user_management_service.conference.ConferenceEntity;
import com.cms.user_management_service.conference.ConferenceJpaRepository;
import com.cms.user_management_service.conference.ConferenceNotFoundException;
import com.cms.user_management_service.registration.RegistrationDtos.RegistrationResponse;

/** Business rules for US-05 (register for a conference) and US-06 (no duplicate registrations). */
@Service
public class RegistrationService {

    private final RegistrationJpaRepository registrations;
    private final ConferenceJpaRepository conferences;

    public RegistrationService(RegistrationJpaRepository registrations, ConferenceJpaRepository conferences) {
        this.registrations = registrations;
        this.conferences = conferences;
    }

    public RegistrationResponse register(UUID conferenceId, String userEmail) {
        ConferenceEntity conference = conferences.findById(conferenceId)
                .orElseThrow(ConferenceNotFoundException::new);

        if (!conference.isRegistrationOpen()) {
            throw new RegistrationClosedException();
        }
        if (registrations.existsByConferenceIdAndUserEmail(conferenceId, userEmail)) {
            throw new DuplicateRegistrationException();
        }

        RegistrationEntity registration =
                new RegistrationEntity(UUID.randomUUID(), conferenceId, userEmail, Instant.now());
        try {
            registrations.saveAndFlush(registration);
        } catch (DataIntegrityViolationException e) {
            // Two requests arrived at the same moment: the unique constraint stopped the second one.
            throw new DuplicateRegistrationException();
        }
        return toResponse(registration, conference);
    }

    /** All registrations of one user, newest first. */
    public List<RegistrationResponse> mine(String userEmail) {
        List<RegistrationEntity> mine = registrations.findAllByUserEmailOrderByRegisteredAtDesc(userEmail);
        List<UUID> conferenceIds = mine.stream().map(RegistrationEntity::getConferenceId).toList();
        Map<UUID, ConferenceEntity> byId = conferences.findAllById(conferenceIds).stream()
                .collect(Collectors.toMap(ConferenceEntity::getId, Function.identity()));

        return mine.stream()
                .filter(r -> byId.containsKey(r.getConferenceId()))
                .map(r -> toResponse(r, byId.get(r.getConferenceId())))
                .toList();
    }

    private RegistrationResponse toResponse(RegistrationEntity r, ConferenceEntity c) {
        return new RegistrationResponse(r.getId(), c.getId(), c.getCode(), c.getTitle(),
                c.getVenue(), c.getStartDate(), r.getRegisteredAt());
    }
}
