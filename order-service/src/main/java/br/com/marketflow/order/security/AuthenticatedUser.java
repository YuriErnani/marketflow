package br.com.marketflow.order.security;

public record AuthenticatedUser(

        Long id,
        Role role

) {}
