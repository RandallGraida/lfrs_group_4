package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.validator.UserValidator;

/**
 * Handles business logic and validation for Users.
 */
public class UserModel extends BaseModel {

    public static final String ROLE_ADMIN = "Administrator";
    public static final String ROLE_USER = "Standard User";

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
}
