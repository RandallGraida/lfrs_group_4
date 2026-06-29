package org.example.lfrs_group_4_oop.feature.items.ui;

import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.function.BooleanSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ArchivedRecordsControllerTest {

    @Mock
    private ArchivedItemRepository repository;

    private ArchivedRecordsController controller;
    private TableView<ArchivedItem> archiveTable;
    private ComboBox<Integer> pageSizeComboBox;
    private Button firstPageButton;
    private Button prevPageButton;
    private Button nextPageButton;
    private Button lastPageButton;
    private Label pageLabel;
    private Label totalItemsLabel;

    @BeforeAll
    static void initJavaFx() throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(1);
        try {
            Platform.startup(latch::countDown);
        } catch (IllegalStateException exception) {
            latch.countDown();
        }
        assertTrue(latch.await(3, TimeUnit.SECONDS));
    }

    @BeforeEach
    void setUp() throws Exception {
        controller = new ArchivedRecordsController();
        archiveTable = new TableView<>();
        pageSizeComboBox = new ComboBox<>();
        firstPageButton = new Button();
        prevPageButton = new Button();
        nextPageButton = new Button();
        lastPageButton = new Button();
        pageLabel = new Label();
        totalItemsLabel = new Label();

        setField("archiveTable", archiveTable);
        setField("dateReportedColumn", new TableColumn<ArchivedItem, String>());
        setField("pageSizeComboBox", pageSizeComboBox);
        setField("firstPageButton", firstPageButton);
        setField("prevPageButton", prevPageButton);
        setField("nextPageButton", nextPageButton);
        setField("lastPageButton", lastPageButton);
        setField("pageLabel", pageLabel);
        setField("totalItemsLabel", totalItemsLabel);
        controller.initialize();
    }

    @Test
    void initialLoadAndNavigationUseRepositoryPagesAndCount() throws Exception {
        when(repository.count()).thenReturn(25L);
        when(repository.findAll(1, 10)).thenReturn(items(1, 10));
        when(repository.findAll(2, 10)).thenReturn(items(11, 10));
        when(repository.findAll(3, 10)).thenReturn(items(21, 5));

        controller.setDependencies(repository, administrator());
        waitForFx(() -> archiveTable.getItems().size() == 10);

        verify(repository).findAll(1, 10);
        assertEquals("Page 1 of 3", pageLabel.getText());
        assertEquals("Total Records: 25", totalItemsLabel.getText());
        assertTrue(firstPageButton.isDisable());
        assertFalse(nextPageButton.isDisable());

        controller.onNextPageClick();
        waitForFx(() -> "Page 2 of 3".equals(pageLabel.getText()));
        verify(repository).findAll(2, 10);

        controller.onLastPageClick();
        waitForFx(() -> "Page 3 of 3".equals(pageLabel.getText()));
        verify(repository).findAll(3, 10);
        assertTrue(nextPageButton.isDisable());
        assertTrue(lastPageButton.isDisable());

        controller.onFirstPageClick();
        waitForFx(() -> "Page 1 of 3".equals(pageLabel.getText()));
        controller.onNextPageClick();
        waitForFx(() -> "Page 2 of 3".equals(pageLabel.getText()));
        controller.onPrevPageClick();
        waitForFx(() -> "Page 1 of 3".equals(pageLabel.getText()));
    }

    @Test
    void changingPageSizeResetsToFirstPage() throws Exception {
        when(repository.count()).thenReturn(25L);
        when(repository.findAll(1, 10)).thenReturn(items(1, 10));
        when(repository.findAll(1, 25)).thenReturn(items(1, 25));

        controller.setDependencies(repository, administrator());
        waitForFx(() -> "Page 1 of 3".equals(pageLabel.getText()));

        Platform.runLater(() -> {
            pageSizeComboBox.setValue(25);
            pageSizeComboBox.getOnAction().handle(new javafx.event.ActionEvent());
        });
        waitForFx(() -> "Page 1 of 1".equals(pageLabel.getText()));

        verify(repository).findAll(1, 25);
        assertEquals(25, archiveTable.getItems().size());
    }

    @Test
    void emptyArchiveRestoresEmptyStateAndSinglePage() throws Exception {
        when(repository.count()).thenReturn(0L);
        when(repository.findAll(1, 10)).thenReturn(List.of());

        controller.setDependencies(repository, administrator());
        waitForFx(() -> "Total Records: 0".equals(totalItemsLabel.getText())
                && "No records found.".equals(((Label) archiveTable.getPlaceholder()).getText()));

        assertEquals("Page 1 of 1", pageLabel.getText());
        assertTrue(firstPageButton.isDisable());
        assertTrue(prevPageButton.isDisable());
        assertTrue(nextPageButton.isDisable());
        assertTrue(lastPageButton.isDisable());
    }

    @Test
    void dateColumnsFormatReadableValues() throws Exception {
        ArchivedItem item = item(1);
        item.setDateReported(LocalDateTime.of(2026, 6, 25, 14, 30));
        item.setArchivedAt(LocalDateTime.of(2026, 6, 26, 9, 5));

        Method formatDateTime = ArchivedRecordsController.class
                .getDeclaredMethod("formatDateTime", LocalDateTime.class);
        formatDateTime.setAccessible(true);

        assertEquals("Jun 25, 2026 2:30 PM",
                formatDateTime.invoke(controller, item.getDateReported()));
        assertEquals("Jun 26, 2026 9:05 AM",
                formatDateTime.invoke(controller, item.getArchivedAt()));
    }

    @Test
    void archivedItemMapsSnapshotFieldsToDisplayDto() {
        ArchivedItem item = item(7);
        item.setOriginalItemId(42);
        item.setDescription("Snapshot description");
        item.setImagePath("archive.png");
        item.setCategoryName("Electronics");
        item.setStatus("Lost");
        item.setLocation("Library");
        item.setReporterName("Archive Reporter");
        item.setDateReported(LocalDateTime.of(2020, 1, 2, 10, 30));

        var dto = ArchivedRecordsController.toDisplayDto(item);

        assertEquals(42, dto.getId());
        assertEquals(item.getTitle(), dto.getTitle());
        assertEquals("Snapshot description", dto.getDescription());
        assertEquals("archive.png", dto.getImagePath());
        assertEquals("Electronics", dto.getCategoryName());
        assertEquals("Lost", dto.getStatus());
        assertEquals("Library", dto.getLocation());
        assertEquals("Archive Reporter", dto.getReporterName());
        assertEquals("Jan 02, 2020", dto.getDisplayDate());
    }

    @Test
    void onlyDoubleClickOnPopulatedRowNavigates() {
        ArchivedItem item = item(1);
        User admin = administrator();
        java.util.concurrent.atomic.AtomicInteger navigations = new java.util.concurrent.atomic.AtomicInteger();
        controller.setDetailNavigator((selected, user) -> {
            assertEquals(item, selected);
            assertEquals(admin, user);
            navigations.incrementAndGet();
        });
        controller.setDependencies(repository, admin);

        controller.handleRowClick(item, 1);
        assertEquals(0, navigations.get());
        controller.handleRowClick(item, 2);
        assertEquals(1, navigations.get());

        controller.handleRowClick(null, 2);
        assertEquals(1, navigations.get());
    }

    private User administrator() {
        User user = new User();
        user.setRole("Administrator");
        return user;
    }

    private List<ArchivedItem> items(int firstId, int count) {
        return java.util.stream.IntStream.range(firstId, firstId + count)
                .mapToObj(this::item)
                .toList();
    }

    private ArchivedItem item(int id) {
        ArchivedItem item = new ArchivedItem();
        item.setId(id);
        item.setTitle("Archived item " + id);
        return item;
    }

    private void setField(String name, Object value) throws Exception {
        Field field = ArchivedRecordsController.class.getDeclaredField(name);
        field.setAccessible(true);
        field.set(controller, value);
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
}
