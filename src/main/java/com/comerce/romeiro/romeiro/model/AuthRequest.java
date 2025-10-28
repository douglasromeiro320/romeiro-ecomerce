package com.comerce.romeiro.romeiro.model;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthRequest {
    @NotBlank(message = "O nome de usuário não pode ser vazio.")
    private String username;
    @NotBlank(message = "A senha não pode ser vazia.")
    private String password;
}