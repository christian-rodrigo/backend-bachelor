package com.example.backend.repository;

import com.example.backend.entity.TutorProfile;
import com.example.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TutorProfileRepository extends JpaRepository<TutorProfile, Long> {

    Optional<TutorProfile> findByUser(User user);
    boolean existsByUser(User user);
    List<TutorProfile> findByActiveTrue();
    Optional<TutorProfile> findByIdAndActiveTrue(Long id);

}
