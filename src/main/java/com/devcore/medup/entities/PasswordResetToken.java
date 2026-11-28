package com.devcore.medup.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;
@Entity @Table(name="password_reset_token") @Getter @Setter
public class PasswordResetToken {
    @Id private UUID userId;
    @Column(nullable=false) private String codeHash;
    @Column(unique=true) private String tokenHash;
    private Instant expiresAt;
    private Instant requestedAt;
    private int attempts;
}
