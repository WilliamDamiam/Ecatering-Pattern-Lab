package vn.edu.patterrnsdemo;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Group;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.scene.shape.Polygon;
import javafx.scene.shape.Polyline;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import vn.edu.patterrnsdemo.uml.UmlDiagram;
import vn.edu.patterrnsdemo.uml.UmlDiagram.RelationKind;

/** Scrollable UML class diagram with zoom and an editable PlantUML export. */
public final class UmlDiagramView extends BorderPane {
    private static final double PAD = 30;
    private static final double GAP = 54;
    private static final double MIN_ZOOM = 0.15;
    private static final double MAX_ZOOM = 2.0;
    private static final Font TITLE = Font.font("Segoe UI", FontWeight.BOLD, 15);
    private static final Font MEMBER = Font.font("Consolas", 12);
    private static final Font CAPTION = Font.font("Segoe UI", FontWeight.SEMI_BOLD, 10);
    private static final Color BOARD = Color.web("#101f30");
    private static final Color MINT = Color.web("#91efd4");
    private static final Color VIOLET = Color.web("#c7b5fb");
    private static final Color BLUE = Color.web("#8ad6ed");

    private final ScrollPane scroll = new ScrollPane();
    private final StackPane sheet = new StackPane();
    private final Pane graph = new Pane();
    private final Scale scale = new Scale(1, 1);
    private final Label scaleLabel = new Label();
    private final Label counts = new Label();
    private final Button smaller = button("−", "Thu nhỏ");
    private final Button larger = button("+", "Phóng to");
    private final Button fit = button("Vừa khung", "Hiển thị toàn bộ sơ đồ");
    private final Button export = button("Xuất .puml", "Lưu sơ đồ dưới dạng mã PlantUML");
    private UmlDiagram diagram;
    private double graphWidth, graphHeight;
    private boolean autoFit = true;
    private boolean fitAll;

    public UmlDiagramView() {
        getStyleClass().add("uml-view");
        getStylesheets().add(UmlDiagramView.class.getResource("uml.css").toExternalForm());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        scaleLabel.getStyleClass().add("uml-zoom");
        counts.getStyleClass().add("uml-counts");
        HBox toolbar = new HBox(5, counts, spacer, smaller, scaleLabel, larger, fit, export);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.getStyleClass().add("uml-toolbar");
        setTop(toolbar);
        graph.getTransforms().add(scale);
        scroll.setContent(sheet);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setPannable(true);
        scroll.setMinSize(0, 0);
        scroll.getStyleClass().add("uml-scroll");
        sheet.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        setCenter(scroll);
        smaller.setOnAction(e -> zoomBy(1 / 1.25));
        larger.setOnAction(e -> zoomBy(1.25));
        fit.setOnAction(e -> {
            autoFit = true;
            fitAll = true;
            fitGraph();
        });
        export.setOnAction(e -> exportDiagram());
        scroll.viewportBoundsProperty().addListener((obs, before, after) -> fitGraph());
        showDiagram(null);
    }

    private static Button button(String title, String help) {
        Button button = new Button(title);
        button.getStyleClass().add("uml-button");
        button.setAccessibleText(help);
        button.setTooltip(new Tooltip(help));
        return button;
    }

    public void showDiagram(UmlDiagram next) {
        if (diagram == next && !sheet.getChildren().isEmpty()) {
            return;
        }
        diagram = next;
        graph.getChildren().clear();
        fit.setDisable(next == null);
        export.setDisable(next == null);
        smaller.setDisable(next == null);
        larger.setDisable(next == null);
        if (next == null) {
            counts.setText("");
            scaleLabel.setText("");
            sheet.setPrefSize(0, 0);
            Label empty = new Label("Chọn một mẫu để xem sơ đồ UML.");
            empty.getStyleClass().add("uml-counts");
            sheet.getChildren().setAll(empty);
            return;
        }
        counts.setText(next.types().size() + " kiểu  ·  " + next.relations().size() + " quan hệ");
        draw(next);
        sheet.getChildren().setAll(new Group(graph));
        autoFit = true;
        fitAll = false;
        scroll.setHvalue(0);
        scroll.setVvalue(0);
        fitGraph();
    }

    private void zoomBy(double factor) {
        autoFit = false;
        applyZoom(scale.getX() * factor);
    }

