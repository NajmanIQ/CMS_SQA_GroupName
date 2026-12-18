package com.cms.user_management_service.registration;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationJpaRepository extends JpaRepository<RegistrationEntity, UUID> {

    boolean existsByConferenceIdAndUserEmail(UUID conferenceId, String userEmail);

    List<RegistrationEntity> findAllByUserEmailOrderByRegisteredAtDesc(String userEmail);
}
