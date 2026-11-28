package com.devcore.medup.dtos.request;

import jakarta.validation.constraints.*;
public record GoogleLoginDTO(@NotBlank @Size(max=10000) String idToken) {}
