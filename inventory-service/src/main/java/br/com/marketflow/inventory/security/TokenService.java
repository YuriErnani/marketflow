package br.com.marketflow.inventory.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TokenService {

    private static final String ISSUER = "marketflow";

    private final Algorithm algorithm;

    public TokenService(@Value("${api.security.jwt.secret}") String secret) {
        this.algorithm = Algorithm.HMAC256(secret);
    }

    public Optional<AuthenticatedUser> validateToken(String token) {
        try {
            var jwt = JWT
                    .require(algorithm)
                    .withIssuer(ISSUER)
                    .build()
                    .verify(token);

            var role = jwt.getClaim("role").asString();

            if (role == null)
                return Optional.empty();

            return Optional.of(new AuthenticatedUser(Long.valueOf(jwt.getSubject()), Role.valueOf(role)));
        } catch (JWTVerificationException | IllegalArgumentException e) {
            return Optional.empty();
        }
    }

}