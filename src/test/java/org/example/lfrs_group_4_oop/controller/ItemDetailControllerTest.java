package org.example.lfrs_group_4_oop.controller;

import javafx.application.Platform;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.entity.User;
import org.example.lfrs_group_4_oop.model.UserModel;
import org.example.lfrs_group_4_oop.repository.ItemRepository;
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
    private Label instructionTitle;
    private Label instructionBody;
    private VBox instructionBox;
    private StackPane imageContainer;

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
        instructionTitle = new Label();
        instructionBody = new Label();
        instructionBox = new VBox();
        imageContainer = new StackPane();

        setPrivateField(itemDetailController, "titleLabel", titleLabel);
        setPrivateField(itemDetailController, "descriptionLabel", descriptionLabel);
        setPrivateField(itemDetailController, "statusLabel", statusLabel);
        setPrivateField(itemDetailController, "adminStatusBox", adminStatusBox);
        setPrivateField(itemDetailController, "adminStatusComboBox", adminStatusComboBox);
        setPrivateField(itemDetailController, "instructionTitle", instructionTitle);
        setPrivateField(itemDetailController, "instructionBody", instructionBody);
        setPrivateField(itemDetailController, "instructionBox", instructionBox);
        setPrivateField(itemDetailController, "imageContainer", imageContainer);
        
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

        ItemDisplayDto dto = new ItemDisplayDto.Builder().status("Lost").build();
        itemDetailController.setItem(dto);

        assertTrue(adminStatusBox.isVisible());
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
    void onUpdateStatusClick_AdminUpdatesStatus_CallsRepository() throws Exception {
        User admin = new User();
        admin.setRole(UserModel.ROLE_ADMIN);
        itemDetailController.setDependencies(itemRepository, admin);

        ItemDisplayDto dto = new ItemDisplayDto.Builder().id(1).status("Lost").build();
        itemDetailController.setItem(dto);

        adminStatusComboBox.setValue("Claimed");
        itemDetailController.onUpdateStatusClick();
        waitForFx(() -> "Claimed".equals(statusLabel.getText()));

        verify(itemRepository).updateStatus(1, "Claimed");
        assertEquals("Claimed", statusLabel.getText());
    }
}
