
package com.devcore.medup.services;

import com.devcore.medup.entities.UserEntity;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class GoogleAuthService {

    private final UserService userService;
    private final JwtDecoder jwtDecoder;

    public GoogleAuthService(
            UserService userService,
            @Value("${spring.security.oauth2.client.registration.google.client-id}")
            String googleClientId
    ) {
        this.userService = userService;

        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs")
                .build();

        // Valida o emissor do token e sua validade
        OAuth2TokenValidator<Jwt> issuerValidator =
                JwtValidators.createDefaultWithIssuer(
                        "https://accounts.google.com"
                );

        // Valida o Client ID
        OAuth2TokenValidator<Jwt> audienceValidator = jwt -> {
            if (jwt.getAudience().contains(googleClientId)) {
                return OAuth2TokenValidatorResult.success();
            }

            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(
                            "invalid_token",
                            "Token não foi emitido para este aplicativo.",
                            null
                    )
            );
        };

        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<>(
                        issuerValidator,
                        audienceValidator
                )
        );

        this.jwtDecoder = decoder;
    }

    public UserEntity autenticarGoogle(String idToken) {

        try {
            // 1. Valida o token recebido do Google
            Jwt jwt = jwtDecoder.decode(idToken);

            // 2. Extrai os dados do usuário
            String googleId = jwt.getSubject();
            String email = jwt.getClaimAsString("email");
            String name = jwt.getClaimAsString("name");
            String photo = jwt.getClaimAsString("picture");

            Boolean emailVerificado =
                    jwt.getClaimAsBoolean("email_verified");

            // 3. Verifica se o e-mail foi confirmado pelo Google
            if (!Boolean.TRUE.equals(emailVerificado)) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "O e-mail da conta Google não foi verificado."
                );
            }

            if (googleId == null || email == null) {
                throw new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Token Google não contém os dados necessários."
                );
            }

            // 4. Busca ou cadastra o usuário no MedUp
            return userService.buscarOuCriarUsuarioGoogle(
                    googleId,
                    email,
                    name,
                    photo
            );

        } catch (JwtException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Token Google inválido ou expirado."
            );
        }
    }
}
