package org.example.lfrs_group_4_oop.feature.items.ui;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemDetailViewTest {

    @Test
    void itemDetailUsesSharedHeaderAndBackNavigation() throws IOException {
        try (InputStream stream = getClass().getResourceAsStream(
                "/org/example/lfrs_group_4_oop/fxml/item/ItemDetail.fxml")) {
            if (stream == null) {
                throw new IOException("ItemDetail.fxml was not found");
            }
            String fxml = new String(stream.readAllBytes(), StandardCharsets.UTF_8);

            assertTrue(fxml.contains("fx:id=\"navArchived\""));
            assertTrue(fxml.contains("fx:id=\"navDashboard\""));
            assertTrue(fxml.contains("onAction=\"#onArchivedClick\""));
            assertTrue(fxml.contains("text=\"Archived Records\""));
            assertTrue(fxml.contains("managed=\"false\" visible=\"false\""));
            assertTrue(fxml.contains("onAction=\"#onBackClick\""));
            assertTrue(fxml.contains("text=\"Back\""));
        }
    }
}
