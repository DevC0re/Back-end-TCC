package com.devcore.medup.entities;

import com.devcore.medup.enums.Roles;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.EqualsAndHashCode;
import lombok.ToString;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.constraints.Email;
import lombok.Data;
import org.hibernate.validator.constraints.br.CPF;

import java.util.UUID;

@Entity
@org.hibernate.annotations.DynamicUpdate
@Data
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;
    private String name;
    @Column(unique = true)
    private String email;
    @Column(unique = true)
    private String cpf;
    @JsonIgnore
    private String password;
    @Enumerated(EnumType.STRING)
    private Roles roles;
    private String photo;
    @JsonIgnore @Column(unique = true) private String googleId;
    @JsonIgnore @Column(nullable = false, columnDefinition = "bigint default 0")
    private long sessionVersion;

    // Clientes já cadastrados permanecem ativos; novos cadastros são explicitamente inativos.
    // Ver README-INTEGRACAO.md para migração dos registros existentes.
    @Column(nullable = false, columnDefinition = "boolean default true")
    private boolean active = true;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @ManyToMany
    @JoinTable(name = "usuario_hospital_favorito",
            joinColumns = @JoinColumn(name = "usuario_id"),
            inverseJoinColumns = @JoinColumn(name = "hospital_id"))
    private java.util.Set<HospitaisEntity> favoritos = new java.util.HashSet<>();

    @ManyToOne
    @JoinColumn(name = "convenio_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    @lombok.ToString.Exclude
    @lombok.EqualsAndHashCode.Exclude
    private ConvenioEntity convenio;

    @JsonIgnore
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EnderecoEntity> enderecos = new ArrayList<>();
}
