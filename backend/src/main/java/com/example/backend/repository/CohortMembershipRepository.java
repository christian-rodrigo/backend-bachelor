package com.example.backend.repository;

import com.example.backend.entity.CohortMembership;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CohortMembershipRepository
        extends JpaRepository<CohortMembership, Long> {


    boolean existsByUser_IdAndCohortGroup_Id(
            Long userId,
            Long cohortGroupId
    );


    Optional<CohortMembership> findByUser_IdAndCohortGroup_Id(
            Long userId,
            Long cohortGroupId
    );


    List<CohortMembership> findByUser_Id(Long userId);


    List<CohortMembership> findByCohortGroup_Id(Long cohortGroupId);


    long countByCohortGroup_Id(Long cohortGroupId);
}