package com.example.backend.service;

import com.example.backend.dto.CreateTutorProfileRequest;
import com.example.backend.dto.TutorProfileResponse;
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

        List<Course> courses = courseRepository.findAllById(
                request.getCourseIds()
        );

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

        if (request.getCourseIds() != null) {
            List<Long> courseIds = request.getCourseIds()
                    .stream()
                    .distinct()
                    .toList();

            if (courseIds.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Select at least one course"
                );
            }

            List<Course> courses = courseRepository.findAllById(courseIds);

            if (courses.size() != courseIds.size()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "One or more courses do not exist"
                );
            }

            profile.setCourses(courses);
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
}
