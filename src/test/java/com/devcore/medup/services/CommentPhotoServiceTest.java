package com.devcore.medup.services;
import com.devcore.medup.entities.*;
import com.devcore.medup.repositories.CommentsRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CommentPhotoServiceTest {
 @Test void restrictAndRetry(){
  var repo=mock(CommentsRepository.class);var images=mock(ImageStorageService.class);var service=new CommentPhotoService(repo,images);var id=UUID.randomUUID();var c=new Comments();var u=new UserEntity();u.setEmail("owner@example.com");c.setUsersId(u);when(repo.lockById(id)).thenReturn(Optional.of(c));var file=mock(MultipartFile.class);
  var owner=new UsernamePasswordAuthenticationToken("owner@example.com",null,List.of());var other=new UsernamePasswordAuthenticationToken("other@example.com",null,List.of());
  assertThrows(ResponseStatusException.class,()->service.add(id,file,"first",other));when(images.upload(file,"reviews")).thenReturn("reviews/a.jpg");
  service.add(id,file,"first",owner);service.add(id,file,"first",owner);verify(images,times(1)).upload(file,"reviews");
  service.add(id,file,"second",owner);service.add(id,file,"third",owner);assertThrows(ResponseStatusException.class,()->service.add(id,file,"fourth",owner));assertEquals(3,c.getPhotos().size());
 }
}