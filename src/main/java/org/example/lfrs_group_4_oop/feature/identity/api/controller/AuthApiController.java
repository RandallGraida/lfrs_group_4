package org.example.lfrs_group_4_oop.feature.identity.api.controller;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.identity.api.dto.AuthSessionResponse;
import org.example.lfrs_group_4_oop.feature.identity.api.support.AuthTokenService;
import org.example.lfrs_group_4_oop.feature.identity.api.support.PasswordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final UserModel userModel;
    private final AuthTokenService authTokenService = new AuthTokenService();
    private final PasswordService passwordService = new PasswordService();

    public AuthApiController(UserModel userModel) {
        this.userModel = userModel;
    }

    @PostMapping("/login")
    public ResponseEntity<AuthSessionResponse> login(@RequestBody LoginRequest request) {
        try {
            User user = userModel.authenticate(request.email());
            if (user != null && passwordService.matches(request.password(), user.getPassword())) {
                return ResponseEntity.ok(new AuthSessionResponse(user, authTokenService.issueToken(user)));
            }
            return ResponseEntity.status(401).build();
        } catch (Exception _) {
            return ResponseEntity.status(401).build();
        }
    }

    @PostMapping("/signup")
    public ResponseEntity<AuthSessionResponse> signup(@RequestBody User user) {
        try {
            user.setRole(UserModel.ROLE_USER);
            user.setPassword(passwordService.encode(user.getPassword()));
            userModel.registerUser(user);
            return ResponseEntity.ok(new AuthSessionResponse(user, authTokenService.issueToken(user)));
        } catch (Exception _) {
            return ResponseEntity.badRequest().build();
        }
    }

    public record LoginRequest(String email, String password) {}
}
