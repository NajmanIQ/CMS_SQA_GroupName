package com.cms.user_management_service.user;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository repository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository repository, PasswordEncoder passwordEncoder) {
        this.repository = repository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(String fullName, String email, String password) {
        User user = new User(
                UUID.randomUUID(),
                fullName.trim(),
                email.trim().toLowerCase(),
                passwordEncoder.encode(password),
                Instant.now());

        if (!repository.saveIfEmailAbsent(user)) {
            throw new DuplicateEmailException();
        }
        return user;
    }
}