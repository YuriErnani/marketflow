package br.com.marketflow.user.dto;

import br.com.marketflow.user.validation.MaxBytes;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ChangePasswordRequestDTO(

        @NotBlank
        @MaxBytes(72)
        String currentPassword,

        @NotBlank
        @Size(min = 8)
        @MaxBytes(72)
        String newPassword

) {}