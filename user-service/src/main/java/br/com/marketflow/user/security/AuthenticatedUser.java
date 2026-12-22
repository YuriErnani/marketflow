package br.com.marketflow.user.security;

import br.com.marketflow.user.entity.Role;

public record AuthenticatedUser(

        Long id,
        Role role

) {}