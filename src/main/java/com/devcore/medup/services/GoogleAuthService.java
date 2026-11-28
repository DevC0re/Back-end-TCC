package com.devcore.medup.services;

import com.google.api.client.googleapis.auth.oauth2.*;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.enums.Roles;
import com.devcore.medup.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import java.util.*;
@Service @RequiredArgsConstructor
public class GoogleAuthService {
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    @Value("${medup.google.client-id}") private String clientId;
    private volatile GoogleIdTokenVerifier verifier;
    GoogleIdToken.Payload verify(String token) {
        if(clientId==null || clientId.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Google não configurado.");
        try {
            if(verifier==null) synchronized(this) {if(verifier==null) verifier=new GoogleIdTokenVerifier.Builder(GoogleNetHttpTransport.newTrustedTransport(),GsonFactory.getDefaultInstance()).setAudience(List.of(clientId)).build();}
            var verified=verifier.verify(token); if(verified==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token Google inválido."); return verified.getPayload();
        } catch(java.io.IOException | java.security.GeneralSecurityException e) {throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Não foi possível validar Google.");}
        catch(IllegalArgumentException e) {throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Token Google inválido.");}
    }
    @Transactional
    public String login(String token) {
        var p=verify(token);
        if(!Boolean.TRUE.equals(p.getEmailVerified()) || p.getEmail()==null || p.getSubject()==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        var email=p.getEmail().trim().toLowerCase(Locale.ROOT);
        var user=users.findByGoogleId(p.getSubject()).orElse(null);
        if(user==null) {
            if(users.findByEmailIgnoreCase(email).isPresent()) throw new ResponseStatusException(HttpStatus.CONFLICT,"Conta existente. Entre com e-mail e senha.");
            user=new UserEntity(); user.setGoogleId(p.getSubject()); user.setEmail(email);
            var name=p.get("name"); user.setName(name instanceof String n && !n.isBlank()?n.substring(0,Math.min(n.length(),255)):"Usuário MedUp");
            user.setPassword(encoder.encode(UUID.randomUUID().toString())); user.setRoles(Roles.USER); user.setActive(true); user=users.saveAndFlush(user);
        }
        if(!user.isActive()) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return jwt.gerarToken(user.getEmail(),user.getId(),user.getSessionVersion());
    }
}
