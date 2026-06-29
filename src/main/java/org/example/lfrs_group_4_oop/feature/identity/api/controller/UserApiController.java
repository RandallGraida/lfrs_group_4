package org.example.lfrs_group_4_oop.feature.identity.api.controller;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserApiController {

    private final UserModel userModel;

    public UserApiController(UserModel userModel) {
        this.userModel = userModel;
    }

    @PutMapping("/profile")
    public ResponseEntity<User> updateProfile(@RequestBody User user) {
        try {
            userModel.updateProfile(user);
            return ResponseEntity.ok(user);
        } catch (Exception _) {
            return ResponseEntity.badRequest().build();
        }
    }

    @GetMapping("/by-email")
    public ResponseEntity<User> getUserByEmail(@RequestParam String email) {
        try {
            User user = userModel.authenticate(email);
            return ResponseEntity.ok(user);
        } catch (Exception _) {
            return ResponseEntity.notFound().build();
        }
    }
}
