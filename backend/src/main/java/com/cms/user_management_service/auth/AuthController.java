package com.cms.user_management_service.auth;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.cms.user_management_service.user.BearerToken;
import com.cms.user_management_service.user.User;
import com.cms.user_management_service.user.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        User user = userService.register(request.fullName(), request.email(), request.password());
        RegisterResponse body = new RegisterResponse(user.fullName(), user.email(), "Registration successful");
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        String token = userService.login(request.email(), request.password());
        return new LoginResponse(token, userService.sessionTtlSeconds());
    }

    /** Ends the session on the server. Always answers 204, even if the token was already invalid. */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(value = "Authorization", required = false) String authorization) {
        userService.logout(BearerToken.fromHeader(authorization));
        return ResponseEntity.noContent().build();
    }
}
