package com.devcore.medup.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;

import java.time.LocalDate;
import com.devcore.medup.enums.AssessmentEnum;
import com.devcore.medup.enums.StatusEnum;

@Entity
@Getter
@Setter
@Table(name = "comments")
public class Comments{

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID commentsId;

    private String comments;

    @Enumerated(EnumType.STRING)
    private StatusEnum status;
   
    @Enumerated(EnumType.STRING)
    private AssessmentEnum assessment;
   
    private LocalDate date;

    @ManyToOne
    private UserEntity usersId;

    @ManyToOne
    private HospitaisEntity hospitalsId;
}