package com.devcore.medup.services;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.repositories.UserRepository;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class GoogleAuthServiceTest {
 @Test void noAutomaticEmailLink(){
  var users=mock(UserRepository.class);var service=spy(new GoogleAuthService(users,mock(PasswordEncoder.class),mock(JwtService.class)));var p=new GoogleIdToken.Payload();p.setEmail("u@example.com");p.setEmailVerified(true);p.setSubject("sub");doReturn(p).when(service).verify("token");when(users.findByGoogleId("sub")).thenReturn(Optional.empty());when(users.findByEmailIgnoreCase("u@example.com")).thenReturn(Optional.of(new UserEntity()));assertThrows(ResponseStatusException.class,()->service.login("token"));verify(users,never()).saveAndFlush(any());
 }
}