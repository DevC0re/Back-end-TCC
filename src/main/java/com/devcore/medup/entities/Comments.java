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

    @Column(length = 1000)
    private String comments;

    private Integer atendimento;
    private Integer estrutura;
    private Integer limpeza;
    private Integer organizacao;

    @Enumerated(EnumType.STRING)
    private StatusEnum status;
   
    @Enumerated(EnumType.STRING)
    private AssessmentEnum assessment;
   
    private LocalDate date;

    @ManyToOne
    private UserEntity usersId;

    @ManyToOne
    private HospitaisEntity hospitalsId;
    @OneToMany(mappedBy="comment",cascade=CascadeType.ALL,orphanRemoval=true)
    private java.util.List<CommentPhotoEntity> photos = new java.util.ArrayList<>();
}