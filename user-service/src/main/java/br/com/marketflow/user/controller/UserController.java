package br.com.marketflow.user.controller;

import br.com.marketflow.user.dto.UserResponseDTO;
import br.com.marketflow.user.security.AuthenticatedUser;
import br.com.marketflow.user.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public UserResponseDTO getMyAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        return userService.findById(user.id());
    }

}