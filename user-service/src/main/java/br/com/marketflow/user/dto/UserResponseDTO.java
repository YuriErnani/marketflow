package br.com.marketflow.user.dto;

import br.com.marketflow.user.entity.Role;
import br.com.marketflow.user.entity.User;

public record UserResponseDTO(
        Long id,
        String name,
        String email,
        Role role
) {

    public static UserResponseDTO from(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getRole()
        );
    }

}