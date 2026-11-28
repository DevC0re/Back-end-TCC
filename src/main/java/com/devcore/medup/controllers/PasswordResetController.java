package com.devcore.medup.controllers;

import com.devcore.medup.services.PasswordResetService;
import com.devcore.medup.dtos.request.*;
import com.devcore.medup.dtos.reponse.ResetTokenResponseDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
@RestController @RequestMapping("/api/auth") @RequiredArgsConstructor
public class PasswordResetController {
    private final PasswordResetService service;
    @PostMapping("/esqueci-senha") public String request(@Valid @RequestBody ForgotPasswordDTO dto) {service.request(dto.email());return "Se a conta existir, enviaremos um código.";}
    @PostMapping("/validar-codigo") public ResetTokenResponseDTO verify(@Valid @RequestBody VerifyResetCodeDTO dto) {return new ResetTokenResponseDTO(service.verify(dto.email(),dto.codigo()));}
    @PostMapping("/redefinir-senha") public String reset(@Valid @RequestBody ResetPasswordDTO dto) {service.reset(dto.resetToken(),dto.novaSenha());return "Senha redefinida.";}
}
