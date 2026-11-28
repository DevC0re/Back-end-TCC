package com.devcore.medup.services;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.repositories.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;
import java.util.Optional;
import static org.mockito.Mockito.*;
class ProfilePhotoServiceTest {
 @Test void replaceAndRemove(){
  var users=mock(UserRepository.class);var profiles=mock(UserService.class);var images=mock(ImageStorageService.class);var file=mock(MultipartFile.class);var u=new UserEntity();u.setPhoto("profiles/old.jpg");
  when(users.lockByEmail("u@example.com")).thenReturn(Optional.of(u));when(users.save(u)).thenReturn(u);when(images.upload(file,"profiles")).thenReturn("profiles/new.jpg");
  var service=new ProfilePhotoService(users,profiles,images);service.change("u@example.com",file);org.junit.jupiter.api.Assertions.assertEquals("profiles/new.jpg",u.getPhoto());verify(images).deleteAfterCommit("profiles/old.jpg");
  service.change("u@example.com",null);org.junit.jupiter.api.Assertions.assertNull(u.getPhoto());verify(images).deleteAfterCommit("profiles/new.jpg");
 }
}