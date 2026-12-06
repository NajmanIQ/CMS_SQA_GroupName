package com.cms.user_management_service.user;

import java.util.Optional;

public interface UserRepository {

    Optional<User> findByEmail(String email);

    /** Saves the user unless the email already exists. Returns false if it was already taken. */
    boolean saveIfEmailAbsent(User user);
}