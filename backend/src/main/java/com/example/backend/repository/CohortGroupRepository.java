package com.example.backend.repository;

import com.example.backend.entity.CohortGroup;
import com.example.backend.enums.SemesterTerm;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CohortGroupRepository extends JpaRepository<CohortGroup, Long> {

    List<CohortGroup> findByActiveTrueOrderByStartYearDesc();
    Optional<CohortGroup> findByUniversity_IdAndDegreeProgramIgnoreCaseAndSemesterTermAndStartYear(
            Long universityId,
            String degreeProgram,
            SemesterTerm semesterTerm,
            Integer startYear
    );
    List<CohortGroup>
    findByUniversity_IdAndDegreeProgramIgnoreCaseAndActiveTrue(
            Long universityId,
            String degreeProgram
    );







}
