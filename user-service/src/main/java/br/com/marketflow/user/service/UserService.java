package br.com.marketflow.user.service;

import br.com.marketflow.user.dto.ChangePasswordRequestDTO;
import br.com.marketflow.user.dto.UpdateAccountRequestDTO;
import br.com.marketflow.user.dto.UserResponseDTO;
import br.com.marketflow.user.entity.Role;
import br.com.marketflow.user.entity.User;
import br.com.marketflow.user.exception.AdminCannotBeDeactivatedException;
import br.com.marketflow.user.exception.EmailAlreadyRegisteredException;
import br.com.marketflow.user.exception.IncorrectPasswordException;
import br.com.marketflow.user.exception.UserNotFoundException;
import br.com.marketflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {
        return userRepository
                .findById(id)
                .map(UserResponseDTO::from)
                .orElseThrow(UserNotFoundException::new);
    }

    @Transactional
    public UserResponseDTO updateAccount(Long id, UpdateAccountRequestDTO request) {
        var user = findUser(id);
        
        var email = request.email().trim().toLowerCase(Locale.ROOT);

        if (!email.equals(user.getEmail()) && userRepository.existsByEmail(email))
            throw new EmailAlreadyRegisteredException();

        user.updateDetails(request.name().trim(), email);

        return UserResponseDTO.from(user);
    }

    @Transactional
    public void changePassword(Long id, ChangePasswordRequestDTO request) {
        var user = findUser(id);

        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash()))
            throw new IncorrectPasswordException();

        user.changePassword(passwordEncoder.encode(request.newPassword()));
    }

    @Transactional
    public void deactivateAccount(Long id) {
        var user = findUser(id);

        if (user.getRole() == Role.ADMIN)
            throw new AdminCannotBeDeactivatedException();

        user.deactivate();
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(UserNotFoundException::new);
    }

}