package com.devcore.medup.services;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.entities.PasswordResetToken;
import com.devcore.medup.repositories.*;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class PasswordResetServiceTest {
 @Test void codeHashedAndSingleVerification() throws Exception {
  var users=mock(UserRepository.class);var tokens=mock(PasswordResetTokenRepository.class);var mail=mock(EmailService.class);var service=new PasswordResetService(users,tokens,mail,mock(PasswordEncoder.class));
  var field=PasswordResetService.class.getDeclaredField("secret");field.setAccessible(true);field.set(service,"test-secret-with-at-least-32-characters");var u=new UserEntity();u.setId(UUID.randomUUID());u.setEmail("u@example.com");when(users.lockByEmail(u.getEmail())).thenReturn(Optional.of(u));when(tokens.findById(u.getId())).thenReturn(Optional.empty());
  service.request(u.getEmail());var row=ArgumentCaptor.forClass(PasswordResetToken.class);verify(tokens).save(row.capture());var code=ArgumentCaptor.forClass(String.class);verify(mail).enviarCodigoRecuperacao(eq(u.getEmail()),code.capture());assertNotEquals(code.getValue(),row.getValue().getCodeHash());when(tokens.findById(u.getId())).thenReturn(Optional.of(row.getValue()));String token=service.verify(u.getEmail(),code.getValue());assertNotEquals(token,row.getValue().getTokenHash());assertThrows(ResponseStatusException.class,()->service.verify(u.getEmail(),code.getValue()));
 }
}