package com.cms.user_management_service.user;

import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;

@Repository
public class JpaUserRepository implements UserRepository {

    private final UserJpaRepository jpa;

    public JpaUserRepository(UserJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(UserEntity::toUser);
    }

    @Override
    public boolean saveIfEmailAbsent(User user) {
        if (jpa.existsByEmail(user.email())) {
            return false;
        }
        try {
            jpa.saveAndFlush(new UserEntity(user));
            return true;
        } catch (DataIntegrityViolationException e) {
            // Someone registered the same email at the same moment: the unique constraint caught it.
            return false;
        }
    }
}
