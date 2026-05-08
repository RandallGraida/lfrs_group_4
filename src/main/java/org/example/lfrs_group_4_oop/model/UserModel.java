package org.example.lfrs_group_4_oop.model;

import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.example.lfrs_group_4_oop.repository.UserRepository;
import org.example.lfrs_group_4_oop.validator.UserValidator;

/**
 * Service-layer model for managing User-related business logic and security rules.
 * 
 * <p>This model handles user registration, role validation, and ensures data integrity
 * by coordinating between the UI controllers, validation logic, and the persistence layer.</p>
 */
public class UserModel extends BaseModel {

    /** Standard application roles */
    public static final String ROLE_ADMIN = "Administrator";
    public static final String ROLE_USER = "Standard User";

    private final UserRepository userRepository;

    /**
     * Constructs a new UserModel with the required repository dependency.
     * 
     * @param userRepository The repository used for user data persistence and queries.
     */
    public UserModel(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Validates the format and requirements of a user's email address.
     * 
     * @param email The email address to validate.
     * @throws ValidationException if the email format is invalid or empty.
     */
    public void validateEmail(String email) {
        UserValidator.validateEmail(email);
    }

    /**
     * Validates that the provided role matches a recognized system role.
     * 
     * @param role The role name to validate.
     * @throws ValidationException if the role is null or not in the allowed set.
     */
    public void validateRole(String role) {
        UserValidator.validateRole(role);
    }

    /**
     * Registers a new user in the system after enforcing business rules.
     * 
     * <p>Business Rules:
     * <ul>
     *   <li>Email must follow a valid format.</li>
     *   <li>Role must be a recognized system role.</li>
     *   <li><b>Uniqueness:</b> The email address must not already exist in the database.</li>
     * </ul>
     * </p>
     * 
     * @param user The user entity to register.
     * @throws ValidationException if any business rule or validation check fails.
     */
    public void registerUser(User user) {
        // Enforce input validation first
        validateEmail(user.getEmail());
        validateRole(user.getRole());

        // Enforce uniqueness constraint at the business level
        if (userRepository.findByEmail(user.getEmail()) != null) {
            throw new ValidationException("A user with this email already exists.");
        }

        // Persist to database
        userRepository.save(user);
    }
}
