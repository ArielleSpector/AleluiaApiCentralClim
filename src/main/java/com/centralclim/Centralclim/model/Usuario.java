package com.centralclim.Centralclim.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

@Entity
@Table(name = "usuarios")

public class Usuario {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String email;
    private String senha;

    @Enumerated(EnumType.STRING)
    private Perfil perfil;

    // NOVOS CAMPOS PARA REGISTRO/VERIFICAÇÃO
    private String verificationCode; // O código de 6 dígitos para verificação
    private boolean enabled;         // Se a conta está habilitada (true/false)

    // CAMPOS PARA RECUPERAÇÃO DE SENHA (como discutido anteriormente)
    private String recoveryToken; // O token único (código)
    private LocalDateTime tokenExpirationDate; // Data/Hora que o token expira
}