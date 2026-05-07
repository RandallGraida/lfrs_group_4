package org.example.lfrs_group_4_oop.validator;

import org.example.lfrs_group_4_oop.exception.ValidationException;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

public class ItemValidatorTest {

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
        assertThrows(ValidationException.class, () -> ItemValidator.validateReportDate(LocalDateTime.now().plusDays(1)));
        assertThrows(ValidationException.class, () -> ItemValidator.validateReportDate(null));
    }
}
