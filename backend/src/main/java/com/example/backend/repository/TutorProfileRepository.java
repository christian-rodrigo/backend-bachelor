package com.example.backend.repository;

import com.example.backend.entity.TutorProfile;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    Optional<TutorProfile> findByUser(User user);

    boolean existsByUser(User user);

    List<TutorProfile> findByActiveTrue();

    Optional<TutorProfile> findByIdAndActiveTrue(Long id);

    @Query("""
        SELECT DISTINCT tp
        FROM TutorProfile tp
        LEFT JOIN tp.courses c
        WHERE tp.active = true
          AND (:courseId IS NULL OR c.id = :courseId)
          AND (:online IS NULL OR tp.online = :online)
          AND (:maxHourlyRate IS NULL OR tp.hourlyRate <= :maxHourlyRate)
          AND (
                :keyword IS NULL
                OR :keyword = ''
                OR LOWER(tp.description) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(tp.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(c.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
        """)
    List<TutorProfile> searchTutors(
            @Param("courseId") Long courseId,
            @Param("online") Boolean online,
            @Param("maxHourlyRate") Integer maxHourlyRate,
            @Param("keyword") String keyword
    );
}