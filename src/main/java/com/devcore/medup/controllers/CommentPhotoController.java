package com.devcore.medup.controllers;

import com.devcore.medup.services.CommentPhotoService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;
import java.util.UUID;
@RestController @RequestMapping("/comments/{id}/photos") @RequiredArgsConstructor
public class CommentPhotoController {
    private final CommentPhotoService service;
    @PostMapping(consumes="multipart/form-data") public Object add(@PathVariable UUID id,@RequestParam("file") MultipartFile file,@RequestParam(value="uploadId",required=false) String uploadId,Authentication a) {return service.add(id,file,uploadId,a);}
    @GetMapping public Object list(@PathVariable UUID id,Authentication a) {return service.list(id,a);}
    @DeleteMapping("/{photoId}") public void remove(@PathVariable UUID id,@PathVariable UUID photoId,Authentication a) {service.remove(id,photoId,a);}
}
