package br.com.marketflow.user.dto;

import br.com.marketflow.user.validation.MaxBytes;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank
        @Email
        String email,

        @NotBlank
        @MaxBytes(72)
        String password

) {}