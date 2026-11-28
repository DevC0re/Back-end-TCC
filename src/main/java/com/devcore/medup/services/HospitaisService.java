package com.devcore.medup.services;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devcore.medup.dtos.request.HospitaisRsqDto;
import com.devcore.medup.dtos.reponse.HospitaisRpsDto;
import com.devcore.medup.entities.HospitaisEntity;
import com.devcore.medup.repositories.HospitaisRepository;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class HospitaisService {

    private final HospitaisRepository repository;
    private final EnderecoService enderecoService;
    private final com.devcore.medup.repositories.AvaliacaoEspecialidadeRepository avaliacoes;
    private final com.devcore.medup.repositories.UserRepository usuarios;

    public HospitaisRpsDto saveHospitais(HospitaisRsqDto request) {
        HospitaisEntity hospitais = new HospitaisEntity();
        hospitais.setName(request.getName());
        hospitais.setAddress(request.getAddress());
        hospitais.setPhone(request.getPhone());
        hospitais.setCnpj(request.getCnpj());
        hospitais.setEmail(request.getEmail());
        hospitais.setPhoto(request.getPhoto());

        repository.save(hospitais);
        if (request.getEndereco() != null) {
            enderecoService.salvarHospital(hospitais.getId(), request.getEndereco());
        }
        return convertByRpsDto(hospitais);
    }

    public HospitaisRpsDto searchById(UUID id) {
        HospitaisEntity hospitais = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hospital não encontrado com ID: " + id));

        return convertByRpsDto(hospitais);
    }

    public List<HospitaisRpsDto> listAll() {
        return repository.findAll()
                .stream()
                .map(this::convertByRpsDto)
                .collect(Collectors.toList());
    }

    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Hospital não encontrado com ID: " + id);
        }
        usuarios.findAll().forEach(u -> u.getFavoritos().removeIf(h -> id.equals(h.getId())));
        repository.deleteById(id);
    }

    private HospitaisRpsDto convertByRpsDto(HospitaisEntity hospitais) {
        HospitaisRpsDto response = new HospitaisRpsDto();
        response.setId(hospitais.getId());
        response.setName(hospitais.getName());
        response.setAddress(hospitais.getAddress());
        response.setEndereco(enderecoService.buscarHospitalOuNulo(hospitais.getId()));
        response.setPhone(hospitais.getPhone());
        response.setCnpj(hospitais.getCnpj());
        response.setEmail(hospitais.getEmail());
        response.setPhoto(hospitais.getPhoto());
        response.setEspecialidadesAvaliadas(avaliacoes.findByHospitalId(hospitais.getId()).stream()
                .map(a -> a.getEspecialidade().getNome()).distinct().sorted().toList());
        return response;
    }
}