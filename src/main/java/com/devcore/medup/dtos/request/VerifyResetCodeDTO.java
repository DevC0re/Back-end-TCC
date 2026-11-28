package com.devcore.medup.dtos.request;

import jakarta.validation.constraints.*;
public record VerifyResetCodeDTO(@NotBlank @Email @Size(max=255) String email,@NotBlank @Pattern(regexp="[0-9]{6}") String codigo) {}
