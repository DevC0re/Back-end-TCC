
package com.devcore.medup.services;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.devcore.medup.entities.HospitaisEntity;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.repositories.HospitaisRepository;
import com.devcore.medup.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.medup.dtos.reponse.CommentsRpsDto;
import com.devcore.medup.dtos.request.CommentsRqsDto;
import com.devcore.medup.entities.Comments;
import com.devcore.medup.repositories.CommentsRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class CommentsService {

    private final CommentsRepository repository;
    private final HospitaisRepository hrepository;
    private final UserRepository userRepository;

    public HospitaisEntity buscarHospital(UUID id) {
        return hrepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Hospital não encontrado: " + id));
    }

    public UserEntity searchUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado: " + id));
    }

    public CommentsRpsDto saveComments(CommentsRqsDto request) {

        Comments comments = new Comments();

        comments.setComments(request.getComments());
        comments.setStatus(request.getStatus());
        comments.setAssessment(request.getAssessment());
        comments.setDate(LocalDate.now());

        comments.setHospitalsId(
                buscarHospital(request.getHospitaisId())
        );

        comments.setUsersId(
                searchUser(request.getUsersId())
        );

        Comments saved = repository.save(comments);

        return convertByRpsDto(saved);
    }

    public CommentsRpsDto searchById(UUID id) {
        Comments comments = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException(
                                "Comentário não encontrado: " + id
                        ));

        return convertByRpsDto(comments);
    }

    public List<CommentsRpsDto> listAll() {
        return repository.findAll()
                .stream()
                .map(this::convertByRpsDto)
                .toList();
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException(
                    "Comentário não encontrado: " + id
            );
        }

        repository.deleteById(id);
    }

    private CommentsRpsDto convertByRpsDto(Comments comments) {
        return new CommentsRpsDto(
                comments.getCommentsId(),
                comments.getComments(),
                comments.getStatus(),
                comments.getAssessment(),
                comments.getDate(),
                comments.getUsersId().getId(),
                comments.getHospitalsId().getId()
        );
    }
}
