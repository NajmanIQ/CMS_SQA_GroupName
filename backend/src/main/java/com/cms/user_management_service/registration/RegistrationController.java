package com.cms.user_management_service.registration;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cms.user_management_service.registration.RegistrationDtos.ActionResponse;
import com.cms.user_management_service.registration.RegistrationDtos.RegistrationResponse;
import com.cms.user_management_service.user.BearerToken;
import com.cms.user_management_service.user.User;
import com.cms.user_management_service.user.UserService;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final RegistrationService registrationService;
    private final UserService userService;

    public RegistrationController(RegistrationService registrationService, UserService userService) {
        this.registrationService = registrationService;
        this.userService = userService;
    }

    /** US-05: a logged-in user registers for a conference. The user comes from the token, never from the body. */
    @PostMapping("/conferences/{conferenceId}/registrations")
    public ResponseEntity<ActionResponse> register(
            @RequestHeader(value = "Authorization", required = false) String header,
            @PathVariable UUID conferenceId) {
        User user = userService.authenticate(BearerToken.fromHeader(header));
        RegistrationResponse created = registrationService.register(conferenceId, user.email());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ActionResponse("Registration successful", created));
    }

    /** The logged-in user's own registrations. */
    @GetMapping("/registrations/me")
    public List<RegistrationResponse> mine(
            @RequestHeader(value = "Authorization", required = false) String header) {
        User user = userService.authenticate(BearerToken.fromHeader(header));
        return registrationService.mine(user.email());
    }
}
