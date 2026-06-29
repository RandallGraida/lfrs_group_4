package org.example.lfrs_group_4_oop.feature.items.ui;
import org.example.lfrs_group_4_oop.feature.identity.api.model.UserModel;

import javafx.collections.FXCollections;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.image.ImageView;
import org.example.lfrs_group_4_oop.feature.shared.ui.SceneManager;
import org.example.lfrs_group_4_oop.feature.items.api.domain.ArchivedItem;
import org.example.lfrs_group_4_oop.feature.identity.api.domain.User;
import org.example.lfrs_group_4_oop.feature.items.api.dto.ItemDisplayDto;
import org.example.lfrs_group_4_oop.feature.items.api.persistence.ArchivedItemRepository;
import org.example.lfrs_group_4_oop.feature.shared.api.util.FxAsync;
import org.example.lfrs_group_4_oop.feature.shared.api.util.ImageUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

public class ArchivedRecordsController {
    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("MMM d, yyyy h:mm a", Locale.ENGLISH);

    @FXML private TableView<ArchivedItem> archiveTable;
    @FXML private TableColumn<ArchivedItem, String> dateReportedColumn;
    @FXML private ComboBox<Integer> pageSizeComboBox;
    @FXML private Button firstPageButton;
    @FXML private Button prevPageButton;
    @FXML private Button nextPageButton;
    @FXML private Button lastPageButton;
    @FXML private Label pageLabel;
    @FXML private Label totalItemsLabel;
    @FXML private Button navArchived;
    @FXML private ImageView headerAvatar;

    private ArchivedItemRepository repository;
    private User currentUser;
    private int currentPage = 1;
    private int pageSize = 10;
    private int totalPages = 1;
    private long totalItems;
    private BiConsumer<ArchivedItem, User> detailNavigator = SceneManager::showArchivedItemDetails;

    @FXML
    public void initialize() {
        configureDateColumns();
        configureRowNavigation();
        pageSizeComboBox.setItems(FXCollections.observableArrayList(10, 25, 50, 100));
        pageSizeComboBox.setValue(pageSize);
        pageSizeComboBox.setOnAction(_ -> {
            Integer selectedSize = pageSizeComboBox.getValue();
            if (selectedSize != null && selectedSize != pageSize) {
                pageSize = selectedSize;
                loadPage(1);
            }
        });
        updatePaginationDisplay();
    }

    public void setDependencies(ArchivedItemRepository repository, User currentUser) {
        this.repository = repository;
        this.currentUser = currentUser;
        if (currentUser == null || !UserModel.ROLE_ADMIN.equalsIgnoreCase(currentUser.getRole())) {
            SceneManager.showDashboard(currentUser);
            return;
        }
        ImageUtils.loadHeaderAvatar(headerAvatar, currentUser);
        loadPage(1);
    }

    private void configureDateColumns() {
        dateReportedColumn.setCellValueFactory(cell ->
                new ReadOnlyStringWrapper(formatDateTime(cell.getValue().getDateReported())));
    }

    private void configureRowNavigation() {
        archiveTable.setRowFactory(_ -> {
            TableRow<ArchivedItem> row = new TableRow<>();
            row.setOnMouseClicked(event -> handleRowClick(row.getItem(), event.getClickCount()));
            return row;
        });
    }

    void handleRowClick(ArchivedItem item, int clickCount) {
        if (clickCount == 2 && item != null) {
            detailNavigator.accept(item, currentUser);
        }
    }

    public static ItemDisplayDto toDisplayDto(ArchivedItem item) {
        return new ItemDisplayDto.Builder()
                .id(item.getOriginalItemId())
                .title(item.getTitle())
                .description(item.getDescription())
                .imagePath(item.getImagePath())
                .categoryName(item.getCategoryName())
                .status(item.getStatus())
                .location(item.getLocation())
                .reporterName(item.getReporterName())
                .rawDate(item.getDateReported())
                .build();
    }

    void setDetailNavigator(BiConsumer<ArchivedItem, User> detailNavigator) {
        this.detailNavigator = detailNavigator;
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : DATE_TIME_FORMATTER.format(value);
    }

    private void loadPage(int requestedPage) {
        if (repository == null) {
            return;
        }

        setLoadingState(true);
        var itemsFuture = FxAsync.supply(() -> repository.findAll(requestedPage, pageSize));
        var countFuture = FxAsync.supply(repository::count);
        FxAsync.onFxSuccess(itemsFuture.thenCombine(countFuture, ArchivePageResult::new),
                result -> applyPageResult(requestedPage, result));
    }

    private void applyPageResult(int requestedPage, ArchivePageResult result) {
        totalItems = result.totalItems();
        totalPages = Math.max(1, (int) Math.ceil((double) totalItems / pageSize));
        currentPage = Math.min(Math.max(1, requestedPage), totalPages);
        archiveTable.setItems(FXCollections.observableArrayList(result.items()));
        updatePaginationDisplay();
        setLoadingState(false);
    }

    private void updatePaginationDisplay() {
        pageLabel.setText(String.format("Page %d of %d", currentPage, totalPages));
        totalItemsLabel.setText("Total Records: " + totalItems);
        updatePaginationControls(false);
    }

    private void setLoadingState(boolean loading) {
        archiveTable.setPlaceholder(new Label(loading ? "Loading..." : "No records found."));
        updatePaginationControls(loading);
    }

    private void updatePaginationControls(boolean loading) {
        boolean onFirstPage = currentPage <= 1;
        boolean onLastPage = currentPage >= totalPages;
        firstPageButton.setDisable(loading || onFirstPage);
        prevPageButton.setDisable(loading || onFirstPage);
        nextPageButton.setDisable(loading || onLastPage);
        lastPageButton.setDisable(loading || onLastPage);
        pageSizeComboBox.setDisable(loading);
    }

    @FXML public void onFirstPageClick() { if (currentPage > 1) loadPage(1); }
    @FXML public void onPrevPageClick() { if (currentPage > 1) loadPage(currentPage - 1); }
    @FXML public void onNextPageClick() { if (currentPage < totalPages) loadPage(currentPage + 1); }
    @FXML public void onLastPageClick() { if (currentPage < totalPages) loadPage(totalPages); }
    @FXML public void onDashboardClick() { SceneManager.showDashboard(currentUser); }
    @FXML public void onMyReportsClick() { SceneManager.showMyReports(); }
    @FXML public void onReportClick() { SceneManager.showReport(); }
    @FXML public void onGalleryClick() { SceneManager.showGallery(currentUser); }
    @FXML public void onMapClick() { SceneManager.showMap(currentUser); }
    @FXML public void onArchivedClick() { }
    @FXML public void onProfileClick() { SceneManager.showProfile(); }

    private record ArchivePageResult(List<ArchivedItem> items, long totalItems) {
    }
}
