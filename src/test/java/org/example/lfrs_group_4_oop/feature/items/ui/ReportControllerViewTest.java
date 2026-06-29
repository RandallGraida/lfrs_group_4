package org.example.lfrs_group_4_oop.feature.items.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;
import org.example.lfrs_group_4_oop.feature.items.api.model.ItemModel;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import org.example.lfrs_group_4_oop.feature.items.api.domain.Category;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.CategoryRepository;
import org.example.lfrs_group_4_oop.feature.items.api.support.CategoryCacheService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ReportControllerViewTest {

    private ReportController controller;
    private ToggleButton btnLost;
    private ToggleButton btnFound;
    private VBox lostItemForm;
    private VBox lostItemInstruction;
    private VBox foundItemInstruction;

    @Mock
    private ItemModel itemModel;

    @Mock
    private CategoryRepository categoryRepository;

    @BeforeAll
    static void initJavaFX() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException _) {
            latch.countDown();
        }
        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }

    @BeforeEach
    void setUp() throws Exception {
        CategoryCacheService.invalidate();
        lenient().when(categoryRepository.findAll()).thenReturn(List.of(new Category(1, "Electronics")));

        controller = createInitializedController();
    }

    @Test
    void setDependencies_AdminUser_ShowsLostItemForm() throws Exception {
        runOnFxThreadAndWait(() -> controller.setDependencies(itemModel, categoryRepository, userWithRole(UserModel.ROLE_ADMIN)));

        assertTrue(lostItemForm.isVisible());
        assertTrue(lostItemForm.isManaged());
        assertFalse(lostItemInstruction.isVisible());
        assertFalse(foundItemInstruction.isVisible());
    }

    @Test
    void setDependencies_StandardUser_ShowsLostInstructionCard() throws Exception {
        runOnFxThreadAndWait(() -> controller.setDependencies(itemModel, categoryRepository, userWithRole(UserModel.ROLE_USER)));

        assertFalse(lostItemForm.isVisible());
        assertTrue(lostItemInstruction.isVisible());
        assertTrue(lostItemInstruction.isManaged());
        assertFalse(foundItemInstruction.isVisible());
    }

    @Test
    void toggleReportType_StandardUser_SwitchesBetweenFoundAndLostInstructions() throws Exception {
        runOnFxThreadAndWait(() -> {
            controller.setDependencies(itemModel, categoryRepository, userWithRole(UserModel.ROLE_USER));

            btnFound.setSelected(true);
            assertFalse(lostItemForm.isVisible());
            assertFalse(lostItemInstruction.isVisible());
            assertTrue(foundItemInstruction.isVisible());

            btnLost.setSelected(true);
            assertFalse(lostItemForm.isVisible());
            assertTrue(lostItemInstruction.isVisible());
            assertFalse(foundItemInstruction.isVisible());
        });
    }

    @Test
    void toggleReportType_AdminUser_SwitchesBetweenFoundInstructionsAndLostForm() throws Exception {
        runOnFxThreadAndWait(() -> {
            controller.setDependencies(itemModel, categoryRepository, userWithRole(UserModel.ROLE_ADMIN));

            btnFound.setSelected(true);
            assertFalse(lostItemForm.isVisible());
            assertFalse(lostItemInstruction.isVisible());
            assertTrue(foundItemInstruction.isVisible());

            btnLost.setSelected(true);
            assertTrue(lostItemForm.isVisible());
            assertFalse(lostItemInstruction.isVisible());
            assertFalse(foundItemInstruction.isVisible());
        });
    }

    @Test
    void onSubmitClick_StandardUser_DoesNotRegisterItem() throws Exception {
        runOnFxThreadAndWait(() -> {
            controller.setDependencies(itemModel, categoryRepository, userWithRole(UserModel.ROLE_USER));
            controller.onSubmitClick();
        });

        verify(itemModel, never()).registerItem(org.mockito.ArgumentMatchers.any());
    }

    private ReportController createInitializedController() throws Exception {
        AtomicReference<ReportController> reference = new AtomicReference<>();
        runOnFxThreadAndWait(() -> {
            try {
                ReportController reportController = new ReportController();
                ToggleGroup reportTypeGroup = new ToggleGroup();
                btnLost = new ToggleButton("I Lost an Item");
                btnFound = new ToggleButton("I Found an Item");
                btnLost.setToggleGroup(reportTypeGroup);
                btnFound.setToggleGroup(reportTypeGroup);
                btnLost.setSelected(true);
                lostItemForm = new VBox();
                lostItemInstruction = new VBox();
                foundItemInstruction = new VBox();
                lostItemInstruction.setVisible(false);
                lostItemInstruction.setManaged(false);
                foundItemInstruction.setVisible(false);
                foundItemInstruction.setManaged(false);

                setPrivateField(reportController, "reportTypeGroup", reportTypeGroup);
                setPrivateField(reportController, "btnLost", btnLost);
                setPrivateField(reportController, "btnFound", btnFound);
                setPrivateField(reportController, "lostItemForm", lostItemForm);
                setPrivateField(reportController, "lostItemInstruction", lostItemInstruction);
                setPrivateField(reportController, "foundItemInstruction", foundItemInstruction);
                setPrivateField(reportController, "titleField", new TextField());
                setPrivateField(reportController, "descriptionField", new TextArea());
                setPrivateField(reportController, "categoryComboBox", new ComboBox<Category>());
                setPrivateField(reportController, "imagePathLabel", new Label("No file selected"));
                setPrivateField(reportController, "statusLabel", new Label());
                setPrivateField(reportController, "submitButton", new Button("Submit Report"));
                setPrivateField(reportController, "headerAvatar", new ImageView());

                reportController.initialize();
                reference.set(reportController);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        return reference.get();
    }

    private static User userWithRole(String role) {
        User user = new User();
        user.setId(1);
        user.setRole(role);
        return user;
    }

    private static void setPrivateField(Object object, String fieldName, Object value) throws Exception {
        Field field = object.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(object, value);
    }

    private static void runOnFxThreadAndWait(Runnable action) throws Exception {
        if (Platform.isFxApplicationThread()) {
            action.run();
            return;
        }

        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Platform.runLater(() -> {
            try {
                action.run();
            } catch (Throwable throwable) {
                failure.set(throwable);
            } finally {
                latch.countDown();
            }
        });
        assertTrue(latch.await(3, TimeUnit.SECONDS));
        if (failure.get() != null) {
            throw new AssertionError(failure.get());
        }
    }
}
