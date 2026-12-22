package br.com.marketflow.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestDTO(

        @NotBlank
        String currentPassword,

        @NotBlank
        @Size(min = 8)
        String newPassword

) {}