package com.devcore.medup.controllers;

import com.devcore.medup.entities.UserEntity;
import com.devcore.medup.repositories.UserRepository;
import com.devcore.medup.repositories.HospitaisRepository;
import com.devcore.medup.repositories.ConvenioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/usuario/me")
@RequiredArgsConstructor
@Transactional
public class PreferenciasController {
    private final UserRepository usuarios;
    private final HospitaisRepository hospitais;
    private final ConvenioRepository convenios;

    public record Preferencias(List<UUID> favoritos, UUID convenioId) {}

    private UserEntity usuario(Authentication auth) {
        return usuarios.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }
    private Preferencias dados(UserEntity user) {
        return new Preferencias(user.getFavoritos().stream().map(h -> h.getId()).toList(),
                user.getConvenio() == null ? null : user.getConvenio().getId());
    }
    @GetMapping("/preferencias")
    public Preferencias buscar(Authentication auth) { return dados(usuario(auth)); }

    @PutMapping("/favoritos/{id}")
    public Preferencias favoritar(@PathVariable UUID id, Authentication auth) {
        UserEntity user = usuario(auth);
        var hospital = hospitais.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        user.getFavoritos().add(hospital);
        return dados(user);
    }
    @DeleteMapping("/favoritos/{id}")
    public Preferencias desfavoritar(@PathVariable UUID id, Authentication auth) {
        UserEntity user = usuario(auth);
        user.getFavoritos().removeIf(h -> id.equals(h.getId()));
        return dados(user);
    }
    @PutMapping("/convenio/{id}")
    public Preferencias selecionar(@PathVariable UUID id, Authentication auth) {
        UserEntity user = usuario(auth);
        user.setConvenio(convenios.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return dados(user);
    }
    @DeleteMapping("/convenio")
    public Preferencias remover(Authentication auth) {
        UserEntity user = usuario(auth);
        user.setConvenio(null);
        return dados(user);
    }
}
