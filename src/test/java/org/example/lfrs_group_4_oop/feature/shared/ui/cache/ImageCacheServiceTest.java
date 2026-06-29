package org.example.lfrs_group_4_oop.feature.shared.ui.cache;

import javafx.scene.image.WritableImage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImageCacheServiceTest {

    @BeforeEach
    void setUp() {
        ImageCacheService.invalidate();
    }

    @Test
    void imageCache_WorksCorrectly() {
        WritableImage image = new WritableImage(1, 1);

        ImageCacheService.put("file:test.png", image);

        assertEquals(image, ImageCacheService.get("file:test.png").orElseThrow());

        ImageCacheService.invalidate();

        assertTrue(ImageCacheService.get("file:test.png").isEmpty());
    }
}
