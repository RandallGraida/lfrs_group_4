package org.example.lfrs_group_4_oop.architecture;

import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("regression")
class FeatureFacadeWiringTest {

    @Test
    void sceneManagerComposesFeaturePackageFacades() throws Exception {
        assertFeaturePackage("userModel");
        assertFeaturePackage("itemModel");
        assertFeaturePackage("reportService");
        assertFeaturePackage("itemDataAggregator");
    }

    private void assertFeaturePackage(String fieldName) throws Exception {
        Field field = SceneManager.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        Object value = field.get(null);
        assertTrue(value.getClass().getPackageName().startsWith("org.example.lfrs_group_4_oop.feature."),
                () -> "Expected feature-package facade for " + fieldName + ", got " + value.getClass().getName());
    }
}
