package com.devcore.medup.services;

import com.devcore.medup.repositories.UserRepository;
import com.devcore.medup.dtos.reponse.UserResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import lombok.RequiredArgsConstructor;
@Service @RequiredArgsConstructor @Transactional
public class ProfilePhotoService {
    private final UserRepository users;
    private final UserService profiles;
    private final ImageStorageService images;
    public UserResponseDTO change(String email, MultipartFile file) {
        var user = users.lockByEmail(email).orElseThrow(()->new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED));
        var old = user.getPhoto();
        user.setPhoto(file == null ? null : images.upload(file,"profiles"));
        var response = profiles.profile(users.save(user));
        images.deleteAfterCommit(old);
        return response;
    }
}
