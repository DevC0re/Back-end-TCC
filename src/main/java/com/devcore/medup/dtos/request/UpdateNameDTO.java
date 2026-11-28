package com.devcore.medup.dtos.request;

import jakarta.validation.constraints.*;
public record UpdateNameDTO(@NotBlank @Size(max=255) String name) {}
