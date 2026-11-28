package com.devcore.medup.controllers;

import com.devcore.medup.services.GoogleAuthService;
import com.devcore.medup.dtos.request.GoogleLoginDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
@RestController @RequiredArgsConstructor
public class GoogleAuthController {
    private final GoogleAuthService service;
    @PostMapping("/api/auth/google") public String login(@Valid @RequestBody GoogleLoginDTO dto) {return service.login(dto.idToken());}
}
