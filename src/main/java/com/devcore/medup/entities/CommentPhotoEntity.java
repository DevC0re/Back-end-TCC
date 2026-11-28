package com.devcore.medup.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.util.UUID;
@Entity @Table(name="comment_photos") @Getter @Setter
public class CommentPhotoEntity {
    @Id @GeneratedValue(strategy=GenerationType.UUID) private UUID id;
    @Column(nullable=false) private String photoUrl;
    @Column(length=80) private String uploadId;
    @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="comment_id",nullable=false) private Comments comment;
}
