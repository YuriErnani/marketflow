package br.com.marketflow.user.security;

import br.com.marketflow.user.entity.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;

@Service
public class TokenService {

    private static final String ISSUER = "marketflow";
    private static final Duration VALIDITY = Duration.ofHours(2);

    private final Algorithm algorithm;

    public TokenService(@Value("${api.security.jwt.secret}") String secret) {
        this.algorithm = Algorithm.HMAC256(secret);
    }

    public String generateToken(User user) {
        var now = Instant.now();

        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(user.getId().toString())
                .withClaim("role", user.getRole().name())
                .withIssuedAt(now)
                .withExpiresAt(now.plus(VALIDITY))
                .sign(algorithm);
    }

}