package com.example.backend.repository;

import com.example.backend.entity.CohortMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CohortMessageRepository
        extends JpaRepository<CohortMessage, Long> {

    List<CohortMessage> findByCohortGroup_IdOrderByCreatedAtAsc(Long cohortGroupId);
}