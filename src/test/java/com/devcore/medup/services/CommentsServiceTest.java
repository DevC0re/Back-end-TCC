package com.devcore.medup.services;

import com.devcore.medup.entities.Comments;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.repositories.CommentsRepository;
import com.devcore.medup.repositories.HospitaisRepository;
import com.devcore.medup.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CommentsServiceTest {
    private final CommentsRepository comments = mock(CommentsRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final CommentsService service = new CommentsService(comments, mock(HospitaisRepository.class), users, mock(ImageStorageService.class));
    private final UUID id = UUID.randomUUID();

    private Comments existing() {
        var author = new UserEntity();
        author.setEmail("autor@example.com");
        var comment = new Comments();
        comment.setCommentsId(id);
        comment.setUsersId(author);
        when(comments.lockById(id)).thenReturn(Optional.of(comment));
        return comment;
    }
    private UsernamePasswordAuthenticationToken auth(String email, String role) {
        return new UsernamePasswordAuthenticationToken(email, null, List.of(new SimpleGrantedAuthority(role)));
    }
    @Test void autorPodeExcluir() {
        var comment = existing();
        service.delete(id, auth("autor@example.com", "ROLE_USER"));
        verify(comments).delete(comment);
    }
    @Test void adminPodeExcluir() {
        var comment = existing();
        service.delete(id, auth("admin@example.com", "ROLE_ADMIN"));
        verify(comments).delete(comment);
    }
    @Test void outroUsuarioNaoPodeExcluir() {
        var comment = existing();
        var error = assertThrows(ResponseStatusException.class,
                () -> service.delete(id, auth("outro@example.com", "ROLE_USER")));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(comments, never()).delete(comment);
    }
    @Test void naoPodeFalsificarAutor() {
        var user = new UserEntity();
        user.setId(UUID.randomUUID());
        when(users.findByEmailIgnoreCase("autor@example.com")).thenReturn(Optional.of(user));
        var dto = new com.devcore.medup.dtos.request.CommentsRqsDto();
        dto.setUsersId(UUID.randomUUID());
        var error = assertThrows(ResponseStatusException.class,
                () -> service.saveComments(dto, auth("autor@example.com", "ROLE_USER")));
        assertEquals(HttpStatus.FORBIDDEN, error.getStatusCode());
        verify(comments, never()).save(any(Comments.class));
    }
}
