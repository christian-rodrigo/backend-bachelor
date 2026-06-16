package com.example.backend.service;

import com.example.backend.dto.CohortMemberResponse;
import com.example.backend.entity.CohortGroup;
import com.example.backend.entity.CohortMembership;
import com.example.backend.entity.User;
import com.example.backend.repository.CohortGroupRepository;
import com.example.backend.repository.CohortMembershipRepository;
import com.example.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CohortMembershipService {

    private final CohortMembershipRepository cohortMembershipRepository;
    private final CohortGroupRepository cohortGroupRepository;
    private final UserRepository userRepository;

    public CohortMembershipService(
            CohortMembershipRepository cohortMembershipRepository,
            CohortGroupRepository cohortGroupRepository,
            UserRepository userRepository
    ) {
        this.cohortMembershipRepository = cohortMembershipRepository;
        this.cohortGroupRepository = cohortGroupRepository;
        this.userRepository = userRepository;
    }


    @Transactional
    public CohortMemberResponse joinGroup(
            String email,
            Long groupId
    ) {
        User user = findUserByEmail(email);
        CohortGroup group = findActiveGroupById(groupId);
        boolean alreadyMember = cohortMembershipRepository.existsByUser_IdAndCohortGroup_Id(user.getId(), groupId);

        if(alreadyMember){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "User is already a member of this group"
            );
        }

        CohortMembership membership = new CohortMembership();
        membership.setUser(user);
        membership.setCohortGroup(group);
        CohortMembership savedMembership = cohortMembershipRepository.save(membership);

        return toMemberResponce(savedMembership);
    }

    @Transactional
    public void leaveGroup(
            String email,
            Long groupId
    ) {
        User user = findUserByEmail(email);
        CohortGroup group = findActiveGroupById(groupId);
        CohortMembership membership = cohortMembershipRepository.findByUser_IdAndCohortGroup_Id(user.getId(), groupId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User is not a member of this group"
                ));

        cohortMembershipRepository.delete(membership);
    }

    public List<CohortMemberResponse> getGroupMembers(
            String email,
            Long groupId
    ) {
        User user = findUserByEmail(email);
        CohortGroup group = findActiveGroupById(groupId);
        boolean isMember = cohortMembershipRepository.existsByUser_IdAndCohortGroup_Id(user.getId(), groupId);

        if(!isMember){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only group members can view the member list"
            );
        }

        return cohortMembershipRepository.findByCohortGroup_Id(groupId)
                .stream()
                .map(this::toMemberResponce)
                .toList();
    }

    private CohortMemberResponse toMemberResponce(CohortMembership membership) {

        User user = membership.getUser();

        CohortMemberResponse response =
                new CohortMemberResponse();

        response.setUserId(user.getId());
        response.setName(user.getName());
        response.setAvatarSeed(user.getAvatarSeed());
        response.setDegreeProgram(user.getDegreeProgram());
        response.setSemester(user.getSemester());
        response.setJoinedAt(membership.getJoinedAt());

        return response;

    }

    private User findUserByEmail(String email) {
        return userRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "User not found"
                        )
                );
    }

    private CohortGroup findActiveGroupById(Long groupId) {
        return cohortGroupRepository.findById(groupId)
                .filter(CohortGroup::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cohort group not found"
                ));
    }





}