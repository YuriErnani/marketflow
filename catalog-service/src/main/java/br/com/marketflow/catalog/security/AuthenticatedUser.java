package br.com.marketflow.catalog.security;

public record AuthenticatedUser(

        Long id,
        Role role

) {}