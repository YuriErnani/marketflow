package br.com.marketflow.user.service;

import br.com.marketflow.user.dto.UserResponseDTO;
import br.com.marketflow.user.exception.UserNotFoundException;
import br.com.marketflow.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponseDTO findById(Long id) {
        return userRepository
                .findById(id)
                .map(UserResponseDTO::from)
                .orElseThrow(UserNotFoundException::new);
    }

}