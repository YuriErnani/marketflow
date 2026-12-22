package br.com.marketflow.inventory.security;

public record AuthenticatedUser(

        Long id,
        Role role

) {}