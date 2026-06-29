package org.example.lfrs_group_4_oop.feature.items.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Item;
import org.example.lfrs_group_4_oop.feature.items.api.domain.MapZone;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ItemRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ItemDetailControllerTest {

    private ItemDetailController itemDetailController;

    @Mock
    private ItemRepository itemRepository;

    private Label titleLabel;
    private Label descriptionLabel;
    private Label statusLabel;
    private VBox adminStatusBox;
    private ComboBox<String> adminStatusComboBox;
    private TextField adminTitleField;
    private TextArea adminDescriptionArea;
    private ComboBox<Category> adminCategoryComboBox;
    private ComboBox<MapZone> adminLocationComboBox;
    private Label adminSaveStatusLabel;
    private Label instructionTitle;
    private Label instructionBody;
    private VBox instructionBox;
    private StackPane imageContainer;
    private Button navDashboard;
    private Button navArchived;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException e) {
            latch.countDown();
        }
        latch.await();
    }

    @BeforeEach
    void setUp() throws Exception {
        itemDetailController = new ItemDetailController();

        titleLabel = new Label();
        descriptionLabel = new Label();
        statusLabel = new Label();
        adminStatusBox = new VBox();
        adminStatusComboBox = new ComboBox<>();
        adminTitleField = new TextField();
        adminDescriptionArea = new TextArea();
        adminCategoryComboBox = new ComboBox<>();
        adminLocationComboBox = new ComboBox<>();
        adminSaveStatusLabel = new Label();
        instructionTitle = new Label();
        instructionBody = new Label();
        instructionBox = new VBox();
        imageContainer = new StackPane();
        navDashboard = new Button();
        navDashboard.getStyleClass().add("active");
        navArchived = new Button();

        setPrivateField(itemDetailController, "titleLabel", titleLabel);
        setPrivateField(itemDetailController, "descriptionLabel", descriptionLabel);
        setPrivateField(itemDetailController, "statusLabel", statusLabel);
        setPrivateField(itemDetailController, "adminStatusBox", adminStatusBox);
        setPrivateField(itemDetailController, "adminStatusComboBox", adminStatusComboBox);
        setPrivateField(itemDetailController, "adminTitleField", adminTitleField);
        setPrivateField(itemDetailController, "adminDescriptionArea", adminDescriptionArea);
        setPrivateField(itemDetailController, "adminCategoryComboBox", adminCategoryComboBox);
        setPrivateField(itemDetailController, "adminLocationComboBox", adminLocationComboBox);
        setPrivateField(itemDetailController, "adminSaveStatusLabel", adminSaveStatusLabel);
        setPrivateField(itemDetailController, "adminImagePreview", new javafx.scene.image.ImageView());
        setPrivateField(itemDetailController, "adminImagePathLabel", new Label());
        setPrivateField(itemDetailController, "instructionTitle", instructionTitle);
        setPrivateField(itemDetailController, "instructionBody", instructionBody);
        setPrivateField(itemDetailController, "instructionBox", instructionBox);
        setPrivateField(itemDetailController, "imageContainer", imageContainer);
        setPrivateField(itemDetailController, "navDashboard", navDashboard);
        setPrivateField(itemDetailController, "navArchived", navArchived);
        
        // Also need to set categoryLabel, locationLabel, dateLabel, imageView to avoid NPE in setItem
        setPrivateField(itemDetailController, "categoryLabel", new Label());
        setPrivateField(itemDetailController, "locationLabel", new Label());
        setPrivateField(itemDetailController, "dateLabel", new Label());
        setPrivateField(itemDetailController, "imageView", new javafx.scene.image.ImageView());
    }

    private void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    private void waitForFx(BooleanSupplier condition) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3);
        while (System.nanoTime() < deadline) {
            CountDownLatch latch = new CountDownLatch(1);
            Platform.runLater(latch::countDown);
            assertTrue(latch.await(1, TimeUnit.SECONDS));
            if (condition.getAsBoolean()) {
                return;
            }
            Thread.sleep(20);
        }
        fail("Timed out waiting for JavaFX async update.");
    }

    @Test
    void setItem_LostItem_ShowsLostInstructions() {
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .title("Lost Phone")
                .status("Lost")
                .build();

        itemDetailController.setItem(dto);

        assertEquals("Lost Phone", titleLabel.getText());
        assertTrue(instructionTitle.getText().contains("If found"));
        assertTrue(instructionBox.isVisible());
    }

    @Test
    void setItem_FoundItem_ShowsFoundInstructions() {
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .title("Found Keys")
                .status("Found")
                .build();

        itemDetailController.setItem(dto);

        assertTrue(instructionTitle.getText().contains("How to claim"));
        assertTrue(instructionBox.isVisible());
    }

    @Test
    void setItem_AdminUser_ShowsAdminControls() {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);
        itemDetailController.setDependencies(itemRepository, admin);

        Item existing = existingItem();
        when(itemRepository.findById(1)).thenReturn(existing);

        ItemDisplayDto dto = new ItemDisplayDto.Builder().id(1).status("Lost").build();
        itemDetailController.setItem(dto);

        assertTrue(adminStatusBox.isVisible());
        assertEquals("Original Title", adminTitleField.getText());
        assertEquals("Original Description", adminDescriptionArea.getText());
        assertEquals("Lost", adminStatusComboBox.getValue());
        assertEquals(MapZone.BUILDING, adminLocationComboBox.getValue());
    }

    @Test
    void setItem_RegularUser_HidesAdminControls() {
        User user = new User();
        user.setRole(UserModel.ROLE_USER);
        itemDetailController.setDependencies(itemRepository, user);

        ItemDisplayDto dto = new ItemDisplayDto.Builder().status("Lost").build();
        itemDetailController.setItem(dto);

        assertFalse(adminStatusBox.isVisible());
    }

    @Test
    void archivedItemModeShowsDetailsWithoutRepositoryAccessOrMutableControls() {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);
        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(99)
                .title("Archived Phone")
                .description("Historical snapshot")
                .status("Lost")
                .build();

        itemDetailController.setArchivedItem(dto, admin);

        assertEquals("Archived Phone", titleLabel.getText());
        assertEquals("Historical snapshot", descriptionLabel.getText());
        assertFalse(adminStatusBox.isVisible());
        assertFalse(adminStatusBox.isManaged());
        assertTrue(instructionBox.isVisible());
        assertTrue(instructionBox.isManaged());
        assertTrue(instructionTitle.getText().contains("If found"));
        assertTrue(navArchived.isVisible());
        assertTrue(navArchived.isManaged());
        assertTrue(navArchived.getStyleClass().contains("active"));
        assertFalse(navDashboard.getStyleClass().contains("active"));
        verifyNoInteractions(itemRepository);

        itemDetailController.onSaveChangesClick();
        itemDetailController.onUpdateStatusClick();
        itemDetailController.onChangeImageClick();
        verifyNoInteractions(itemRepository);
    }

    @Test
    void normalAdminModeKeepsDashboardActiveAndArchiveNavigationAvailable() {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);

        itemDetailController.setDependencies(itemRepository, admin);

        assertTrue(navDashboard.getStyleClass().contains("active"));
        assertFalse(navArchived.getStyleClass().contains("active"));
        assertTrue(navArchived.isVisible());
        assertTrue(navArchived.isManaged());
    }

    @Test
    void onSaveChangesClick_AdminEditsReport_CallsRepositoryUpdate() throws Exception {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);
        itemDetailController.setDependencies(itemRepository, admin);

        Item existing = existingItem();
        when(itemRepository.findById(1)).thenReturn(existing);

        ItemDisplayDto dto = new ItemDisplayDto.Builder()
                .id(1)
                .title("Original Title")
                .description("Original Description")
                .categoryName("Electronics")
                .status("Lost")
                .location("Building (Main Complex) - 2nd Floor")
                .build();
        itemDetailController.setItem(dto);

        Category category = new Category(7, "Documents");
        adminCategoryComboBox.getItems().setAll(category);
        adminCategoryComboBox.setValue(category);
        adminTitleField.setText("Updated Title");
        adminDescriptionArea.setText("Updated Description");
        adminLocationComboBox.setValue(MapZone.COURT);
        adminStatusComboBox.setValue("Found");

        itemDetailController.onSaveChangesClick();
        waitForFx(() -> "Updated Title".equals(titleLabel.getText()));

        org.mockito.ArgumentCaptor<Item> captor = org.mockito.ArgumentCaptor.forClass(Item.class);
        verify(itemRepository).update(captor.capture());
        Item updated = captor.getValue();
        assertEquals(1, updated.getId());
        assertEquals(42, updated.getReporterId());
        assertEquals(existing.getDateReported(), updated.getDateReported());
        assertEquals("Updated Title", updated.getTitle());
        assertEquals("Updated Description", updated.getDescription());
        assertEquals(7, updated.getCategoryId());
        assertEquals("Court", updated.getLocation());
        assertEquals("Found", updated.getStatus());
        assertEquals("existing.png", updated.getImagePath());
    }

    @Test
    void onSaveChangesClick_BlankRequiredField_DoesNotUpdateRepository() {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);
        itemDetailController.setDependencies(itemRepository, admin);

        Item existing = existingItem();
        when(itemRepository.findById(1)).thenReturn(existing);

        ItemDisplayDto dto = new ItemDisplayDto.Builder().id(1).status("Lost").build();
        itemDetailController.setItem(dto);

        adminTitleField.setText(" ");
        adminDescriptionArea.setText("Description");
        itemDetailController.onSaveChangesClick();

        verify(itemRepository, never()).update(any());
        assertTrue(adminSaveStatusLabel.isVisible());
        assertEquals("Title is required.", adminSaveStatusLabel.getText());
    }

    @Test
    void onUpdateStatusClick_StatusOnly_UsesFullSavePath() throws Exception {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);
        itemDetailController.setDependencies(itemRepository, admin);

        Item existing = existingItem();
        when(itemRepository.findById(1)).thenReturn(existing);

        ItemDisplayDto dto = new ItemDisplayDto.Builder().id(1).title("Original Title").description("Original Description").status("Lost").build();
        itemDetailController.setItem(dto);

        adminStatusComboBox.setValue("Claimed");
        itemDetailController.onUpdateStatusClick();
        waitForFx(() -> "Claimed".equals(statusLabel.getText()));

        org.mockito.ArgumentCaptor<Item> captor = org.mockito.ArgumentCaptor.forClass(Item.class);
        verify(itemRepository).update(captor.capture());
        assertEquals("Claimed", captor.getValue().getStatus());
        verify(itemRepository, never()).updateStatus(any(), any());
        assertEquals("Claimed", statusLabel.getText());
    }

    private Item existingItem() {
        Item item = new Item();
        item.setId(1);
        item.setTitle("Original Title");
        item.setDescription("Original Description");
        item.setImagePath("existing.png");
        item.setStatus("Lost");
        item.setLocation("Building (Main Complex) - 2nd Floor");
        item.setCategoryId(3);
        item.setReporterId(42);
        item.setDateReported(java.time.LocalDateTime.of(2026, 1, 2, 9, 30));
        return item;
    }
}
