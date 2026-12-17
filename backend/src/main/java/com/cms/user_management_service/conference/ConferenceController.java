package com.cms.user_management_service.conference;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cms.user_management_service.conference.ConferenceDtos.ActionResponse;
import com.cms.user_management_service.conference.ConferenceDtos.ConferenceResponse;
import com.cms.user_management_service.conference.ConferenceDtos.CreateConferenceRequest;
import com.cms.user_management_service.conference.ConferenceDtos.UpdateConferenceRequest;
import com.cms.user_management_service.user.BearerToken;
import com.cms.user_management_service.user.Role;
import com.cms.user_management_service.user.User;
import com.cms.user_management_service.user.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/conferences")
public class ConferenceController {

    private final ConferenceService conferenceService;
    private final UserService userService;

    public ConferenceController(ConferenceService conferenceService, UserService userService) {
        this.conferenceService = conferenceService;
        this.userService = userService;
    }

    /** Any logged-in user can browse conferences. */
    @GetMapping
    public List<ConferenceResponse> list(@RequestHeader(value = "Authorization", required = false) String header) {
        userService.authenticate(BearerToken.fromHeader(header));
        return conferenceService.list();
    }

    @GetMapping("/{id}")
    public ConferenceResponse get(@RequestHeader(value = "Authorization", required = false) String header,
                                  @PathVariable UUID id) {
        userService.authenticate(BearerToken.fromHeader(header));
        return conferenceService.get(id);
    }

    /** US-03: only an organiser can create a conference. */
    @PostMapping
    public ResponseEntity<ActionResponse> create(
            @RequestHeader(value = "Authorization", required = false) String header,
            @Valid @RequestBody CreateConferenceRequest request) {
        User organiser = userService.requireRole(BearerToken.fromHeader(header), Role.ORGANISER);
        ConferenceResponse created = conferenceService.create(request, organiser.email());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ActionResponse("Conference created successfully", created));
    }

    /** US-04: only an organiser can update a conference. */
    @PutMapping("/{id}")
    public ActionResponse update(
            @RequestHeader(value = "Authorization", required = false) String header,
            @PathVariable UUID id,
            @Valid @RequestBody UpdateConferenceRequest request) {
        userService.requireRole(BearerToken.fromHeader(header), Role.ORGANISER);
        ConferenceResponse updated = conferenceService.update(id, request);
        return new ActionResponse("Conference updated successfully", updated);
    }
}
