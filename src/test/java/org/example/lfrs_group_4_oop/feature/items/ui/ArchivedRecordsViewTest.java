package org.example.lfrs_group_4_oop.feature.items.ui;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ArchivedRecordsViewTest {

    @Test
    void archivedRecordsHeaderContainsCompleteNavigationAndAvatar() throws IOException {
        String fxml = loadFxml();

        for (String id : new String[]{
                "navDashboard", "navMyReports", "navArchived", "navReport",
                "navGallery", "navMap", "navAvatarContainer", "headerAvatar"
        }) {
            assertTrue(fxml.contains("fx:id=\"" + id + "\""), "Missing header control: " + id);
        }
        assertTrue(fxml.contains("text=\"Archived Records\" styleClass=\"nav-link, active\""));
        assertTrue(fxml.contains("Polytechnic_University_of_the_Philippines.svg.png"));
        assertTrue(fxml.contains("onAction=\"#onGalleryClick\""));
        assertTrue(fxml.contains("onAction=\"#onMapClick\""));
        assertTrue(fxml.contains("onMouseClicked=\"#onProfileClick\""));
    }

    @Test
    void archivedRecordsTableMatchesDashboardStructure() throws IOException {
        String fxml = loadFxml();

        assertTrue(fxml.contains("stylesheets=\"@../../styles/table.css\""));
        assertTrue(fxml.contains("fx:constant=\"CONSTRAINED_RESIZE_POLICY\""));
        assertTrue(fxml.contains("text=\"No records found.\""));
        assertTrue(fxml.contains("prefHeight=\"350.0\""));

        for (String column : new String[]{
                "Title", "Category", "Location", "Reported By", "Date Reported"
        }) {
            assertTrue(fxml.contains("text=\"" + column + "\""), "Missing archive column: " + column);
        }
        assertTrue(!fxml.contains("text=\"Archived At\""));

        for (String id : new String[]{
                "pageSizeComboBox", "firstPageButton", "prevPageButton",
                "pageLabel", "nextPageButton", "lastPageButton", "totalItemsLabel"
        }) {
            assertTrue(fxml.contains("fx:id=\"" + id + "\""), "Missing pagination control: " + id);
        }
    }

    private String loadFxml() throws IOException {
        try (InputStream stream = getClass().getResourceAsStream(
                "/org/example/lfrs_group_4_oop/fxml/archive/ArchivedRecords.fxml")) {
            if (stream == null) {
                throw new IOException("ArchivedRecords.fxml was not found");
            }
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
