package org.example.lfrs_group_4_oop.model;

/**
 * Abstract base class for all model/service classes.
 * Provides common utility methods for validation.
 */
public abstract class BaseModel {

    /**
     * Checks if a string is null or blank.
     * @param str The string to check.
     * @return true if the string is null or blank, false otherwise.
     */
    protected boolean isNullOrBlank(String str) {
        return str == null || str.trim().isEmpty();
    }
}
