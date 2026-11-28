package com.devcore.medup.services;

import com.devcore.medup.entities.*;
import com.devcore.medup.repositories.CommentsRepository;
import com.devcore.medup.dtos.reponse.CommentPhotoResponseDTO;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import lombok.RequiredArgsConstructor;
import java.util.*;
@Service @RequiredArgsConstructor @Transactional
public class CommentPhotoService {
    private final CommentsRepository comments;
    private final ImageStorageService images;
    private boolean author(Comments c,Authentication a) { return c.getUsersId().getEmail().equalsIgnoreCase(a.getName()); }
    private boolean admin(Authentication a) { return a.getAuthorities().stream().anyMatch(x->x.getAuthority().equals("ROLE_ADMIN")); }
    private Comments get(UUID id) { return comments.lockById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND)); }
    public List<CommentPhotoResponseDTO> map(Comments c) { return c.getPhotos().stream().map(p->new CommentPhotoResponseDTO(p.getId(),images.url(p.getPhotoUrl()))).toList(); }
    public List<CommentPhotoResponseDTO> list(UUID id,Authentication a) { var c=get(id); if(c.getStatus()!=com.devcore.medup.enums.StatusEnum.APPROVED && !author(c,a)&&!admin(a)) throw new ResponseStatusException(HttpStatus.FORBIDDEN); return map(c); }
    public List<CommentPhotoResponseDTO> add(UUID id,MultipartFile file,String uploadId,Authentication a) {
        var c=get(id); if(!author(c,a)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        if(uploadId!=null && !uploadId.matches("[A-Za-z0-9_-]{1,80}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Identificador inválido.");
        if(uploadId!=null && c.getPhotos().stream().anyMatch(p->uploadId.equals(p.getUploadId()))) return map(c);
        if(c.getPhotos().size()>=3) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Limite de três fotos.");
        var p=new CommentPhotoEntity(); p.setComment(c); p.setUploadId(uploadId); p.setPhotoUrl(images.upload(file,"reviews")); c.getPhotos().add(p); comments.saveAndFlush(c); return map(c);
    }
    public void remove(UUID id,UUID photoId,Authentication a) {
        var c=get(id); if(!author(c,a)&&!admin(a)) throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        var p=c.getPhotos().stream().filter(x->photoId.equals(x.getId())).findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        c.getPhotos().remove(p); images.deleteAfterCommit(p.getPhotoUrl());
    }
}
