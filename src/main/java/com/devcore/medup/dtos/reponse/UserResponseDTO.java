package com.devcore.medup.dtos.reponse;

import java.util.UUID;
import com.devcore.medup.enums.Roles;
public record UserResponseDTO(UUID id, String name, String email, String cpf, Roles roles, String photo) {}
