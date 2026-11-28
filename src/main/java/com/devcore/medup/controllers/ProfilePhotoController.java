package com.devcore.medup.controllers;

import com.devcore.medup.services.ProfilePhotoService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;
@RestController @RequestMapping("/usuario/me/foto") @RequiredArgsConstructor
public class ProfilePhotoController {
    private final ProfilePhotoService service;
    @PutMapping(consumes="multipart/form-data") public Object upload(@RequestParam("file") MultipartFile file,Authentication auth) { return service.change(auth.getName(),file); }
    @DeleteMapping public Object remove(Authentication auth) { return service.change(auth.getName(),null); }
}