    private void fitGraph() {
        Bounds view = scroll.getViewportBounds();
        if (!autoFit || diagram == null || view.getWidth() <= 2 || view.getHeight() <= 2) return;
        double fraction = Math.min((view.getWidth() - 2) / graphWidth, (view.getHeight() - 2) / graphHeight);
        applyZoom(Math.clamp(fraction, fitAll ? MIN_ZOOM : 0.78, 1.0));
    }

    private void applyZoom(double requested) {
        double zoom = Math.clamp(requested, MIN_ZOOM, MAX_ZOOM);
        scale.setX(zoom);
        scale.setY(zoom);
        sheet.setPrefSize(graphWidth * zoom, graphHeight * zoom);
        scaleLabel.setText(Math.round(zoom * 100) + "%");
        smaller.setDisable(zoom == MIN_ZOOM);
        larger.setDisable(zoom == MAX_ZOOM);
    }

    private void draw(UmlDiagram model) {
        int count = model.types().size();
        int columns = Math.min(count, count <= 4 ? 2 : 3);
        int rows = Math.ceilDiv(count, columns);
        List<UmlDiagram.Type> ordered = arrangeTypes(model, columns);
        double width = 175;
        for (var type : model.types()) {
            width = Math.max(width, textWidth(type.name(), TITLE) + 26);
            for (String member : type.members()) width = Math.max(width, textWidth(member, MEMBER) + 26);
        }
        width = Math.min(Math.ceil(width), 274);
        List<Group> cards = new ArrayList<>();
        double[] rowHeights = new double[rows];
        for (int i = 0; i < count; i++) {
            Group card = card(ordered.get(i), width);
            cards.add(card);
            rowHeights[i / columns] = Math.max(rowHeights[i / columns], card.getLayoutBounds().getHeight());
        }
        Map<String, Rectangle2D> boxes = new LinkedHashMap<>();
        double y = PAD;
        for (int i = 0; i < count; i++) {
            int col = i % columns, row = i / columns;
            if (col == 0 && row > 0) y += rowHeights[row-1] + GAP;
            int rowSize = Math.min(columns, count - row * columns);
            double x = PAD + (col + (columns - rowSize) / 2.0) * (width + GAP);
            Group card = cards.get(i);
            card.relocate(x, y);
            boxes.put(ordered.get(i).name(), new Rectangle2D(x, y, width, card.getLayoutBounds().getHeight()));
        }
        graphWidth = PAD * 2 + columns * width + (columns - 1) * GAP;
        graphHeight = y + rowHeights[rows-1] + PAD;
        graph.setPrefSize(graphWidth, graphHeight);
        graph.resize(graphWidth, graphHeight);
        drawRelations(model, boxes);
        graph.getChildren().addAll(cards);
    }

    /** Keep related classes close and place supertypes above their implementations when space permits. */
    private static List<UmlDiagram.Type> arrangeTypes(UmlDiagram model, int columns) {
        List<UmlDiagram.Type> order = new ArrayList<>(model.types());
        double best = layoutCost(order, model.relations(), columns);
        boolean improved;
        do {
            improved = false;
            for (int i = 0; i < order.size(); i++) {
                for (int j = i + 1; j < order.size(); j++) {
                    Collections.swap(order, i, j);
                    double cost = layoutCost(order, model.relations(), columns);
                    if (cost < best - 0.001) {
                        best = cost;
                        improved = true;
                    } else {
                        Collections.swap(order, i, j);
                    }
                }
            }
        } while (improved);
        return order;
    }

    private static double layoutCost(List<UmlDiagram.Type> order, List<UmlDiagram.Relation> relations, int cols) {
        Map<String, Point2D> positions = new HashMap<>();
        for (int i = 0; i < order.size(); i++) {
            int row = i / cols;
            int rowSize = Math.min(cols, order.size() - row * cols);
            positions.put(order.get(i).name(), new Point2D(i % cols + (cols - rowSize) / 2.0, row));
        }
        double cost = 0;
        for (var relation : relations) {
            Point2D from = positions.get(relation.from()), to = positions.get(relation.to());
            double dy = to.getY() - from.getY();
            cost += 1.15 * Math.abs(to.getX() - from.getX()) + Math.abs(dy);
            if (relation.kind() == RelationKind.EXTENDS || relation.kind() == RelationKind.IMPLEMENTS) {
                cost += dy > 0 ? 2.5 * dy : dy == 0 ? 0.6 : 0;
            }
        }
        return cost;
    }

