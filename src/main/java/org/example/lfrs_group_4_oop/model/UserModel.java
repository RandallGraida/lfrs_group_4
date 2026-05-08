package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.repository.UserRepository;
import org.example.lfrs_group_4_oop.validator.UserValidator;

/**
 * Handles business logic and validation for Users.
 */
public class UserModel extends BaseModel {

    public static final String ROLE_ADMIN = "Administrator";
    public static final String ROLE_USER = "Standard User";

    private final UserRepository userRepository;

    public UserModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Validates an email format.
     */
    public void validateEmail(String email) {
        UserValidator.validateEmail(email);
    }

    /**
     * Validates a user role.
     */
    public void validateRole(String role) {
        UserValidator.validateRole(role);
    }

    /**
     * Registers a new user after applying business rules.
     * Rule: Check if email already exists.
     */
    public void registerUser(User user) {
        validateEmail(user.getEmail());
        validateRole(user.getRole());

        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw new ValidationException("A user with this email already exists.");
        }

        userRepository.save(user);
    }
}
