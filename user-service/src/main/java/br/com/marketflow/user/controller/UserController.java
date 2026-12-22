package br.com.marketflow.user.controller;

import br.com.marketflow.user.dto.ChangePasswordRequestDTO;
import br.com.marketflow.user.dto.UpdateAccountRequestDTO;
import br.com.marketflow.user.dto.UserResponseDTO;
import br.com.marketflow.user.security.AuthenticatedUser;
import br.com.marketflow.user.service.UserService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@Tag(name = "My Account", description = "Account of the authenticated user")
@RestController
@RequestMapping("/api/v1/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public UserResponseDTO getMyAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        return userService.findById(user.id());
    }

    @PutMapping
    public UserResponseDTO updateMyAccount(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody UpdateAccountRequestDTO request) {
        return userService.updateAccount(user.id(), request);
    }

    @PutMapping("/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeMyPassword(@AuthenticationPrincipal AuthenticatedUser user, @Valid @RequestBody ChangePasswordRequestDTO request) {
        userService.changePassword(user.id(), request);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateMyAccount(@AuthenticationPrincipal AuthenticatedUser user) {
        userService.deactivateAccount(user.id());
    }

}