package com.cms.user_management_service.conference;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ConferenceJpaRepository extends JpaRepository<ConferenceEntity, UUID> {

    boolean existsByCode(String code);

    List<ConferenceEntity> findAllByOrderByStartDateAsc();
}
