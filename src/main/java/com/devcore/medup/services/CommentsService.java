
package com.devcore.medup.services;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.devcore.medup.entities.HospitaisEntity;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.repositories.HospitaisRepository;
import com.devcore.medup.repositories.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.security.core.Authentication;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.devcore.medup.enums.StatusEnum;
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
    private final ImageStorageService images;

    public HospitaisEntity buscarHospital(UUID id) {
        return hrepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Hospital não encontrado"));
    }

    public UserEntity searchUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuário não encontrado: " + id));
    }

    public CommentsRpsDto saveComments(CommentsRqsDto request, Authentication auth) {
        UserEntity author = userRepository.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if (request.getUsersId() != null && !author.getId().equals(request.getUsersId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Não é permitido publicar em nome de outro usuário.");
        }

        Comments comments = new Comments();

        comments.setComments(request.getComments());
        comments.setStatus(StatusEnum.APPROVED);
        comments.setAtendimento(request.getAtendimento());
        comments.setEstrutura(request.getEstrutura());
        comments.setLimpeza(request.getLimpeza());
        comments.setOrganizacao(request.getOrganizacao());
        comments.setAssessment(request.getAssessment());
        comments.setDate(LocalDate.now());

        comments.setHospitalsId(
                buscarHospital(request.getHospitaisId())
        );

        comments.setUsersId(
                author
        );

        Comments saved = repository.save(comments);

        return convertByRpsDto(saved);
    }

    public CommentsRpsDto searchById(UUID id) {
        Comments comments = repository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentário não encontrado"));

        return convertByRpsDto(comments);
    }

    public List<CommentsRpsDto> listAll() {
        return repository.findAll()
                .stream()
                .map(this::convertByRpsDto)
                .toList();
    }

    public void delete(UUID id, Authentication auth) {
        Comments comment = repository.lockById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Comentário não encontrado"));
        boolean admin = auth.getAuthorities().stream().anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!admin && !comment.getUsersId().getEmail().equalsIgnoreCase(auth.getName())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você só pode excluir seus próprios comentários.");
        }
        repository.delete(comment);
        comment.getPhotos().forEach(p -> images.deleteAfterCommit(p.getPhotoUrl()));
    }

    private CommentsRpsDto convertByRpsDto(Comments comments) {
        return new CommentsRpsDto(
                comments.getCommentsId(),
                comments.getComments(),
                comments.getStatus(),
                comments.getAssessment(),
                comments.getDate(),
                comments.getUsersId().getId(),
                comments.getHospitalsId().getId(),
                comments.getUsersId().getName(),
                comments.getAtendimento(), comments.getEstrutura(),
                comments.getLimpeza(), comments.getOrganizacao(),
                comments.getStatus() == StatusEnum.APPROVED ? comments.getPhotos().stream().map(p -> new com.devcore.medup.dtos.reponse.CommentPhotoResponseDTO(p.getId(), images.url(p.getPhotoUrl()))).toList() : java.util.List.of()
        );
    }
}
