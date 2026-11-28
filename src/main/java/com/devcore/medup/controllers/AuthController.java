package com.devcore.medup.controllers;

import com.devcore.medup.dtos.request.LoginDTO;
import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.services.JwtService;
import com.devcore.medup.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final JwtService jwtService;
    private final AuthenticationManager authManager;
    private final UserService userService;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;

    public AuthController(JwtService jwtService,
                          AuthenticationManager authManager,
                          UserService userService, org.springframework.security.crypto.password.PasswordEncoder encoder) {
        this.jwtService = jwtService;
        this.authManager = authManager;
        this.userService = userService; this.encoder=encoder;
    }

    @PostMapping("/login")
    public String login(@RequestBody LoginDTO loginDTO) {
        authManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getEmail(),
                        loginDTO.getSenha()
                )
        );
        UserEntity user = userService.buscarPorEmail(loginDTO.getEmail());
        if(!user.isActive() || !encoder.matches(loginDTO.getSenha(),user.getPassword())) throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED);
        return jwtService.gerarToken(user.getEmail(), user.getId(),user.getSessionVersion());
    }
}
