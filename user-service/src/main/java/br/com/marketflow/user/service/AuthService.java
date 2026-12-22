package br.com.marketflow.user.service;

import br.com.marketflow.user.dto.RegisterRequestDTO;
import br.com.marketflow.user.dto.UserResponseDTO;
import br.com.marketflow.user.entity.Role;
import br.com.marketflow.user.entity.User;
import br.com.marketflow.user.exception.EmailAlreadyRegisteredException;
import br.com.marketflow.user.repository.UserRepository;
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

    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        var email = request.email().trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email))
            throw new EmailAlreadyRegisteredException();

        var passwordHash = passwordEncoder.encode(request.password());
        var user = new User(request.name().trim(), email, passwordHash, Role.CUSTOMER);

        return UserResponseDTO.from(userRepository.save(user));
    }

}