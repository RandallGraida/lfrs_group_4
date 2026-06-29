package org.example.lfrs_group_4_oop.feature.items.api.validation;

import org.example.lfrs_group_4_oop.feature.shared.api.exception.ValidationException;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ItemValidatorTest {

    @Test
    public void testValidateTitle() {
        assertDoesNotThrow(() -> ItemValidator.validateTitle("Valid Title"));
        assertThrows(ValidationException.class, () -> ItemValidator.validateTitle(null));
        assertThrows(ValidationException.class, () -> ItemValidator.validateTitle(""));
        assertThrows(ValidationException.class, () -> ItemValidator.validateTitle("a".repeat(101)));
    }

    @Test
    public void testValidateDescription() {
        assertDoesNotThrow(() -> ItemValidator.validateDescription("Valid description"));
        assertThrows(ValidationException.class, () -> ItemValidator.validateDescription(null));
        assertThrows(ValidationException.class, () -> ItemValidator.validateDescription(""));
        assertThrows(ValidationException.class, () -> ItemValidator.validateDescription("   "));
    }

    @Test
    public void testValidateReportDate() {
        assertDoesNotThrow(() -> ItemValidator.validateReportDate(LocalDateTime.now()));
        assertDoesNotThrow(() -> ItemValidator.validateReportDate(LocalDateTime.now().minusDays(1)));
        assertDoesNotThrow(() -> ItemValidator.validateReportDate(LocalDateTime.now().plusHours(12))); // within 25h tolerance
        assertThrows(ValidationException.class, () -> ItemValidator.validateReportDate(LocalDateTime.now().plusDays(2))); // exceeds 25h tolerance
        assertThrows(ValidationException.class, () -> ItemValidator.validateReportDate(null));
    }
}
