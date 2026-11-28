package com.devcore.medup.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.*;

@Entity
@Data
public class ConvenioEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    private String name;
    @ElementCollection
    @CollectionTable(
            name = "convenio_entity_hospitais_aceitos",
            joinColumns = @JoinColumn(name = "convenio_entity_id")
    )
    @Column(name = "hospitais_aceitos")
    private List<String> hospitaisAceitos = new ArrayList<>();
    @Column(unique = true)
    private String cnpj;

    @ManyToMany
    @JoinTable(
            name = "convenio_has_hospital",
            joinColumns = @JoinColumn(name = "convenio_id"),
            inverseJoinColumns = @JoinColumn(name = "hospital_id")
    )
    @com.fasterxml.jackson.annotation.JsonIgnore
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private Set<HospitaisEntity> hospitais = new HashSet<>();

    @OneToMany(mappedBy = "convenio")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private List<UserEntity> usuarios = new ArrayList<>();
}