package com.devcore.medup.services;

import com.devcore.medup.entities.*;
import com.devcore.medup.repositories.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import java.time.Instant;
import java.security.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor
public class PasswordResetService {
    private final UserRepository users;
    private final PasswordResetTokenRepository tokens;
    private final EmailService mail;
    private final PasswordEncoder encoder;
    @Value("${medup.reset.secret}") private String secret;
    private final SecureRandom random=new SecureRandom();
    private String hash(String value) {
        if(secret==null || secret.length()<32) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Recuperação não configurada.");
        try { var mac=Mac.getInstance("HmacSHA256"); mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8),"HmacSHA256")); return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8))); }
        catch(GeneralSecurityException e) { throw new IllegalStateException(e); }
    }
    private ResponseStatusException invalid() {return new ResponseStatusException(HttpStatus.BAD_REQUEST,"Código ou autorização inválida ou expirada.");}
    @Transactional
    public void request(String email) {
        hash("configuration");
        var found=users.lockByEmail(email.trim());
        if(found.isEmpty() || !found.get().isActive()) return;
        var user=found.get();
        var now=Instant.now();
        var row=tokens.findById(user.getId()).orElseGet(PasswordResetToken::new);
        if(row.getRequestedAt()!=null && row.getRequestedAt().plusSeconds(60).isAfter(now)) return;
        String code=String.format(Locale.ROOT,"%06d",random.nextInt(1_000_000));
        row.setUserId(user.getId()); row.setCodeHash(hash("code:"+user.getId()+":"+code)); row.setTokenHash(null); row.setAttempts(0); row.setRequestedAt(now); row.setExpiresAt(now.plusSeconds(600));
        tokens.save(row);
        // Resposta pública não revela existência de conta nem falha de entrega.
        try {mail.enviarCodigoRecuperacao(user.getEmail(),code);} catch(ResponseStatusException e) { row.setExpiresAt(now); tokens.save(row); }
    }
    @Transactional(noRollbackFor=ResponseStatusException.class)
    public String verify(String email,String code) {
        var user=users.lockByEmail(email.trim()).orElseThrow(this::invalid);
        var row=tokens.findById(user.getId()).orElseThrow(this::invalid);
        if(!user.isActive() || row.getAttempts()>=5 || row.getTokenHash()!=null || !row.getExpiresAt().isAfter(Instant.now())) throw invalid();
        if(!MessageDigest.isEqual(row.getCodeHash().getBytes(StandardCharsets.UTF_8),hash("code:"+user.getId()+":"+code).getBytes(StandardCharsets.UTF_8))) {row.setAttempts(row.getAttempts()+1); tokens.save(row); throw invalid();}
        byte[] bytes=new byte[32]; random.nextBytes(bytes); String token=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        row.setTokenHash(hash("token:"+token)); row.setExpiresAt(Instant.now().plusSeconds(600)); tokens.save(row); return token;
    }
    @Transactional
    public void reset(String token,String password) {
        var hashed=hash("token:"+token);
        var first=tokens.findByTokenHash(hashed).orElseThrow(this::invalid);
        var user=users.lockById(first.getUserId()).orElseThrow(this::invalid);
        // Bloquear também o token e atualizar o estado gerenciado antes de consumir.
        var row=tokens.lockByUserId(user.getId()).orElseThrow(this::invalid);
        entityManager.refresh(row,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE);
        if(!user.isActive() || !hashed.equals(row.getTokenHash()) || !row.getExpiresAt().isAfter(Instant.now())) throw invalid();
        user.setPassword(encoder.encode(password)); user.setSessionVersion(user.getSessionVersion()+1); users.save(user); tokens.delete(row);
    }
    @jakarta.persistence.PersistenceContext private jakarta.persistence.EntityManager entityManager;
}
