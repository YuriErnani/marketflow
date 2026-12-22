package br.com.marketflow.user.config;

import br.com.marketflow.user.entity.Role;
import br.com.marketflow.user.entity.User;
import br.com.marketflow.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Slf4j
@Component
public class AdminInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder, @Value("${api.admin.email}") String email, @Value("${api.admin.password}") String password) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank())
            return;

        var normalizedEmail = email.trim().toLowerCase(Locale.ROOT);

        if (userRepository.existsByRole(Role.ADMIN) || userRepository.existsByEmail(normalizedEmail))
            return;

        var admin = new User("Administrator", normalizedEmail, passwordEncoder.encode(password), Role.ADMIN);

        userRepository.save(admin);

        log.info("Administrator account created for {}.", normalizedEmail);
    }

}