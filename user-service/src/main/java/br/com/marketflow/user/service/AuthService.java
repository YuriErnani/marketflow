package br.com.marketflow.user.service;

import br.com.marketflow.user.dto.LoginRequestDTO;
import br.com.marketflow.user.dto.RegisterRequestDTO;
import br.com.marketflow.user.dto.TokenResponseDTO;
import br.com.marketflow.user.dto.UserResponseDTO;
import br.com.marketflow.user.entity.Role;
import br.com.marketflow.user.entity.User;
import br.com.marketflow.user.exception.EmailAlreadyRegisteredException;
import br.com.marketflow.user.exception.InvalidCredentialsException;
import br.com.marketflow.user.repository.UserRepository;
import br.com.marketflow.user.security.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        var email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email))
            throw new EmailAlreadyRegisteredException();

        var passwordHash = passwordEncoder.encode(request.password());

        var user = new User(request.name().trim(), email, passwordHash, Role.CUSTOMER);

        return UserResponseDTO.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public TokenResponseDTO login(LoginRequestDTO request) {
        var email = request.email().trim().toLowerCase(Locale.ROOT);

        var user = userRepository.findByEmail(email)
                .orElseThrow(InvalidCredentialsException::new);

        if (!user.isActive() || !passwordEncoder.matches(request.password(), user.getPasswordHash()))
            throw new InvalidCredentialsException();

        return new TokenResponseDTO(tokenService.generateToken(user), "Bearer");
    }

}