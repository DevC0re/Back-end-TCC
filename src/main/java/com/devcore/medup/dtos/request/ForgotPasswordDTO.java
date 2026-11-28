package com.devcore.medup.dtos.request;

import jakarta.validation.constraints.*;
public record ForgotPasswordDTO(@NotBlank @Email @Size(max=255) String email) {}
