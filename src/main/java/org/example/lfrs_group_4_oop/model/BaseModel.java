package org.example.lfrs_group_4_oop.model;

/**
 * Abstract base class for all business models in the application.
 * 
 * <p>This class serves as a foundation for implementing business logic layers,
 * providing common utility methods and ensuring a consistent structure across
 * all models. It acts as a bridge between the Controller layer and the Data 
 * Access (Repository) layer.</p>
 */
public abstract class BaseModel {

    /**
     * Utility method to check if a string is null, empty, or consists only of whitespace.
     * 
     * <p>This method is frequently used across models to perform initial sanity checks
     * on user input before delegating to specific validator classes.</p>
     * 
     * @param str The string to evaluate.
     * @return {@code true} if the string is null, empty, or blank; {@code false} otherwise.
     */
    protected boolean isNullOrBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
