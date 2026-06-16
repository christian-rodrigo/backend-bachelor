package com.example.backend.service;

import com.example.backend.dto.CohortMessageResponse;
import com.example.backend.dto.SendCohortMessageRequest;
import com.example.backend.entity.CohortGroup;
import com.example.backend.entity.CohortMessage;
import com.example.backend.entity.User;
import com.example.backend.repository.CohortGroupRepository;
import com.example.backend.repository.CohortMembershipRepository;
import com.example.backend.repository.CohortMessageRepository;
import com.example.backend.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class CohortMessageService {
    private final CohortMessageRepository cohortMessageRepository;
    private final CohortGroupRepository cohortGroupRepository;
    private final CohortMembershipRepository cohortMembershipRepository;
    private final UserRepository userRepository;

    public CohortMessageService(
            CohortMessageRepository cohortMessageRepository,
            CohortGroupRepository cohortGroupRepository,
            CohortMembershipRepository cohortMembershipRepository,
            UserRepository userRepository
    ) {
        this.cohortMessageRepository = cohortMessageRepository;
        this.cohortGroupRepository = cohortGroupRepository;
        this.cohortMembershipRepository = cohortMembershipRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CohortMessageResponse sendMessage(
            String email,
            Long groupId,
            SendCohortMessageRequest request
    ) {

        User sender = findUserByEmail(email);
        CohortGroup group = findActiveGroupById(groupId);

        requireMembership(sender.getId(), groupId);

        CohortMessage message = new CohortMessage();
        message.setCohortGroup(group);
        message.setSender(sender);
        message.setContent(request.getContent().trim());

        CohortMessage savedMessage = cohortMessageRepository.save(message);

        return toResponse(savedMessage);
    }

    public List<CohortMessageResponse> getMessages(String email, Long groupId) {
        CohortGroup group = findActiveGroupById(groupId);
        User currentUser = findUserByEmail(email);

        requireMembership(currentUser.getId(), groupId);

        return cohortMessageRepository.findByCohortGroup_IdOrderByCreatedAtAsc(groupId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deleteMessage(String email, Long messageId) {

        User currentUser = findUserByEmail(email);

        CohortMessage message = cohortMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Message not found"
                ));

        boolean isSender = message.getSender().getId().equals(currentUser.getId());

        if(!isSender){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only the sender can delete the message"
            );
        }

        cohortMessageRepository.delete(message);
    }

    private CohortMessageResponse toResponse(CohortMessage message) {
        CohortMessageResponse response =
                new CohortMessageResponse();

        response.setId(message.getId());
        response.setCohortGroupId(
                message.getCohortGroup().getId()
        );
        response.setSenderId(message.getSender().getId());
        response.setSenderName(message.getSender().getName());
        response.setSenderAvatarSeed(
                message.getSender().getAvatarSeed()
        );
        response.setContent(message.getContent());
        response.setCreatedAt(message.getCreatedAt());

        return response;
    }

    private void requireMembership(
            Long userId,
            Long groupId
    ) {

        boolean isMember = cohortMembershipRepository.existsByUser_IdAndCohortGroup_Id(userId, groupId);

        if(!isMember){
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only group members can access group messages"
            );
        }

    }
    private User findUserByEmail(String email) {
        return userRepository
                .findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));
    }

    private CohortGroup findActiveGroupById(Long groupId) {
        return cohortGroupRepository
                .findById(groupId)
                .filter(CohortGroup::isActive)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Cohort group not found"
                ));
    }


}

