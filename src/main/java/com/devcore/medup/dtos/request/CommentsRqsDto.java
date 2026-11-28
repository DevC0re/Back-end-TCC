package com.devcore.medup.dtos.request;

import com.devcore.medup.enums.AssessmentEnum;
import com.devcore.medup.enums.StatusEnum;
import java.time.LocalDate;
import java.util.UUID;

import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Data;
import jakarta.validation.constraints.Size;

@Data  
@NoArgsConstructor
@AllArgsConstructor
public class CommentsRqsDto {

    @jakarta.validation.constraints.NotBlank
    @Size(max=1000, message = "Comments must be between 1 and 1000 characters")
    private String comments;
    
    public StatusEnum status;
    
    @jakarta.validation.constraints.NotNull
    private AssessmentEnum assessment;

    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5)
    private Integer atendimento;
    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5)
    private Integer estrutura;
    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5)
    private Integer limpeza;
    @jakarta.validation.constraints.Min(1) @jakarta.validation.constraints.Max(5)
    private Integer organizacao;
    
    private LocalDate date;

    @jakarta.validation.constraints.NotNull
    private UUID hospitaisId;

    private UUID usersId;
}
