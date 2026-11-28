package com.devcore.medup.dtos.request;

import jakarta.validation.constraints.*;
public record ResetPasswordDTO(@NotBlank @Size(max=100) String resetToken,@NotBlank @Size(min=8,max=16) String novaSenha) {}
