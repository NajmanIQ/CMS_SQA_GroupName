package com.cms.user_management_service.user;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    private UUID id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Nullable on purpose: users saved before roles existed have no value and are treated as PARTICIPANT.
    @Enumerated(EnumType.STRING)
    @Column(name = "role", length = 20)
    private Role role;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected UserEntity() { }   // JPA needs an empty constructor

    public UserEntity(User user) {
        this.id = user.id();
        this.fullName = user.fullName();
        this.email = user.email();
        this.passwordHash = user.passwordHash();
        this.role = user.role();
        this.createdAt = user.createdAt();
    }

    public User toUser() {
        return new User(id, fullName, email, passwordHash, role == null ? Role.PARTICIPANT : role, createdAt);
    }
}
