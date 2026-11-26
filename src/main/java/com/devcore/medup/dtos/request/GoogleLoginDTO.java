package com.devcore.medup.dtos.request;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;

@Data
public class GoogleLoginDTO {

    @NotBlank(message = "O Google ID Token é obrigatório")
    private String idToken;

}