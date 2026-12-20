package com.cms.user_management_service.conference;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.cms.user_management_service.conference.ConferenceDtos.ConferenceResponse;
import com.cms.user_management_service.conference.ConferenceDtos.CreateConferenceRequest;
import com.cms.user_management_service.conference.ConferenceDtos.UpdateConferenceRequest;

/**
 * Business rules for US-03 (create) and US-04 (update).
 * Who is allowed to call these methods is checked in the controller (organiser role).
 */
@Service
public class ConferenceService {

    private final ConferenceJpaRepository repository;

    public ConferenceService(ConferenceJpaRepository repository) {
        this.repository = repository;
    }

    public ConferenceResponse create(CreateConferenceRequest request, String organiserEmail) {
        String code = request.code().trim().toUpperCase(Locale.ROOT);

        if (repository.existsByCode(code)) {
            throw new DuplicateConferenceCodeException(code);
        }

        ConferenceEntity entity = new ConferenceEntity(
                UUID.randomUUID(),
                code,
                request.title().trim(),
                blankToNull(request.description()),
                request.venue().trim(),
                request.startDate(),
                organiserEmail,
                Instant.now());

        try {
            repository.saveAndFlush(entity);
        } catch (DataIntegrityViolationException e) {
            // Two organisers used the same code at the same moment: the unique constraint caught it.
            throw new DuplicateConferenceCodeException(code);
        }
        return toResponse(entity);
    }

    public List<ConferenceResponse> list() {
        return repository.findAllByOrderByStartDateAsc().stream().map(this::toResponse).toList();
    }

    public ConferenceResponse get(UUID id) {
        return toResponse(find(id));
    }

    public ConferenceResponse update(UUID id, UpdateConferenceRequest request) {
        ConferenceEntity entity = find(id);

        // BUG-03: an update may not move the date into the past. Keeping the existing date is allowed,
        // so an organiser can still edit other details of a conference that has already started.
        LocalDate newDate = request.startDate();
        if (newDate.isBefore(LocalDate.now()) && !newDate.equals(entity.getStartDate())) {
            throw new PastStartDateException();
        }

        entity.update(
                request.title().trim(),
                blankToNull(request.description()),
                request.venue().trim(),
                request.startDate(),
                request.registrationOpen(),
                Instant.now());
        repository.saveAndFlush(entity);
        return toResponse(entity);
    }

    private ConferenceEntity find(UUID id) {
        return repository.findById(id).orElseThrow(ConferenceNotFoundException::new);
    }

    private static String blankToNull(String text) {
        return (text == null || text.isBlank()) ? null : text.trim();
    }

    private ConferenceResponse toResponse(ConferenceEntity e) {
        return new ConferenceResponse(e.getId(), e.getCode(), e.getTitle(), e.getDescription(),
                e.getVenue(), e.getStartDate(), e.isRegistrationOpen(),
                e.getCreatedBy(), e.getCreatedAt(), e.getUpdatedAt());
    }
}
