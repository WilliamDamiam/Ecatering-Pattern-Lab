package vn.edu.patterrnsdemo;

import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.util.Duration;

import java.net.URL;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.Set;
import vn.edu.patterrnsdemo.uml.UmlCatalog;

/**
 * Điều khiển Pattern Lab: tìm kiếm, lọc nhóm, hiển thị metadata,
 * chạy kiểm thử và dựng console nhiều màu.
 */
public class PrimaryController implements Initializable {

    private static final Map<String, PatternDetail> PATTERNS = createPatternCatalog();
    private static final Map<String, PatternStructure> STRUCTURES = createStructureCatalog();

    @FXML
    private StackPane primaryRoot;

    @FXML
    private ListView<String> patternListView;

    @FXML
    private TextField searchField;

    @FXML
    private ToggleButton allFilterButton;

    @FXML
    private ToggleButton creationalFilterButton;

    @FXML
    private ToggleButton structuralFilterButton;

    @FXML
    private ToggleButton behavioralFilterButton;

    @FXML
    private ToggleButton favoritesOnlyButton;

    @FXML
    private ToggleButton favoriteButton;

    @FXML
    private Label totalPatternLabel;

    @FXML
    private Label visiblePatternCountLabel;

    @FXML
    private Label workspaceEyebrow;

    @FXML
    private Label workspaceTitle;

    @FXML
    private Label workspaceSubtitle;

    @FXML
    private Label patternNumberLabel;

    @FXML
    private Label patternFamilyLabel;

    @FXML
    private Label patternIntentLabel;

    @FXML
    private Label readyLabel;

    @FXML
    private Label statusChipText;

    @FXML
    private Label footerLoadedLabel;

    @FXML
    private Region onlinePulseDot;

    @FXML
    private Region footerStatusDot;

    @FXML
    private Region readyDot;

    @FXML
    private StackPane statusChip;

    @FXML
    private Button runButton;

    @FXML
    private StackPane consoleCard;

    @FXML
    private StackPane workspaceViewHost;

    @FXML
    private StackPane structureCard;

    @FXML
    private Pane structureCanvas;

    @FXML
    private ToggleButton outputViewButton;

    @FXML
    private ToggleButton structureViewButton;

    @FXML
    private ToggleButton umlViewButton;

    @FXML
    private UmlDiagramView umlCard;

    @FXML
    private HBox outputActionsBox;

    @FXML
    private Region workspaceModeDot;

    @FXML
    private Label workspaceModeTitle;

    @FXML
    private Label workspaceModeCaption;

    @FXML
    private Label structurePatternName;

    @FXML
    private Label structureFamilyBadge;

    @FXML
    private Label structureMechanismLabel;

    @FXML
    private ScrollPane consoleScrollPane;

    @FXML
    private TextFlow consoleTextFlow;

    @FXML
    private StackPane toastPane;

    @FXML
    private Label toastIcon;

    @FXML
    private Label toastTitle;

    @FXML
    private Label toastMessage;

    private final ObservableList<String> visiblePatterns = FXCollections.observableArrayList();
    private final Set<String> favorites = new HashSet<>();
    private final FavoritePatterns favoriteStore = new FavoritePatterns(
            Path.of(System.getProperty("user.home"), ".ecatering-pattern-lab", "favorites"), PATTERNS.keySet());
    private PatternFamily activeFamily;
    private SequentialTransition toastAnimation;
    private Timeline consoleRevealTimeline;
    private ScaleTransition runButtonPulse;
    private PauseTransition runButtonReset;
    private PauseTransition structureResizeDebounce;
    private FadeTransition workspaceFade;
    private ParallelTransition structureDiagramAnimation;
    private PatternStructure activeStructure;
    private PatternStructure renderedStructure;
    private double renderedCanvasWidth = -1;
    private double renderedCanvasHeight = -1;
    private boolean structureRenderDirty = true;
    private enum View { OUTPUT, ROLES, UML }
    private View activeView = View.OUTPUT;
    private boolean animationsEnabled;
    private boolean running;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        animationsEnabled = !Boolean.getBoolean("ecatering.disableAnimations");
        configurePatternList();
        configureFilters();
        configureWorkspaceViews();
        configureStructureViewer();
        configureSearch();
        configureKeyboardShortcuts();
        try {
            favorites.addAll(favoriteStore.load());
        } catch (IOException error) {
            showToast(ToastType.WARNING, "Chưa đọc được mẫu yêu thích", error.getLocalizedMessage());
        }
        if (animationsEnabled) {
            configureAnimations();
        }

        totalPatternLabel.setText(String.valueOf(PATTERNS.size()));
        footerLoadedLabel.setText(PATTERNS.size() + " mẫu thiết kế");