    private static Group card(UmlDiagram.Type type, double width) {
        Color accent = switch (type.kind()) {
            case INTERFACE -> MINT;
            case ABSTRACT -> VIOLET;
            case ENUM -> Color.web("#ffce90");
            case CLASS -> BLUE;
        };
        Group group = new Group();
        group.getStyleClass().add("uml-class");
        String kind = type.kind().name().toLowerCase(Locale.ROOT);
        double y = addText(group, "«" + kind + "»", CAPTION, accent, width, 8);
        y = addText(group, type.name(), TITLE, Color.web("#f0f6fb"), width, y + 1) + 9;
        if (!type.members().isEmpty()) {
            Line separator = new Line(0, y, width, y);
            separator.setStroke(Color.web("#38506a"));
            group.getChildren().add(separator);
            y += 7;
            for (String member : type.members()) {
                y = addText(group, member, MEMBER, Color.web("#d6e2eb"), width, y) + 3;
            }
            y += 5;
        }
        Rectangle background = new Rectangle(width, Math.ceil(y));
        background.setArcWidth(10);
        background.setArcHeight(10);
        background.setFill(Color.web("#1a3042"));
        background.setStroke(accent.deriveColor(0, 0.72, 0.75, 1));
        background.setStrokeType(javafx.scene.shape.StrokeType.INSIDE);
        group.getChildren().addFirst(background);
        group.setAccessibleText(type.name() + ", " + kind + ", " + String.join(", ", type.members()));
        return group;
    }

    private static double addText(Group group, String value, Font font, Color color, double width, double y) {
        Text text = new Text(value);
        text.setFont(font);
        text.setFill(color);
        text.setWrappingWidth(width - 24);
        text.relocate(12, y);
        group.getChildren().add(text);
        return y + text.getLayoutBounds().getHeight();
    }

    private static double textWidth(String value, Font font) {
        Text text = new Text(value);
        text.setFont(font);
        return text.getLayoutBounds().getWidth();
    }

    private void drawRelations(UmlDiagram model, Map<String, Rectangle2D> boxes) {
        Map<String, Integer> degrees = new HashMap<>(), used = new HashMap<>();
        for (var relation : model.relations()) {
            degrees.merge(relation.from(), 1, Integer::sum);
            degrees.merge(relation.to(), 1, Integer::sum);
        }
        UmlEdgeRouter router = new UmlEdgeRouter(boxes.values());
        List<Rectangle2D> occupied = new ArrayList<>(boxes.values());
        Group labels = new Group();
        labels.setMouseTransparent(true);
        for (var relation : model.relations()) {
            double start = portPosition(relation.from(), degrees, used);
            double end = portPosition(relation.to(), degrees, used);
            var points = router.route(boxes.get(relation.from()), start, boxes.get(relation.to()), end);
            if (points.size() < 2) throw new IllegalStateException("Không định tuyến được " + relation);
            Group edge = edge(relation, points);
            graph.getChildren().add(edge);
            if (!relation.label().isBlank()) addEdgeLabel(labels, relation.label(), points, occupied);
        }
        graph.getChildren().add(labels);
    }

    /** Place optional role labels on clear horizontal runs. A tooltip also exposes every role. */
    private static void addEdgeLabel(Group labels, String value, List<Point2D> path, List<Rectangle2D> occupied) {
        Text label = new Text(value);
        label.setFont(CAPTION);
        label.setFill(Color.web("#c8dce7"));
        double width = Math.ceil(label.getLayoutBounds().getWidth()) + 10;
        double height = Math.ceil(label.getLayoutBounds().getHeight()) + 3;
        for (int i = 1; i < path.size(); i++) {
            var a = path.get(i - 1);
            var b = path.get(i);
            if (a.getY() != b.getY() || Math.abs(a.getX() - b.getX()) < width + 14) continue;
            double x = (a.getX() + b.getX() - width) / 2;
            for (double y : new double[]{a.getY() - height - 2, a.getY() + 2}) {
                Rectangle2D area = new Rectangle2D(x - 2, y - 1, width + 4, height + 2);
                if (occupied.stream().anyMatch(area::intersects)) continue;
                Rectangle backing = new Rectangle(x, y, width, height);
                backing.setFill(BOARD);
                label.relocate(x + 5, y + 1);
                labels.getChildren().addAll(backing, label);
                occupied.add(area);
                return;
            }
        }
    }

