package com.example.backend.service;

import com.example.backend.dto.CohortGroupResponse;
import com.example.backend.dto.CreateCohortGroupRequest;
import com.example.backend.entity.CohortGroup;
import com.example.backend.entity.CohortMembership;
import com.example.backend.entity.University;
import com.example.backend.entity.User;
import com.example.backend.enums.SemesterTerm;
import com.example.backend.repository.CohortGroupRepository;
import com.example.backend.repository.CohortMembershipRepository;
import com.example.backend.repository.UniversityRepository;
import com.example.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class CohortGroupService {

    private final CohortGroupRepository cohortGroupRepository;
    private final CohortMembershipRepository cohortMembershipRepository;
    private final UniversityRepository universityRepository;
    private final UserRepository userRepository;

    public CohortGroupService(
            CohortGroupRepository cohortGroupRepository,
            CohortMembershipRepository cohortMembershipRepository,
            UniversityRepository universityRepository,
            UserRepository userRepository
    ) {
        this.cohortGroupRepository = cohortGroupRepository;
        this.cohortMembershipRepository = cohortMembershipRepository;
        this.universityRepository = universityRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public CohortGroupResponse createGroup(
            String email,
            CreateCohortGroupRequest request
    ) {
        User creator = findUserByEmail(email);

        University university = universityRepository
                .findById(request.getUniversityId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "University not found"
                ));

        String degreeProgram = request.getDegreeProgram().trim();

        validateSemesterIsNotInFuture(
                request.getSemesterTerm(),
                request.getStartYear()
        );

        boolean groupAlreadyExists = cohortGroupRepository
                .findByUniversity_IdAndDegreeProgramIgnoreCaseAndSemesterTermAndStartYear(
                        university.getId(),
                        degreeProgram,
                        request.getSemesterTerm(),
                        request.getStartYear()
                )
                .isPresent();

        if (groupAlreadyExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This cohort group already exists"
            );
        }

        CohortGroup group = new CohortGroup();
        group.setUniversity(university);
        group.setDegreeProgram(degreeProgram);
        group.setSemesterTerm(request.getSemesterTerm());
        group.setStartYear(request.getStartYear());
        group.setDescription(normalizeDescription(request.getDescription()));
        group.setActive(true);

        CohortGroup savedGroup = cohortGroupRepository.save(group);

        CohortMembership membership = new CohortMembership();
        membership.setUser(creator);
        membership.setCohortGroup(savedGroup);

        cohortMembershipRepository.save(membership);

        return toResponse(savedGroup, creator.getId());
    }

    /**
     * Returns all active groups.
     */
    public List<CohortGroupResponse> getAllActiveGroups(String email) {
        User currentUser = findUserByEmail(email);

        return cohortGroupRepository
                .findByActiveTrueOrderByStartYearDesc()
                .stream()
                .map(group -> toResponse(group, currentUser.getId()))
                .toList();
    }

    /**
     * Returns all active groups ordered by how well they match
     * the current user's profile.
     *
     * Users are still free to join any group they choose.
     */
    public List<CohortGroupResponse> getRecommendedGroups(String email) {
        User currentUser = findUserByEmail(email);

        Integer estimatedStartSemesterIndex =
                calculateEstimatedStartSemesterIndex(currentUser);

        Comparator<CohortGroup> recommendationComparator =
                Comparator.comparingInt(
                        (CohortGroup group) ->
                                calculateRecommendationScore(
                                        currentUser,
                                        group,
                                        estimatedStartSemesterIndex
                                )
                ).reversed();

        return cohortGroupRepository
                .findByActiveTrueOrderByStartYearDesc()
                .stream()
                .sorted(recommendationComparator)
                .map(group -> toResponse(group, currentUser.getId()))
                .toList();
    }

    /**
     * Returns one active group.
     */
    public CohortGroupResponse getGroupById(
            Long groupId,
            String email
    ) {
        User currentUser = findUserByEmail(email);

        CohortGroup group = cohortGroupRepository
                .findById(groupId)
                .filter(CohortGroup::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cohort group not found"
                ));

        return toResponse(group, currentUser.getId());
    }

    private User findUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    /**
     * Calculates a simple recommendation score.
     *
     * Same university:       50 points
     * Same degree program:   30 points
     * Same estimated cohort: 20 points
     * Adjacent cohort:       10 points
     */

    private int calculateRecommendationScore(
            User user,
            CohortGroup group,
            Integer estimatedStartSemesterIndex
    ) {
        int score = 0;

        if (user.getUniversity() != null
                && user.getUniversity().getId()
                .equals(group.getUniversity().getId())) {
            score += 50;
        }

        if (user.getDegreeProgram() != null
                && user.getDegreeProgram()
                .trim()
                .equalsIgnoreCase(group.getDegreeProgram())) {
            score += 30;
        }

        if (estimatedStartSemesterIndex != null) {
            int groupSemesterIndex = toSemesterIndex(
                    group.getSemesterTerm(),
                    group.getStartYear()
            );

            int semesterDistance = Math.abs(
                    estimatedStartSemesterIndex - groupSemesterIndex
            );

            if (semesterDistance == 0) {
                score += 20;
            } else if (semesterDistance == 1) {
                score += 10;
            }
        }

        return score;
    }

    /**
     * Estimates when the user began the degree using:
     *
     * current academic semester - (current semester number - 1)
     *
     * Example:
     * Current term: SoSe 2026
     * User semester: 3
     * Estimated start: SoSe 2025
     */
    private Integer calculateEstimatedStartSemesterIndex(User user) {
        if (user.getSemester() == null || user.getSemester() < 1) {
            return null;
        }

        int currentSemesterIndex = getCurrentAcademicSemesterIndex();
        int semestersToGoBack = user.getSemester() - 1;

        return currentSemesterIndex - semestersToGoBack;
    }

    /**
     * Converts a semester into one comparable number.
     *
     * SUMMER 2026 and WINTER 2026 become consecutive values.
     */
    private int toSemesterIndex(
            SemesterTerm semesterTerm,
            int startYear
    ) {
        int termValue =
                semesterTerm == SemesterTerm.SUMMER ? 0 : 1;

        return startYear * 2 + termValue;
    }

    /**
     * Determines the current academic semester.
     *
     * April through September: summer semester
     * October through December: winter semester
     * January through March: winter semester that started last year
     */
    private int getCurrentAcademicSemesterIndex() {
        LocalDate today = LocalDate.now();

        int year = today.getYear();
        int month = today.getMonthValue();

        if (month >= 4 && month <= 9) {
            return toSemesterIndex(SemesterTerm.SUMMER, year);
        }

        if (month >= 10) {
            return toSemesterIndex(SemesterTerm.WINTER, year);
        }

        return toSemesterIndex(SemesterTerm.WINTER, year - 1);
    }

    private void validateSemesterIsNotInFuture(
            SemesterTerm semesterTerm,
            Integer startYear
    ) {
        int requestedSemesterIndex =
                toSemesterIndex(semesterTerm, startYear);

        int currentSemesterIndex =
                getCurrentAcademicSemesterIndex();

        if (requestedSemesterIndex > currentSemesterIndex) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Starting semester cannot be in the future"
            );
        }
    }

    private String normalizeDescription(String description) {
        if (description == null || description.trim().isEmpty()) {
            return null;
        }

        return description.trim();
    }

    private CohortGroupResponse toResponse(
            CohortGroup group,
            Long currentUserId
    ) {
        CohortGroupResponse response = new CohortGroupResponse();

        response.setId(group.getId());
        response.setUniversityId(group.getUniversity().getId());
        response.setUniversityName(group.getUniversity().getName());
        response.setDegreeProgram(group.getDegreeProgram());
        response.setSemesterTerm(group.getSemesterTerm());
        response.setStartYear(group.getStartYear());
        response.setDisplayName(buildDisplayName(group));
        response.setDescription(group.getDescription());
        response.setActive(group.isActive());
        response.setCreatedAt(group.getCreatedAt());

        response.setMemberCount(
                cohortMembershipRepository
                        .countByCohortGroup_Id(group.getId())
        );

        response.setJoined(
                cohortMembershipRepository
                        .existsByUser_IdAndCohortGroup_Id(
                                currentUserId,
                                group.getId()
                        )
        );

        return response;
    }

    private String buildDisplayName(CohortGroup group) {
        String semesterName;

        if (group.getSemesterTerm() == SemesterTerm.SUMMER) {
            semesterName = "SoSe " + group.getStartYear();
        } else {
            int followingYear = group.getStartYear() + 1;

            semesterName = "WiSe "
                    + group.getStartYear()
                    + "/"
                    + String.format("%02d", followingYear % 100);
        }

        return group.getDegreeProgram()
                + " – "
                + group.getUniversity().getName()
                + " – "
                + semesterName;
    }
}