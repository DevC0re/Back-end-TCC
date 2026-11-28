package com.devcore.medup.repositories;

import com.devcore.medup.entities.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken,UUID> {
    Optional<PasswordResetToken> findByTokenHash(String hash);
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select p from PasswordResetToken p where p.userId = :id")
    Optional<PasswordResetToken> lockByUserId(@org.springframework.data.repository.query.Param("id") UUID id);
}
