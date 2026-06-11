package com.example.backend.service;

import com.example.backend.dto.CreateTutorProfileRequest;
import com.example.backend.dto.TutorProfileResponse;
import com.example.backend.dto.TutorSearchFilter;
import com.example.backend.dto.UpdateTutorProfileRequest;
import com.example.backend.entity.Course;
import com.example.backend.entity.TutorProfile;
import com.example.backend.entity.User;
import com.example.backend.enums.UserType;
import com.example.backend.repository.CourseRepository;
import com.example.backend.repository.TutorProfileRepository;
import com.example.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;

@Service
public class TutorProfileService {


    private final TutorProfileRepository tutorProfileRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    public TutorProfileService(
            TutorProfileRepository tutorProfileRepository,
            UserRepository userRepository,
            CourseRepository courseRepository
    ) {
        this.tutorProfileRepository = tutorProfileRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    @Transactional
    public TutorProfileResponse createTutorProfile(
            String email,
            CreateTutorProfileRequest request
    ){

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        if(tutorProfileRepository.existsByUser(user)){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tutor profile already exists"
            );
        }

        List<Course> courses = loadCourses(request.getCourseIds());

        TutorProfile profile = new TutorProfile();
        profile.setUser(user);
        profile.setCourses(courses);
        profile.setDescription(request.getDescription());
        profile.setHourlyRate(request.getHourlyRate());
        profile.setAvailability(request.getAvailability());
        profile.setOnline(request.isOnline());
        profile.setActive(true);

        TutorProfile savedProfile = tutorProfileRepository.save(profile);

        user.setRole(UserType.TUTOR);
        userRepository.save(user);

        return toResponse(savedProfile);

    }

    public List<TutorProfileResponse> searchTutors(TutorSearchFilter filter) {
        if (filter == null) {
            return getAllActiveTutors();
        }

        return tutorProfileRepository.searchTutors(
                        filter.getCourseId(),
                        filter.getOnline(),
                        filter.getMaxHourlyRate(),
                        normalizeKeyword(filter.getKeyword())
                )
                .stream()
                .map(this::toResponse)
                .sorted(Comparator.comparing(
                        TutorProfileResponse::getTutorName,
                        String.CASE_INSENSITIVE_ORDER
                ))
                .toList();
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return null;
        }

        return keyword.trim();
    }

    public TutorProfileResponse getTutorProfile(String email){

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));


        TutorProfile profile = tutorProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tutor profile not found"
                ));

        return toResponse(profile);
    }

    @Transactional
    public TutorProfileResponse updateTutorProfile(String email, UpdateTutorProfileRequest request){

        User user = userRepository.findByEmail(email)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        TutorProfile profile = tutorProfileRepository.findByUser(user)
                .orElseThrow(()-> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tutor profile not found"
                ));

        if (request.getHourlyRate() != null) {
            profile.setHourlyRate(request.getHourlyRate());
        }

        if (request.getDescription() != null) {
            profile.setDescription(request.getDescription());
        }

        if (request.getAvailability() != null) {
            profile.setAvailability(request.getAvailability());
        }

        if (request.getOnline() != null) {
            profile.setOnline(request.getOnline());
        }

        if (request.getActive() != null) {
            profile.setActive(request.getActive());
        }

        if(request.getCourseIds() != null){
            profile.setCourses(loadCourses(request.getCourseIds()));
        }

        return toResponse(tutorProfileRepository.save(profile));
    }

    public List<TutorProfileResponse> getAllActiveTutors(){
        return tutorProfileRepository.findByActiveTrue()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TutorProfileResponse toResponse(TutorProfile profile){
        TutorProfileResponse response = new TutorProfileResponse();

        response.setId(profile.getId());
        response.setUserId(profile.getUser().getId());
        response.setTutorName(profile.getUser().getName());
        response.setDescription(profile.getDescription());
        response.setHourlyRate(profile.getHourlyRate());
        response.setAvailability(profile.getAvailability());
        response.setOnline(profile.isOnline());
        response.setActive(profile.isActive());

        response.setCourses(profile.getCourses()
                        .stream()
                        .map(Course::getName)
                        .toList()
        );

        return response;
    }

    public TutorProfileResponse getTutorById(Long id) {
        TutorProfile profile = tutorProfileRepository
                .findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tutor profile not found"
                ));

        return toResponse(profile);
    }

    private List<Course> loadCourses(List<Long> courseIds){
        if(courseIds == null || courseIds.isEmpty()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Select at least one course"
            );
        }

        List<Long> uniqueCourseIds = new ArrayList<>(new LinkedHashSet<>(courseIds));

        List<Course> courses = courseRepository.findAllById(uniqueCourseIds);

        if(courses.size() != uniqueCourseIds.size()){
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "One or more courses do not exist"
            );
        }

        return courses;
    }
}