    private static double portPosition(String name, Map<String, Integer> degrees, Map<String, Integer> used) {
        int index = used.merge(name, 1, Integer::sum);
        return 0.12 + 0.76 * index / (degrees.get(name) + 1.0);
    }

    private static Group edge(UmlDiagram.Relation relation, List<Point2D> points) {
        RelationKind kind = relation.kind();
        boolean hierarchy = kind == RelationKind.EXTENDS || kind == RelationKind.IMPLEMENTS;
        boolean owner = kind == RelationKind.AGGREGATION || kind == RelationKind.COMPOSITION;
        Color color = hierarchy ? MINT : owner ? VIOLET : BLUE;
        Polyline line = new Polyline();
        for (Point2D point : points) line.getPoints().addAll(point.getX(), point.getY());
        line.setFill(null);
        line.setStroke(color);
        line.setStrokeWidth(1.6);
        if (kind == RelationKind.DEPENDENCY || kind == RelationKind.IMPLEMENTS) {
            line.getStrokeDashArray().addAll(6.0, 4.0);
        }
        Point2D tip = owner ? points.getFirst() : points.getLast();
        Point2D previous = owner ? points.get(1) : points.get(points.size() - 2);
        Point2D inward = previous.subtract(tip).normalize();
        Point2D side = new Point2D(-inward.getY(), inward.getX());
        Point2D left = tip.add(inward.multiply(owner ? 7 : 11)).add(side.multiply(5));
        Point2D right = tip.add(inward.multiply(owner ? 7 : 11)).subtract(side.multiply(5));
        Shape head;
        if (owner) {
            Point2D back = tip.add(inward.multiply(14));
            head = new Polygon(tip.getX(), tip.getY(), left.getX(), left.getY(),
                    back.getX(), back.getY(), right.getX(), right.getY());
            head.setFill(kind == RelationKind.COMPOSITION ? color : BOARD);
        } else if (hierarchy) {
            head = new Polygon(tip.getX(), tip.getY(), left.getX(), left.getY(), right.getX(), right.getY());
            head.setFill(BOARD);
        } else {
            head = new Polyline(left.getX(), left.getY(), tip.getX(), tip.getY(), right.getX(), right.getY());
            head.setFill(null);
        }
        head.setStroke(color);
        head.setStrokeWidth(1.6);
        Polyline hit = new Polyline();
        hit.getPoints().setAll(line.getPoints());
        hit.setFill(null);
        hit.setStroke(Color.TRANSPARENT);
        hit.setStrokeWidth(12);
        Group group = new Group(hit, line, head);
        group.setPickOnBounds(false);
        group.getStyleClass().add("uml-edge");
        String detail = relation.from() + " → " + relation.to() + "\n" + relationName(kind);
        if (!relation.label().isBlank()) detail += " · " + relation.label();
        Tooltip.install(group, new Tooltip(detail));
        group.setAccessibleText(detail);
        return group;
    }

    private static String relationName(RelationKind kind) {
        return switch (kind) {
            case EXTENDS -> "Kế thừa";
            case IMPLEMENTS -> "Hiện thực hóa";
            case ASSOCIATION -> "Liên kết";
            case AGGREGATION -> "Kết tập";
            case COMPOSITION -> "Hợp thành";
            case DEPENDENCY -> "Phụ thuộc";
        };
    }

    private void exportDiagram() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Lưu sơ đồ PlantUML");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PlantUML (*.puml)", "*.puml"));
        chooser.setInitialFileName(diagram.name().replace(' ', '-') + ".puml");
        File file = chooser.showSaveDialog(getScene().getWindow());
        if (file == null) return;
        try {
            PlantUmlExport.save(diagram, file.toPath());
        } catch (IOException ex) {
            Alert error = new Alert(Alert.AlertType.ERROR);
            error.initOwner(getScene().getWindow());
            error.setHeaderText("Không lưu được sơ đồ UML");
            error.setContentText(ex.getLocalizedMessage());
            error.show();
        }
    }
}
