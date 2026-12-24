package br.com.marketflow.payment.security;

public record AuthenticatedUser(

        Long id,
        Role role

) {}