        patternListView.setItems(visiblePatterns);
        patternListView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldPattern, newPattern) -> updatePatternDetails(newPattern)
        );

        applyFilters();
        showConsoleWelcome();
        setExecutionState(ExecutionState.IDLE);
    }

    private void configureWorkspaceViews() {
        ToggleGroup viewGroup = new ToggleGroup();
        outputViewButton.setToggleGroup(viewGroup);
        structureViewButton.setToggleGroup(viewGroup);
        umlViewButton.setToggleGroup(viewGroup);
        switchWorkspaceView(View.OUTPUT);
    }

    private void configureStructureViewer() {
        structureResizeDebounce = new PauseTransition(Duration.millis(45));
        structureResizeDebounce.setOnFinished(event -> renderStructureDiagram());

        structureCanvas.widthProperty().addListener(
                (observable, oldWidth, newWidth) -> scheduleStructureRender()
        );
        structureCanvas.heightProperty().addListener(
                (observable, oldHeight, newHeight) -> scheduleStructureRender()
        );
    }

    private void configurePatternList() {
        patternListView.setCellFactory(list -> new ListCell<String>() {
            @Override
            protected void updateItem(String patternName, boolean empty) {
                super.updateItem(patternName, empty);

                if (empty || patternName == null) {
                    setText(null);
                    setGraphic(null);
                    return;
                }

                PatternDetail detail = PATTERNS.get(patternName);
                Region categoryDot = new Region();
                categoryDot.getStyleClass().addAll(
                        "pattern-category-dot",
                        detail.family.dotStyleClass
                );

                Label nameLabel = new Label(patternName);
                nameLabel.getStyleClass().add("pattern-name");

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label familyCode = new Label(favorites.contains(patternName) ? "★" : detail.family.shortCode);
                familyCode.getStyleClass().add("pattern-family-code");
                if (favorites.contains(patternName)) {
                    familyCode.getStyleClass().add("favorite-star");
                }

                HBox row = new HBox(categoryDot, nameLabel, spacer, familyCode);
                row.setAlignment(Pos.CENTER_LEFT);
                row.setSpacing(9);

                setText(null);
                setGraphic(row);
            }
        });

        Label placeholder = new Label("Không tìm thấy mẫu");
        placeholder.getStyleClass().add("empty-list-label");
        patternListView.setPlaceholder(placeholder);
    }

    private void configureFilters() {
        ToggleGroup group = new ToggleGroup();
        allFilterButton.setToggleGroup(group);
        creationalFilterButton.setToggleGroup(group);
        structuralFilterButton.setToggleGroup(group);
        behavioralFilterButton.setToggleGroup(group);
        allFilterButton.setSelected(true);
    }

    private void configureSearch() {
        searchField.textProperty().addListener((observable, oldText, newText) -> applyFilters());
    }

    private void configureKeyboardShortcuts() {
        primaryRoot.addEventFilter(KeyEvent.KEY_PRESSED, this::handleShortcut);
    }

    private void handleShortcut(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.K) {
            searchField.requestFocus();
            searchField.selectAll();
            event.consume();
            return;
        }

        if (event.isControlDown() && event.getCode() == KeyCode.D) {
            if (activeView == View.ROLES) {
                showOutputView();
            } else {
                showStructureView();
            }
            event.consume();
            return;
        }

        if (event.isControlDown() && event.getCode() == KeyCode.U) {
            showUmlView();
            event.consume();
            return;
        }

        if (event.getCode() == KeyCode.ENTER
                && !(primaryRoot.getScene().getFocusOwner() instanceof ButtonBase)) {
            handleRunTestButton();
            event.consume();
            return;
        }

        if (event.getCode() == KeyCode.ESCAPE) {
            handleClearConsole();
            event.consume();
        }
    }

    private void configureAnimations() {
        startPulse(onlinePulseDot, 0.46, 1.0, 1050);
        startPulse(footerStatusDot, 0.52, 1.0, 1250);
        startPulse(readyDot, 0.45, 1.0, 900);

        runButton.setOnMouseEntered(event -> {
            if (!running) {
                animateScale(runButton, 1.025, 135);
            }
        });
        runButton.setOnMouseExited(event -> {
            if (!running) {
                animateScale(runButton, 1.0, 135);
            }
        });
        runButton.setOnMousePressed(event -> {
            if (!running) {
                animateScale(runButton, 0.975, 75);
            }
        });
        runButton.setOnMouseReleased(event -> {
            if (!running) {
                animateScale(runButton, runButton.isHover() ? 1.025 : 1.0, 105);
            }
        });
    }

    private void startPulse(Node node, double fromOpacity, double toOpacity, double durationMillis) {
        FadeTransition pulse = new FadeTransition(Duration.millis(durationMillis), node);
        pulse.setFromValue(fromOpacity);
        pulse.setToValue(toOpacity);
        pulse.setAutoReverse(true);
        pulse.setCycleCount(FadeTransition.INDEFINITE);
        pulse.play();
    }

    private void animateScale(Node node, double targetScale, double durationMillis) {
        ScaleTransition transition = new ScaleTransition(Duration.millis(durationMillis), node);
        transition.setToX(targetScale);
        transition.setToY(targetScale);
        transition.setInterpolator(Interpolator.EASE_OUT);
        transition.play();
    }

    @FXML
    private void showOutputView() {
        switchWorkspaceView(View.OUTPUT);
    }

    @FXML
    private void showStructureView() {
        switchWorkspaceView(View.ROLES);
    }

    @FXML
    private void showUmlView() {
        switchWorkspaceView(View.UML);
    }

    private void switchWorkspaceView(View view) {
        boolean changed = activeView != view;
        activeView = view;
        outputViewButton.setSelected(view == View.OUTPUT);
        structureViewButton.setSelected(view == View.ROLES);
        umlViewButton.setSelected(view == View.UML);
        Node incoming = switch (view) {
            case OUTPUT -> consoleCard;
            case ROLES -> structureCard;
            case UML -> umlCard;
        };
        workspaceModeTitle.setText(switch (view) {
            case OUTPUT -> "Kết quả mô phỏng";
            case ROLES -> "Vai trò và luồng xử lý";
            case UML -> "Sơ đồ lớp UML";
        });
        workspaceModeCaption.setText(switch (view) {
            case OUTPUT -> "Các bước xử lý và kết quả kiểm tra";
            case ROLES -> "Các thành phần phối hợp trong ví dụ";
            case UML -> "Kiểu, thành viên và quan hệ trong mã Java";
        });
        workspaceModeDot.getStyleClass().remove("mode-structure");
        if (view != View.OUTPUT) {
            workspaceModeDot.getStyleClass().add("mode-structure");
        }

        outputActionsBox.setVisible(view == View.OUTPUT);
        outputActionsBox.setManaged(view == View.OUTPUT);

        if (workspaceFade != null) {
            workspaceFade.stop();
        }

        for (Node card : List.of(consoleCard, structureCard, umlCard)) {
            card.setVisible(card == incoming);
            card.setManaged(card == incoming);
            card.setOpacity(1);
            card.setTranslateY(0);
        }
        if (view == View.ROLES) {
            Platform.runLater(this::renderStructureDiagram);
        } else if (view == View.UML) {
            updateUmlDiagram(patternListView.getSelectionModel().getSelectedItem());
        }
        if (changed && animationsEnabled) {
            FadeTransition fade = new FadeTransition(Duration.millis(160), incoming);
            fade.setFromValue(0.6);
            fade.setToValue(1.0);
            fade.play();
            workspaceFade = fade;
        }
    }

    @FXML
    private void showAllPatterns() {
        activeFamily = null;
        allFilterButton.setSelected(true);
        applyFilters();
    }

    @FXML
    private void showCreationalPatterns() {
        activeFamily = PatternFamily.CREATIONAL;
        creationalFilterButton.setSelected(true);
        applyFilters();
    }

    @FXML
    private void showStructuralPatterns() {
        activeFamily = PatternFamily.STRUCTURAL;
        structuralFilterButton.setSelected(true);
        applyFilters();
    }

    @FXML
    private void showBehavioralPatterns() {
        activeFamily = PatternFamily.BEHAVIORAL;
        behavioralFilterButton.setSelected(true);
        applyFilters();
    }

    @FXML
    private void handleClearSearch() {
        searchField.clear();
        searchField.requestFocus();
    }

    @FXML
    private void applyFilters() {
        String selectedPattern = patternListView.getSelectionModel().getSelectedItem();
        String query = searchField.getText() == null
                ? ""
                : searchField.getText().trim().toLowerCase(Locale.ROOT);

        List<String> matches = new ArrayList<>();
        for (PatternDetail detail : PATTERNS.values()) {
            boolean matchesFamily = activeFamily == null || detail.family == activeFamily;
            boolean matchesSearch = query.isEmpty()
                    || detail.name.toLowerCase(Locale.ROOT).contains(query)
                    || detail.intent.toLowerCase(Locale.ROOT).contains(query)
                    || detail.family.displayName.toLowerCase(Locale.ROOT).contains(query);

            if (matchesFamily && matchesSearch
                    && (!favoritesOnlyButton.isSelected() || favorites.contains(detail.name))) {
                matches.add(detail.name);
            }
        }
        visiblePatterns.setAll(matches);

        visiblePatternCountLabel.setText(String.format(Locale.ROOT, "%02d", visiblePatterns.size()));

        if (selectedPattern != null && visiblePatterns.contains(selectedPattern)) {
            patternListView.getSelectionModel().select(selectedPattern);
        } else if (!visiblePatterns.isEmpty()) {
            patternListView.getSelectionModel().selectFirst();
        } else {
            updatePatternDetails(null);
        }
    }

    private void updatePatternDetails(String patternName) {
        PatternDetail detail = PATTERNS.get(patternName);
        favoriteButton.setDisable(detail == null);
        boolean saved = favorites.contains(patternName);
        favoriteButton.setSelected(saved);
        favoriteButton.setText(saved ? "★  Đã lưu" : "☆  Lưu mẫu");
        favoriteButton.setAccessibleText(saved ? "Bỏ lưu mẫu yêu thích" : "Lưu mẫu yêu thích");
        if (activeView == View.UML) {
            updateUmlDiagram(patternName);
        }
        if (detail == null) {
            workspaceEyebrow.setText("THƯ VIỆN");
            workspaceTitle.setText("Không tìm thấy mẫu");
            workspaceSubtitle.setText(favoritesOnlyButton.isSelected() && favorites.isEmpty()
                    ? "Tắt bộ lọc ★, chọn một mẫu rồi bấm Lưu mẫu để thêm vào danh sách."
                    : "Thử từ khóa khác hoặc chọn lại bộ lọc ở thanh điều hướng.");
            patternNumberLabel.setText("--");
            patternFamilyLabel.setText("Không có kết quả");
            patternIntentLabel.setText("Tìm lại");
            runButton.setDisable(true);
            updateStructureViewer(null);
            return;
        }

        workspaceEyebrow.setText(detail.family.displayName.toUpperCase(Locale.ROOT));
        workspaceTitle.setText(detail.name);
        workspaceSubtitle.setText(detail.description);
        patternNumberLabel.setText(String.format(Locale.ROOT, "%02d", detail.number));
        patternFamilyLabel.setText(detail.family.displayName);
        patternIntentLabel.setText(detail.intent);
        runButton.setDisable(running);
        updateStructureViewer(patternName);

        if (!running) {
            setExecutionState(ExecutionState.IDLE);
        }
    }

    private void updateUmlDiagram(String name) {
        umlCard.showDiagram(name == null ? null : UmlCatalog.forPattern(name));
    }

    @FXML
    private void toggleFavorite() {
        String name = patternListView.getSelectionModel().getSelectedItem();
        if (name == null) {
            return;
        }
        boolean save = favoriteButton.isSelected();
        try {
            favoriteStore.setFavorite(name, save);
        } catch (IOException error) {
            favoriteButton.setSelected(favorites.contains(name));
            showToast(ToastType.ERROR, "Không thể lưu thay đổi", error.getLocalizedMessage());
            return;
        }
        if (save) {
            favorites.add(name);
        } else {
            favorites.remove(name);
        }
        if (favoritesOnlyButton.isSelected()) {
            applyFilters();
        } else {
            updatePatternDetails(name);
        }
        patternListView.refresh();
    }

    @FXML
    private void handleRunTestButton() {
        if (running) {
            return;
        }

        showOutputView();

        String selectedPattern = patternListView.getSelectionModel().getSelectedItem();
        if (selectedPattern == null) {
            renderSingleMessage("! HỆ THỐNG: Hãy chọn một Design Pattern trước khi chạy.",
                    "console-warning");
            showToast(ToastType.WARNING, "Chưa chọn mẫu", "Chọn một mục trong thư viện để chạy.");
            return;
        }

        running = true;
        runButton.setDisable(true);
        runButton.setText("Đang chạy…");
        startRunButtonAnimation();
        setExecutionState(ExecutionState.RUNNING);
        renderRunningMessage(selectedPattern);

        Platform.runLater(() -> executeSelectedPattern(selectedPattern));
    }

    private void executeSelectedPattern(String selectedPattern) {
        long startedAt = System.nanoTime();

        try {
            String output = DesignPatternTester.runTest(selectedPattern);
            long elapsedMillis = Math.max(1L, (System.nanoTime() - startedAt) / 1_000_000L);

            boolean passed = !output.isBlank() && output.lines().noneMatch(
                    line -> line.stripLeading().startsWith("==> Đánh giá: FAIL"));
            ExecutionState result = passed ? ExecutionState.SUCCESS : ExecutionState.ERROR;
            renderTestOutput(selectedPattern, output, elapsedMillis, passed, () -> {
                setExecutionState(result);
                showToast(
                        passed ? ToastType.SUCCESS : ToastType.ERROR,
                        passed ? "Mô phỏng hoàn tất" : "Kiểm tra thất bại",
                        passed ? selectedPattern + " · " + elapsedMillis + " ms"
                                : "Xem kết quả để biết bước kiểm tra nào chưa đạt."
                );
                finishRunButton(result);
            });
        } catch (RuntimeException exception) {
            String errorMessage = safeMessage(exception);
            renderExecutionError(selectedPattern, exception, () -> {
                setExecutionState(ExecutionState.ERROR);
                showToast(ToastType.ERROR, "Lỗi khi mô phỏng", errorMessage);
                finishRunButton(ExecutionState.ERROR);
            });
        }
    }

    private void startRunButtonAnimation() {
        if (runButtonReset != null) {
            runButtonReset.stop();
        }

        runButton.getStyleClass().removeAll("run-button-success", "run-button-error");
        runButton.getStyleClass().add("run-button-running");

        if (!animationsEnabled) {
            return;
        }

        runButton.setScaleX(1);
        runButton.setScaleY(1);
        runButtonPulse = new ScaleTransition(Duration.millis(520), runButton);
        runButtonPulse.setFromX(1);
        runButtonPulse.setFromY(1);
        runButtonPulse.setToX(1.018);
        runButtonPulse.setToY(1.018);
        runButtonPulse.setAutoReverse(true);
        runButtonPulse.setCycleCount(ScaleTransition.INDEFINITE);
        runButtonPulse.setInterpolator(Interpolator.EASE_BOTH);
        runButtonPulse.play();
    }

    private void finishRunButton(ExecutionState state) {
        if (runButtonPulse != null) {
            runButtonPulse.stop();
        }

        runButton.setScaleX(1);
        runButton.setScaleY(1);
        runButton.getStyleClass().remove("run-button-running");

        boolean success = state == ExecutionState.SUCCESS;
        runButton.getStyleClass().add(success ? "run-button-success" : "run-button-error");
        runButton.setText(success ? "✓  Hoàn tất" : "×  Thất bại");

        if (animationsEnabled) {
            ScaleTransition pop = new ScaleTransition(Duration.millis(170), runButton);
            pop.setFromX(0.97);
            pop.setFromY(0.97);
            pop.setToX(1);
            pop.setToY(1);
            pop.setInterpolator(Interpolator.EASE_OUT);
            pop.play();
        }

        runButtonReset = new PauseTransition(Duration.millis(animationsEnabled ? 720 : 0));
        runButtonReset.setOnFinished(event -> resetRunButton());
        runButtonReset.play();
    }

    private void resetRunButton() {
        runButton.getStyleClass().removeAll(
                "run-button-running", "run-button-success", "run-button-error"
        );
        runButton.setScaleX(1);
        runButton.setScaleY(1);
        runButton.setText("▶  Chạy mô phỏng");
        running = false;
        runButton.setDisable(patternListView.getSelectionModel().getSelectedItem() == null);
    }

    private void updateStructureViewer(String patternName) {
        activeStructure = patternName == null ? null : STRUCTURES.get(patternName);
        structureRenderDirty = true;

        if (activeStructure == null) {
            structurePatternName.setText("Chưa chọn mẫu");
            structureFamilyBadge.setText("THƯ VIỆN");
            structureMechanismLabel.setText(
                    "Chọn một Design Pattern để xem vai trò và hướng tương tác giữa các thành phần."
            );
        } else {
            structurePatternName.setText(patternName);
            structureFamilyBadge.setText(activeStructure.family.displayName.toUpperCase(Locale.ROOT));
            structureMechanismLabel.setText(activeStructure.mechanism);
        }

        scheduleStructureRender();
    }

    private void scheduleStructureRender() {
        if (structureResizeDebounce == null || activeView != View.ROLES) {
            return;
        }
        structureResizeDebounce.playFromStart();
    }

    private void renderStructureDiagram() {
        if (activeView != View.ROLES || !structureCard.isManaged()) {
            return;
        }

        double canvasWidth = structureCanvas.getWidth();
        double canvasHeight = structureCanvas.getHeight();
        if (canvasWidth < 220 || canvasHeight < 150) {
            Platform.runLater(this::scheduleStructureRender);
            return;
        }

        boolean sameStructure = activeStructure == renderedStructure;
        boolean sameSize = Math.abs(canvasWidth - renderedCanvasWidth) < 2
                && Math.abs(canvasHeight - renderedCanvasHeight) < 2;
        if (!structureRenderDirty && sameStructure && sameSize) {
            return;
        }

        structureRenderDirty = false;
        renderedStructure = activeStructure;
        renderedCanvasWidth = canvasWidth;
        renderedCanvasHeight = canvasHeight;

        if (structureDiagramAnimation != null) {
            structureDiagramAnimation.stop();
        }
        structureDiagramAnimation = new ParallelTransition();

        structureCanvas.getChildren().clear();

        if (activeStructure == null) {
            Label placeholder = new Label("SELECT A PATTERN TO GENERATE ITS BLUEPRINT");
            placeholder.getStyleClass().add("structure-empty-label");
            placeholder.setAlignment(Pos.CENTER);
            placeholder.setPrefWidth(canvasWidth);
            placeholder.relocate(0, Math.max(0, canvasHeight / 2 - 14));
            structureCanvas.getChildren().add(placeholder);
            return;
        }

        int nodeCount = activeStructure.nodes.size();
        double nodeWidth = activeStructure.layout == StructureLayout.LINEAR
                ? clamp(canvasWidth * 0.19, 116, 154)
                : clamp(canvasWidth * 0.22, 128, 166);
        double nodeHeight = clamp(canvasHeight * 0.25, 66, 78);

        List<Point2D> positions = calculateNodePositions(
                activeStructure.layout,
                nodeCount,
                canvasWidth,
                canvasHeight,
                nodeWidth,
                nodeHeight
        );

        String familyToken = activeStructure.family.name().toLowerCase(Locale.ROOT);

        for (StructureEdge edge : activeStructure.edges) {
            if (edge.fromIndex >= positions.size() || edge.toIndex >= positions.size()) {
                continue;
            }

            Point2D fromCenter = positions.get(edge.fromIndex);
            Point2D toCenter = positions.get(edge.toIndex);
            Point2D start = rectangleBoundaryPoint(
                    fromCenter, toCenter, nodeWidth, nodeHeight
            );
            Point2D end = rectangleBoundaryPoint(
                    toCenter, fromCenter, nodeWidth, nodeHeight
            );

            Line line = new Line(start.getX(), start.getY(), end.getX(), end.getY());
            line.getStyleClass().addAll("structure-edge", "structure-edge-" + familyToken);
            line.setMouseTransparent(true);

            Polygon arrow = createArrowHead(start, end);
            arrow.getStyleClass().addAll(
                    "structure-arrow", "structure-arrow-" + familyToken
            );
            arrow.setMouseTransparent(true);

            Label relation = new Label(edge.label.toUpperCase(Locale.ROOT));
            relation.getStyleClass().add("structure-relation-label");
            relation.setAlignment(Pos.CENTER);
            relation.setPrefWidth(84);
            relation.setMouseTransparent(true);

            double midX = (start.getX() + end.getX()) / 2;
            double midY = (start.getY() + end.getY()) / 2;
            relation.relocate(midX - 42, midY - 19);

            structureCanvas.getChildren().addAll(line, arrow, relation);
            animateDiagramElement(line, 25);
            animateDiagramElement(arrow, 80);
            animateDiagramElement(relation, 110);
        }

        for (int index = 0; index < activeStructure.nodes.size(); index++) {
            StructureNode nodeModel = activeStructure.nodes.get(index);
            Point2D center = positions.get(index);
            StackPane nodeView = createStructureNode(
                    nodeModel,
                    index,
                    nodeWidth,
                    nodeHeight,
                    familyToken
            );
            nodeView.relocate(
                    center.getX() - nodeWidth / 2,
                    center.getY() - nodeHeight / 2
            );
            structureCanvas.getChildren().add(nodeView);
            animateStructureNode(nodeView, 90 + index * 65);
        }

        if (animationsEnabled && !structureDiagramAnimation.getChildren().isEmpty()) {
            structureDiagramAnimation.play();
        }
    }

    private StackPane createStructureNode(StructureNode nodeModel,
                                          int index,
                                          double width,
                                          double height,
                                          String familyToken) {
        Label role = new Label(nodeModel.role.toUpperCase(Locale.ROOT));
        role.getStyleClass().add("structure-node-role");

        Label name = new Label(nodeModel.name);
        name.getStyleClass().add("structure-node-name");
        name.setWrapText(true);
        name.setMaxWidth(width - 24);

        VBox copy = new VBox(3, role, name);
        copy.setAlignment(Pos.CENTER_LEFT);

        Label indexBadge = new Label(String.format(Locale.ROOT, "%02d", index + 1));
        indexBadge.getStyleClass().add("structure-node-index");
        StackPane.setAlignment(indexBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(indexBadge, new Insets(7, 8, 0, 0));

        StackPane node = new StackPane(copy, indexBadge);
        node.getStyleClass().addAll(
                "structure-node",
                "structure-node-" + familyToken
        );
        if (index == 0) {
            node.getStyleClass().add("structure-node-primary");
        }
        node.setPadding(new Insets(10, 12, 9, 12));
        node.setPrefSize(width, height);
        node.setMinSize(width, height);
        node.setMaxSize(width, height);
        node.setMouseTransparent(true);
        return node;
    }

    private List<Point2D> calculateNodePositions(StructureLayout layout,
                                                 int count,
                                                 double width,
                                                 double height,
                                                 double nodeWidth,
                                                 double nodeHeight) {
        List<Point2D> points = new ArrayList<Point2D>();

        if (layout == StructureLayout.LINEAR) {
            for (int index = 0; index < count; index++) {
                double fraction = count == 1 ? 0.5 : (double) index / (count - 1);
                points.add(safePoint(
                        nodeWidth / 2 + 13 + fraction * (width - nodeWidth - 26),
                        height * 0.50,
                        width,
                        height,
                        nodeWidth,
                        nodeHeight
                ));
            }
            return points;
        }

        double[][] normalized;
        switch (layout) {
            case HUB:
                normalized = new double[][]{
                        {0.50, 0.50}, {0.16, 0.26}, {0.84, 0.26}, {0.50, 0.80}
                };
                break;
            case TREE:
                normalized = new double[][]{
                        {0.50, 0.22}, {0.18, 0.72}, {0.50, 0.72}, {0.82, 0.72}
                };
                break;
            case BRANCH:
                normalized = new double[][]{
                        {0.14, 0.50}, {0.43, 0.50}, {0.78, 0.27}, {0.78, 0.73}
                };
                break;
            case DIAMOND:
                normalized = new double[][]{
                        {0.14, 0.50}, {0.43, 0.25}, {0.43, 0.75}, {0.82, 0.50}
                };
                break;
            case LOOP:
                normalized = new double[][]{
                        {0.16, 0.50}, {0.43, 0.25}, {0.78, 0.32}, {0.68, 0.76}
                };
                break;
            default:
                normalized = new double[][]{{0.50, 0.50}};
        }

        for (int index = 0; index < count; index++) {
            double[] coordinate = normalized[Math.min(index, normalized.length - 1)];
            points.add(safePoint(
                    width * coordinate[0],
                    height * coordinate[1],
                    width,
                    height,
                    nodeWidth,
                    nodeHeight
            ));
        }
        return points;
    }

    private Point2D safePoint(double x,
                              double y,
                              double canvasWidth,
                              double canvasHeight,
                              double nodeWidth,
                              double nodeHeight) {
        double safeX = clamp(x, nodeWidth / 2 + 12, canvasWidth - nodeWidth / 2 - 12);
        double safeY = clamp(y, nodeHeight / 2 + 12, canvasHeight - nodeHeight / 2 - 12);
        return new Point2D(safeX, safeY);
    }

    private Point2D rectangleBoundaryPoint(Point2D center,
                                           Point2D toward,
                                           double rectangleWidth,
                                           double rectangleHeight) {
        double deltaX = toward.getX() - center.getX();
        double deltaY = toward.getY() - center.getY();

        if (Math.abs(deltaX) < 0.001 && Math.abs(deltaY) < 0.001) {
            return center;
        }

        double horizontalScale = Math.abs(deltaX) < 0.001
                ? Double.POSITIVE_INFINITY
                : (rectangleWidth / 2) / Math.abs(deltaX);
        double verticalScale = Math.abs(deltaY) < 0.001
                ? Double.POSITIVE_INFINITY
                : (rectangleHeight / 2) / Math.abs(deltaY);
        double scale = Math.min(horizontalScale, verticalScale);

        return new Point2D(
                center.getX() + deltaX * scale,
                center.getY() + deltaY * scale
        );
    }

    private Polygon createArrowHead(Point2D start, Point2D end) {
        double angle = Math.atan2(end.getY() - start.getY(), end.getX() - start.getX());
        double length = 8;
        double spread = Math.toRadians(25);

        double leftX = end.getX() - length * Math.cos(angle - spread);
        double leftY = end.getY() - length * Math.sin(angle - spread);
        double rightX = end.getX() - length * Math.cos(angle + spread);
        double rightY = end.getY() - length * Math.sin(angle + spread);

        return new Polygon(
                end.getX(), end.getY(),
                leftX, leftY,
                rightX, rightY
        );
    }

    private void animateDiagramElement(Node node, double delayMillis) {
        if (!animationsEnabled) {
            node.setOpacity(1);
            return;
        }

        node.setOpacity(0.38);
        FadeTransition fade = new FadeTransition(Duration.millis(230), node);
        fade.setDelay(Duration.millis(delayMillis));
        fade.setFromValue(0.38);
        fade.setToValue(1);
        structureDiagramAnimation.getChildren().add(fade);
    }

    private void animateStructureNode(Node node, double delayMillis) {
        if (!animationsEnabled) {
            node.setOpacity(1);
            node.setScaleX(1);
            node.setScaleY(1);
            node.setTranslateY(0);
            return;
        }

        node.setOpacity(0.55);
        node.setScaleX(0.96);
        node.setScaleY(0.96);
        node.setTranslateY(7);

        FadeTransition fade = new FadeTransition(Duration.millis(220), node);
        fade.setFromValue(0.55);
        fade.setToValue(1);

        ScaleTransition scale = new ScaleTransition(Duration.millis(260), node);
        scale.setToX(1);
        scale.setToY(1);
        scale.setInterpolator(Interpolator.EASE_OUT);

        TranslateTransition slide = new TranslateTransition(Duration.millis(260), node);
        slide.setToY(0);
        slide.setInterpolator(Interpolator.EASE_OUT);

        ParallelTransition entrance = new ParallelTransition(fade, scale, slide);
        entrance.setDelay(Duration.millis(delayMillis));
        structureDiagramAnimation.getChildren().add(entrance);
    }

    private static double clamp(double value, double minimum, double maximum) {
        return Math.max(minimum, Math.min(maximum, value));
    }

    @FXML
    private void handleClearConsole() {
        if (running) {
            return;
        }
        showConsoleWelcome();
        setExecutionState(ExecutionState.IDLE);
    }

    @FXML
    private void handleCopyConsole() {
        String output = getConsolePlainText();
        if (output.trim().isEmpty()) {
            showToast(ToastType.WARNING, "Kết quả trống", "Chưa có nội dung để sao chép.");
            return;
        }

        ClipboardContent content = new ClipboardContent();
        content.putString(output);
        Clipboard.getSystemClipboard().setContent(content);
        showToast(ToastType.SUCCESS, "Đã sao chép", "Kết quả đã được lưu vào bộ nhớ tạm.");
    }

    private String getConsolePlainText() {
        StringBuilder output = new StringBuilder();
        for (Node node : consoleTextFlow.getChildren()) {
            if (node instanceof Text) {
                output.append(((Text) node).getText());
            }
        }
        return output.toString();
    }

    private void renderRunningMessage(String patternName) {
        consoleTextFlow.getChildren().clear();
        appendConsoleLine("$ e-catering test --pattern \"" + patternName + "\"", "console-command");
        appendConsoleLine("", "console-normal");
        appendConsoleLine("● Đang chạy kịch bản và kiểm tra kết quả…", "console-running");
        animateConsole();
        revealConsoleLines(null);
    }

    private void renderTestOutput(String patternName,
                                  String output,
                                  long elapsedMillis,
                                  boolean passed,
                                  Runnable onFinished) {
        consoleTextFlow.getChildren().clear();
        appendConsoleLine("$ e-catering test --pattern \"" + patternName + "\"", "console-command");
        appendConsoleLine(
                "  BÁO CÁO MÔ PHỎNG  ·  " + elapsedMillis + " ms",
                "console-meta"
        );
        appendConsoleLine("────────────────────────────────────────────────────────────", "console-divider-text");

        if (output == null || output.trim().isEmpty()) {
            appendConsoleLine("Không có dữ liệu trả về từ DesignPatternTester.", "console-warning");
        } else {
            String[] lines = output.split("\\R", -1);
            for (String line : lines) {
                appendConsoleLine(line, classifyOutputLine(line));
            }
        }

        appendConsoleLine("", "console-normal");
        appendConsoleLine(passed ? "✓ Mô phỏng hoàn tất" : "× Kiểm tra thất bại",
                passed ? "console-success" : "console-error");
        animateConsole();
        revealConsoleLines(onFinished);
    }

    private void renderExecutionError(String patternName,
                                      RuntimeException exception,
                                      Runnable onFinished) {
        consoleTextFlow.getChildren().clear();
        appendConsoleLine("$ e-catering test --pattern \"" + patternName + "\"", "console-command");
        appendConsoleLine("────────────────────────────────────────────────────────────", "console-divider-text");
        appendConsoleLine("× Lỗi khi mô phỏng", "console-error");
        appendConsoleLine(exception.getClass().getSimpleName() + ": " + safeMessage(exception),
                "console-error");
        animateConsole();
        revealConsoleLines(onFinished);
    }

    private void renderSingleMessage(String message, String styleClass) {
        consoleTextFlow.getChildren().clear();
        appendConsoleLine(message, styleClass);
        animateConsole();
        revealConsoleLines(null);
    }

    private void showConsoleWelcome() {
        consoleTextFlow.getChildren().clear();
        appendConsoleLine("SẴN SÀNG MÔ PHỎNG", "console-meta");
        appendConsoleLine("────────────────────────────────────────────────────────────", "console-divider-text");
        appendConsoleLine("› Chọn một mẫu, sau đó bấm Chạy mô phỏng hoặc nhấn Enter.", "console-muted");
        appendConsoleLine("› Ctrl+K để tìm mẫu  ·  Esc để xóa kết quả", "console-hint");
        revealConsoleLines(null);
    }

    private void appendConsoleLine(String line, String styleClass) {
        Text text = new Text(line + System.lineSeparator());
        text.getStyleClass().addAll("console-text", styleClass);
        consoleTextFlow.getChildren().add(text);
    }

    private String classifyOutputLine(String line) {
        String trimmed = line.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);

        if (trimmed.isEmpty()) {
            return "console-normal";
        }
        if (trimmed.startsWith("==> Đánh giá: FAIL")) {
            return "console-error";
        }
        if (trimmed.startsWith("==> Đánh giá: PASS") || trimmed.startsWith("==> Đánh giá: Đạt")) {
            return "console-success";
        }
        if (lower.contains("exception") || lower.contains("error") || lower.contains("lỗi")
                || lower.contains("false") || lower.contains("không đạt")) {
            return "console-error";
        }
        if (lower.contains("true") || lower.contains("thành công") || lower.contains("đạt")) {
            return "console-success";
        }
        if (trimmed.startsWith("==>") || trimmed.startsWith("[") || trimmed.endsWith(":")) {
            return "console-accent";
        }
        if (trimmed.startsWith("-") || trimmed.startsWith("•")) {
            return "console-value";
        }
        return "console-normal";
    }

    private void animateConsole() {
        if (!animationsEnabled) {
            consoleCard.setOpacity(1);
            consoleCard.setTranslateY(0);
            return;
        }

        consoleCard.setOpacity(0.45);
        consoleCard.setTranslateY(7);

        FadeTransition fade = new FadeTransition(Duration.millis(230), consoleCard);
        fade.setToValue(1);

        TranslateTransition slide = new TranslateTransition(Duration.millis(230), consoleCard);
        slide.setToY(0);

        new ParallelTransition(fade, slide).play();
    }

    /**
     * Hiện console theo từng dòng. Các dòng chưa tới lượt không chiếm chỗ,
     * nhờ đó thanh cuộn lớn dần tự nhiên như một terminal đang chạy thật.
     */
    private void revealConsoleLines(Runnable onFinished) {
        if (consoleRevealTimeline != null) {
            consoleRevealTimeline.stop();
        }

        List<Node> lines = new ArrayList<Node>(consoleTextFlow.getChildren());
        if (lines.isEmpty()) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }

        if (!animationsEnabled) {
            for (Node line : lines) {
                line.setManaged(true);
                line.setVisible(true);
                line.setOpacity(1);
                line.setTranslateX(0);
            }
            scrollConsoleToBottom();
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }

        for (Node line : lines) {
            line.setManaged(false);
            line.setVisible(false);
            line.setOpacity(0);
            line.setTranslateX(6);
        }

        consoleRevealTimeline = new Timeline();
        final double staggerMillis = 42;
        final double fadeMillis = 125;

        for (int index = 0; index < lines.size(); index++) {
            Node line = lines.get(index);
            double startMillis = index * staggerMillis;

            consoleRevealTimeline.getKeyFrames().add(
                    new KeyFrame(Duration.millis(startMillis), event -> {
                        line.setManaged(true);
                        line.setVisible(true);
                        consoleScrollPane.setVvalue(1.0);
                    })
            );
            consoleRevealTimeline.getKeyFrames().add(
                    new KeyFrame(
                            Duration.millis(startMillis + fadeMillis),
                            new KeyValue(line.opacityProperty(), 1, Interpolator.EASE_OUT),
                            new KeyValue(line.translateXProperty(), 0, Interpolator.EASE_OUT)
                    )
            );
        }

        consoleRevealTimeline.setOnFinished(event -> {
            scrollConsoleToBottom();
            if (onFinished != null) {
                onFinished.run();
            }
        });
        consoleRevealTimeline.play();
    }

    private void scrollConsoleToBottom() {
        Platform.runLater(() -> consoleScrollPane.setVvalue(1.0));
    }

    private void setExecutionState(ExecutionState state) {
        statusChip.getStyleClass().removeAll(
                "status-idle", "status-running", "status-success", "status-error"
        );
        readyDot.getStyleClass().removeAll(
                "ready-idle", "ready-running", "ready-success", "ready-error"
        );

        statusChip.getStyleClass().add(state.statusStyleClass);
        readyDot.getStyleClass().add(state.readyStyleClass);
        statusChipText.setText(state.chipText);
        readyLabel.setText(state.readyText);

        if (animationsEnabled && state != ExecutionState.IDLE) {
            ScaleTransition pop = new ScaleTransition(Duration.millis(155), statusChip);
            pop.setFromX(0.92);
            pop.setFromY(0.92);
            pop.setToX(1);
            pop.setToY(1);
            pop.setInterpolator(Interpolator.EASE_OUT);
            pop.play();
        }
    }

    private void showToast(ToastType type, String title, String message) {
        if (toastAnimation != null) {
            toastAnimation.stop();
        }

        toastPane.getStyleClass().removeAll("toast-success", "toast-warning", "toast-error");
        toastPane.getStyleClass().add(type.styleClass);
        toastIcon.setText(type.icon);
        toastTitle.setText(title);
        toastMessage.setText(message);

        toastPane.setManaged(true);
        toastPane.setVisible(true);
        toastPane.setOpacity(0);
        toastPane.setTranslateY(-12);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(180), toastPane);
        fadeIn.setToValue(1);
        TranslateTransition slideIn = new TranslateTransition(Duration.millis(210), toastPane);
        slideIn.setToY(0);

        PauseTransition hold = new PauseTransition(Duration.seconds(2.4));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(220), toastPane);
        fadeOut.setToValue(0);
        TranslateTransition slideOut = new TranslateTransition(Duration.millis(220), toastPane);
        slideOut.setToY(-8);

        toastAnimation = new SequentialTransition(
                new ParallelTransition(fadeIn, slideIn),
                hold,
                new ParallelTransition(fadeOut, slideOut)
        );
        toastAnimation.setOnFinished(event -> {
            toastPane.setVisible(false);
            toastPane.setManaged(false);
        });
        toastAnimation.play();
    }

    private static String safeMessage(RuntimeException exception) {
        String message = exception.getMessage();
        return message == null || message.trim().isEmpty()
                ? "Lỗi không xác định khi thực thi pattern"
                : message;
    }

    private static Map<String, PatternStructure> createStructureCatalog() {
        Map<String, PatternStructure> structures =
                new LinkedHashMap<String, PatternStructure>();

        putStructure(structures, "Singleton", StructureLayout.LINEAR,
                "Client luôn đi qua getInstance(); lớp chỉ khởi tạo một AppConfig và trả lại đúng thể hiện dùng chung đó.",
                parts(
                        part("Caller", "Client"),
                        part("Access point", "getInstance()"),
                        part("Single object", "AppConfig"),
                        part("Shared state", "Configuration")
                ),
                link(0, 1, "calls"), link(1, 2, "returns"), link(2, 3, "owns"));

        putStructure(structures, "Abstract Factory", StructureLayout.BRANCH,
                "Mỗi MenuFactory tạo một cặp Food và Drink cùng phong cách. Factory Á hoặc Âu quyết định các món cụ thể.",
                parts(
                        part("Consumer", "Client"),
                        part("Factory contract", "MenuFactory"),
                        part("Món ăn", "Food"),
                        part("Đồ uống", "Drink")
                ),
                link(0, 1, "uses"), link(1, 2, "creates"), link(1, 3, "creates"));

        putStructure(structures, "Factory Method", StructureLayout.LINEAR,
                "FoodCreator dùng chung quy trình tạo mục thực đơn. factoryMethod() chọn salad hoặc steak tùy creator cụ thể.",
                parts(
                        part("Consumer", "Client"),
                        part("Base type", "FoodCreator"),
                        part("Creation hook", "factoryMethod()"),
                        part("Result", "MenuItem")
                ),
                link(0, 1, "requests"), link(1, 2, "delegates"), link(2, 3, "creates"));

        putStructure(structures, "Builder", StructureLayout.LINEAR,
                "OrderBuilder giữ danh sách món và các tùy chọn. Mỗi lần build() tạo một Order bất biến.",
                parts(
                        part("Người đặt", "Client"),
                        part("Tùy chọn", "OrderBuilder"),
                        part("Tạo đơn", "build()"),
                        part("Đơn bất biến", "Order")
                ),
                link(0, 1, "configures"), link(1, 2, "calls"), link(2, 3, "builds"));

        putStructure(structures, "Prototype", StructureLayout.LINEAR,
                "MenuPrototypeManager lưu bản mẫu. SpecialCombo sao chép cả từng món con để dữ liệu của các bản sao độc lập.",
                parts(
                        part("Consumer", "Client"),
                        part("Kho bản mẫu", "MenuPrototypeManager"),
                        part("Copy operation", "clone()"),
                        part("Bản sao sâu", "SpecialCombo")
                ),
                link(0, 1, "selects"), link(1, 2, "invokes"), link(2, 3, "copies"));

        putStructure(structures, "Adapter", StructureLayout.LINEAR,
                "MomoPaymentAdapter nhận số tiền qua OrderPayment, kiểm tra giá trị sau khi làm tròn rồi gọi makeDeposit(int) của SDK mô phỏng.",
                parts(
                        part("Consumer", "Client"),
                        part("Target", "OrderPayment"),
                        part("Adapter", "MomoPaymentAdapter"),
                        part("Adaptee", "ThirdPartyMomoAPI")
                ),
                link(0, 1, "calls"), link(2, 1, "implements"), link(2, 3, "delegates"));

        putStructure(structures, "Bridge", StructureLayout.HUB,
                "VegetarianMenu và MeatMenu chọn nội dung món ăn. MenuAbstraction giữ DisplayPlatform để cùng một thực đơn có thể hiển thị trên điện thoại, web hoặc TV.",
                parts(
                        part("Abstraction", "MenuAbstraction"),
                        part("Refinement", "VegetarianMenu"),
                        part("Implementor", "DisplayPlatform"),
                        part("Platform", "MobileAppView")
                ),
                link(1, 0, "extends"), link(0, 2, "delegates"), link(3, 2, "implements"));

        putStructure(structures, "Composite", StructureLayout.TREE,
                "SingleItem và ComboItem đều là MenuComponent. ComboItem tính giá bằng cách gọi getPrice() trên từng phần tử con, kể cả combo lồng, và chặn thao tác tạo vòng lặp.",
                parts(
                        part("Component", "MenuComponent"),
                        part("Leaf", "SingleItem"),
                        part("Composite", "ComboItem"),
                        part("Nested combo", "ComboItem")
                ),
                link(1, 0, "implements"), link(2, 0, "implements"), link(2, 3, "contains"));

        putStructure(structures, "Decorator", StructureLayout.LINEAR,
                "ToppingDecorator bọc một MenuComponent. ExtraEgg có thể bọc ExtraCheese để từng lớp cộng tên và giá topping khi gọi getName() hoặc getPrice().",
                parts(
                        part("Consumer", "Client"),
                        part("Outer topping", "ExtraEgg"),
                        part("Inner topping", "ExtraCheese"),
                        part("Base dish", "BasicItem")
                ),
                link(0, 1, "calls"), link(1, 2, "wraps"), link(2, 3, "wraps"));

        putStructure(structures, "Facade", StructureLayout.TREE,
                "OrderFacade thực hiện ba bước qua quickPlaceOrder(). Khi giữ nguyên liệu thành công, nó tạo hóa đơn rồi gửi xác nhận. Giỏ hết nguyên liệu dừng ngay ở kho.",
                parts(
                        part("Facade", "OrderFacade"),
                        part("Inventory", "StockService"),
                        part("Billing", "InvoiceService"),
                        part("Messaging", "SmsService")
                ),
                link(0, 1, "reserves"), link(0, 2, "invoices"), link(0, 3, "notifies"));

        putStructure(structures, "Flyweight", StructureLayout.HUB,
                "TagFactory chia sẻ IngredientTag khi tên, biểu tượng và cảnh báo đều giống nhau. Vị trí hiển thị được truyền riêng vào drawTag() mỗi lần gọi.",
                parts(
                        part("Flyweight", "IngredientTag"),
                        part("Factory", "TagFactory"),
                        part("Consumer", "Client"),
                        part("Extrinsic state", "positionOnScreen")
                ),
                link(2, 1, "getTag"), link(1, 0, "shares"), link(2, 0, "drawTag"), link(3, 0, "argument"));

        putStructure(structures, "Proxy", StructureLayout.HUB,
                "AccessControlProxy cùng triển khai ReportService với RealReportService. Proxy kiểm tra vai trò và mã cửa hàng trước khi chuyển tiếp yêu cầu xem doanh thu.",
                parts(
                        part("Proxy", "AccessControlProxy"),
                        part("Consumer", "Client"),
                        part("Subject", "ReportService"),
                        part("Real subject", "RealReportService")
                ),
                link(1, 0, "calls"), link(0, 2, "implements"), link(3, 2, "implements"), link(0, 3, "forwards"));

        putStructure(structures, "Chain of Responsibility", StructureLayout.LINEAR,
                "Chỉ khi tài khoản hợp lệ mới kiểm tra tồn kho, rồi đến số dư. Bước đầu tiên thất bại sẽ dừng chuỗi.",
                parts(
                        part("Yêu cầu", "Đơn hàng"),
                        part("Tài khoản", "AccountCheck"),
                        part("Tồn kho", "StockCheck"),
                        part("Số dư", "BalanceCheck")
                ),
                link(0, 1, "enters"), link(1, 2, "passes"), link(2, 3, "passes"));

        putStructure(structures, "Command", StructureLayout.LINEAR,
                "Invoker chỉ biết Command; ConcreteCommand đóng gói yêu cầu và gọi Receiver để thực hiện nghiệp vụ thật.",
                parts(
                        part("Configurator", "Client"),
                        part("Trigger", "WaiterInvoker"),
                        part("Request object", "CookDishCommand"),
                        part("Executor", "Chef")
                ),
                link(0, 1, "configures"), link(1, 2, "executes"), link(2, 3, "invokes"));

        putStructure(structures, "Interpreter", StructureLayout.TREE,
                "Parser dựng cây Expression; các Terminal và Non-terminal cùng interpret(context) rồi kết hợp kết quả từ dưới lên.",
                parts(
                        part("Rule contract", "Expression"),
                        part("Leaf rule", "OrderTotalExpression"),
                        part("Composite rule", "AndExpression"),
                        part("Input data", "OrderContext")
                ),
                link(1, 0, "implements"), link(2, 0, "implements"), link(2, 3, "interprets"));

        putStructure(structures, "Iterator", StructureLayout.LINEAR,
                "Aggregate tạo Iterator; Client gọi hasNext()/next() để duyệt phần tử mà không thấy cấu trúc lưu trữ bên trong.",
                parts(
                        part("Consumer", "Client"),
                        part("Collection", "MenuCollection"),
                        part("Cursor", "ListMenuIterator"),
                        part("Data", "MenuItem")
                ),
                link(0, 1, "requests"), link(1, 2, "creates"), link(2, 3, "traverses"));

        putStructure(structures, "Mediator", StructureLayout.HUB,
                "Các Colleague không gọi trực tiếp nhau; mọi thông điệp đi qua Mediator để giảm phụ thuộc chéo.",
                parts(
                        part("Coordinator", "OrderMediatorHub"),
                        part("Khách", "CustomerComponent"),
                        part("Bếp", "KitchenComponent"),
                        part("Tài xế", "DriverComponent")
                ),
                link(1, 0, "notifies"), link(2, 0, "notifies"), link(0, 3, "coordinates"));

        putStructure(structures, "Memento", StructureLayout.LOOP,
                "Originator tạo snapshot Memento; Caretaker chỉ lưu giữ và trả lại snapshot để Originator phục hồi trạng thái trước đó.",
                parts(
                        part("State owner", "CateringEventOrder"),
                        part("Snapshot", "OrderMemento"),
                        part("History", "OrderDraftStore"),
                        part("Recovered data", "Bản nháp")
                ),
                link(0, 1, "snapshots"), link(1, 2, "stored by"), link(2, 3, "retrieves"),
                link(3, 0, "restores"));

        putStructure(structures, "Observer", StructureLayout.HUB,
                "Khi trạng thái đơn thực sự đổi, OrderSubject báo cho khách, tài xế và nhà hàng đang đăng ký.",
                parts(
                        part("Publisher", "OrderSubject"),
                        part("Khách", "CustomerApp"),
                        part("Tài xế", "DriverApp"),
                        part("Nhà hàng", "RestaurantAdminPage")
                ),
                link(0, 1, "notifies"), link(0, 2, "notifies"), link(0, 3, "notifies"));

        putStructure(structures, "State", StructureLayout.HUB,
                "OrderContext chuyển tiếp thao tác cho OrderState hiện tại. Đơn đã giao hoặc đã hủy có trạng thái kết thúc riêng.",
                parts(
                        part("State owner", "OrderContext"),
                        part("Consumer", "Client"),
                        part("Behavior", "OrderState"),
                        part("Ví dụ", "ShippingState")
                ),
                link(1, 0, "requests"), link(0, 2, "delegates"), link(3, 2, "implements"));

        putStructure(structures, "Strategy", StructureLayout.BRANCH,
                "Context giữ Strategy interface và có thể hoán đổi thuật toán cụ thể mà Client lựa chọn trong lúc chạy.",
                parts(
                        part("Consumer", "Client"),
                        part("Strategy host", "DeliveryFeeCalculator"),
                        part("Tiết kiệm", "EconomicalShipping"),
                        part("Hỏa tốc", "ExpressShipping")
                ),
                link(0, 1, "configures"), link(1, 2, "selects"), link(1, 3, "switches"));

        putStructure(structures, "Template Method", StructureLayout.TREE,
                "AbstractClass cố định trình tự trong templateMethod(); ConcreteClass chỉ ghi đè các primitive operation được cho phép.",
                parts(
                        part("Algorithm base", "OrderProcessTemplate"),
                        part("Giao tận nơi", "DeliveryOrderProcessor"),
                        part("Ăn tại chỗ", "InStoreOrderProcessor"),
                        part("Bước tùy biến", "Đóng gói và giao")
                ),
                link(1, 0, "extends"), link(2, 0, "extends"), link(1, 3, "customizes"));

        putStructure(structures, "Visitor", StructureLayout.DIAMOND,
                "accept(visitor) chọn đúng loại OrderElement; visitor.visit(this) thực hiện lần dispatch thứ hai để chạy báo cáo tương ứng.",
                parts(
                        part("Orchestrator", "Client"),
                        part("Visited object", "OrderElement"),
                        part("Operation set", "OrderVisitor"),
                        part("Ví dụ", "DeliveryOrder")
                ),
                link(0, 1, "accept"), link(0, 2, "provides"), link(1, 3, "dispatch 1"),
                link(3, 2, "dispatch 2"));

        return structures;
    }

    private static void putStructure(Map<String, PatternStructure> structures,
                                     String patternName,
                                     StructureLayout layout,
                                     String mechanism,
                                     List<StructureNode> nodes,
                                     StructureEdge... edges) {
        PatternDetail detail = PATTERNS.get(patternName);
        if (detail == null) {
            throw new IllegalArgumentException("Không tìm thấy pattern: " + patternName);
        }
        structures.put(patternName, new PatternStructure(
                detail.family,
                layout,
                mechanism,
                nodes,
                java.util.Arrays.asList(edges)
        ));
    }

    private static List<StructureNode> parts(StructureNode... nodes) {
        return java.util.Arrays.asList(nodes);
    }

    private static StructureNode part(String role, String name) {
        return new StructureNode(role, name);
    }

    private static StructureEdge link(int fromIndex, int toIndex, String label) {
        return new StructureEdge(fromIndex, toIndex, label);
    }

    private static Map<String, PatternDetail> createPatternCatalog() {
        Map<String, PatternDetail> patterns = new LinkedHashMap<String, PatternDetail>();

        add(patterns, 1, "Singleton", PatternFamily.CREATIONAL, "Single Instance",
                "Bảo đảm một lớp chỉ có một thể hiện và cung cấp điểm truy cập dùng chung trong toàn hệ thống.");
        add(patterns, 2, "Abstract Factory", PatternFamily.CREATIONAL, "Product Families",
                "Tạo các họ đối tượng liên quan mà không phụ thuộc vào lớp cụ thể của từng sản phẩm.");
        add(patterns, 3, "Factory Method", PatternFamily.CREATIONAL, "Deferred Creation",
                "Để lớp con quyết định kiểu đối tượng cụ thể sẽ được khởi tạo cho từng tình huống nghiệp vụ.");
        add(patterns, 4, "Builder", PatternFamily.CREATIONAL, "Step-by-step Build",
                "Tách quá trình dựng đối tượng phức tạp khỏi biểu diễn cuối cùng của đối tượng đó.");
        add(patterns, 5, "Prototype", PatternFamily.CREATIONAL, "Object Cloning",
                "Tạo đối tượng mới bằng cách sao chép một nguyên mẫu đã được cấu hình sẵn.");

        add(patterns, 6, "Adapter", PatternFamily.STRUCTURAL, "Interface Conversion",
                "Chuyển đổi interface hiện có thành interface mà phía Client đang cần sử dụng.");
        add(patterns, 7, "Bridge", PatternFamily.STRUCTURAL, "Decouple Layers",
                "Tách phần trừu tượng khỏi phần triển khai để hai phía có thể thay đổi độc lập.");
        add(patterns, 8, "Composite", PatternFamily.STRUCTURAL, "Tree Structure",
                "Tổ chức đối tượng theo cấu trúc cây và xử lý phần tử đơn lẻ như một nhóm thống nhất.");
        add(patterns, 9, "Decorator", PatternFamily.STRUCTURAL, "Dynamic Features",
                "Bổ sung trách nhiệm cho đối tượng ở thời điểm chạy mà không sửa lớp gốc.");
        add(patterns, 10, "Facade", PatternFamily.STRUCTURAL, "Simplified API",
                "Cung cấp một cổng giao tiếp đơn giản cho một hệ thống con có nhiều thành phần phức tạp.");
        add(patterns, 11, "Flyweight", PatternFamily.STRUCTURAL, "Shared State",
                "Chia sẻ trạng thái dùng chung để giảm số lượng đối tượng và tối ưu bộ nhớ.");
        add(patterns, 12, "Proxy", PatternFamily.STRUCTURAL, "Controlled Access",
                "Dùng đối tượng đại diện để kiểm soát quyền truy cập tới đối tượng thật.");

        add(patterns, 13, "Chain of Responsibility", PatternFamily.BEHAVIORAL, "Handler Pipeline",
                "Kiểm tra tài khoản, tồn kho và số dư theo chuỗi. Bước đầu tiên thất bại dừng xử lý.");
        add(patterns, 14, "Command", PatternFamily.BEHAVIORAL, "Encapsulated Action",
                "Đóng gói một yêu cầu thành đối tượng để hỗ trợ hàng đợi, lịch sử và hoàn tác.");
        add(patterns, 15, "Interpreter", PatternFamily.BEHAVIORAL, "Rule Evaluation",
                "Biểu diễn ngữ pháp thành cây biểu thức và thông dịch quy tắc trên dữ liệu thực tế.");
        add(patterns, 16, "Iterator", PatternFamily.BEHAVIORAL, "Sequential Access",
                "Duyệt tuần tự tập hợp mà không để lộ cấu trúc lưu trữ bên trong.");
        add(patterns, 17, "Mediator", PatternFamily.BEHAVIORAL, "Central Coordination",
                "Điều phối giao tiếp giữa nhiều đối tượng thông qua một trung tâm trung gian.");
        add(patterns, 18, "Memento", PatternFamily.BEHAVIORAL, "State Snapshot",
                "Lưu và phục hồi trạng thái trước đó mà không phá vỡ tính đóng gói của đối tượng.");
        add(patterns, 19, "Observer", PatternFamily.BEHAVIORAL, "Event Subscription",
                "Tự động thông báo cho nhiều đối tượng phụ thuộc khi trạng thái nguồn thay đổi.");
        add(patterns, 20, "State", PatternFamily.BEHAVIORAL, "State-driven Behavior",
                "Cho phép đối tượng thay đổi hành vi khi trạng thái nội tại của nó thay đổi.");
        add(patterns, 21, "Strategy", PatternFamily.BEHAVIORAL, "Interchangeable Logic",
                "Đóng gói các thuật toán để lựa chọn và thay thế linh hoạt trong lúc chạy.");
        add(patterns, 22, "Template Method", PatternFamily.BEHAVIORAL, "Algorithm Skeleton",
                "Định nghĩa khung thuật toán chung và để lớp con tùy biến một số bước cụ thể.");
        add(patterns, 23, "Visitor", PatternFamily.BEHAVIORAL, "Double Dispatch",
                "Bổ sung thao tác mới trên nhiều loại đơn hàng bằng Double Dispatch mà không sửa logic bên trong.");

        return patterns;
    }

    private static void add(Map<String, PatternDetail> patterns,
                            int number,
                            String name,
                            PatternFamily family,
                            String intent,
                            String description) {
        patterns.put(name, new PatternDetail(number, name, family, intent, description));
    }

    private enum StructureLayout {
        LINEAR,
        HUB,
        TREE,
        BRANCH,
        DIAMOND,
        LOOP
    }

    private enum PatternFamily {
        CREATIONAL("Creational", "CR", "category-dot-creational"),
        STRUCTURAL("Structural", "ST", "category-dot-structural"),
        BEHAVIORAL("Behavioral", "BH", "category-dot-behavioral");

        private final String displayName;
        private final String shortCode;
        private final String dotStyleClass;

        PatternFamily(String displayName, String shortCode, String dotStyleClass) {
            this.displayName = displayName;
            this.shortCode = shortCode;
            this.dotStyleClass = dotStyleClass;
        }
    }

    private enum ExecutionState {
        IDLE("Sẵn sàng", "Có thể chạy mô phỏng", "status-idle", "ready-idle"),
        RUNNING("Đang chạy", "Đang mô phỏng", "status-running", "ready-running"),
        SUCCESS("Hoàn tất", "Mô phỏng hoàn tất", "status-success", "ready-success"),
        ERROR("Thất bại", "Xem kết quả kiểm tra", "status-error", "ready-error");

        private final String chipText;
        private final String readyText;
        private final String statusStyleClass;
        private final String readyStyleClass;

        ExecutionState(String chipText,
                       String readyText,
                       String statusStyleClass,
                       String readyStyleClass) {
            this.chipText = chipText;
            this.readyText = readyText;
            this.statusStyleClass = statusStyleClass;
            this.readyStyleClass = readyStyleClass;
        }
    }

    private enum ToastType {
        SUCCESS("✓", "toast-success"),
        WARNING("!", "toast-warning"),
        ERROR("×", "toast-error");

        private final String icon;
        private final String styleClass;

        ToastType(String icon, String styleClass) {
            this.icon = icon;
            this.styleClass = styleClass;
        }
    }

    private static final class PatternDetail {
        private final int number;
        private final String name;
        private final PatternFamily family;
        private final String intent;
        private final String description;

        private PatternDetail(int number,
                              String name,
                              PatternFamily family,
                              String intent,
                              String description) {
            this.number = number;
            this.name = name;
            this.family = family;
            this.intent = intent;
            this.description = description;
        }
    }

    private static final class PatternStructure {
        private final PatternFamily family;
        private final StructureLayout layout;
        private final String mechanism;
        private final List<StructureNode> nodes;
        private final List<StructureEdge> edges;

        private PatternStructure(PatternFamily family,
                                 StructureLayout layout,
                                 String mechanism,
                                 List<StructureNode> nodes,
                                 List<StructureEdge> edges) {
            this.family = family;
            this.layout = layout;
            this.mechanism = mechanism;
            this.nodes = nodes;
            this.edges = edges;
        }
    }

    private static final class StructureNode {
        private final String role;
        private final String name;

        private StructureNode(String role, String name) {
            this.role = role;
            this.name = name;
        }
    }

    private static final class StructureEdge {
        private final int fromIndex;
        private final int toIndex;
        private final String label;

        private StructureEdge(int fromIndex, int toIndex, String label) {
            this.fromIndex = fromIndex;
            this.toIndex = toIndex;
            this.label = label;
        }
    }
}
