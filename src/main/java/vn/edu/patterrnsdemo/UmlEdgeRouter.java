package vn.edu.patterrnsdemo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;

/** Orthogonal paths travel through gaps between cards, including reflexive associations. */
final class UmlEdgeRouter {
    private static final double STUB = 16;
    private final Collection<Rectangle2D> boxes;
    private final Set<Double> xLanes = new LinkedHashSet<>();
    private final Set<Double> yLanes = new LinkedHashSet<>();
    private final List<Segment> occupied = new ArrayList<>();

    UmlEdgeRouter(Collection<Rectangle2D> boxes) {
        this.boxes = boxes;
        for (var box : boxes) {
            xLanes.add(box.getMinX() - STUB);
            xLanes.add(box.getMaxX() + STUB);
            yLanes.add(box.getMinY() - STUB);
            yLanes.add(box.getMaxY() + STUB);
        }
    }

    List<Point2D> route(Rectangle2D from, double fromPosition, Rectangle2D to, double toPosition) {
        List<Point2D> best = List.of();
        double shortest = Double.POSITIVE_INFINITY;
        for (var start : ports(from, fromPosition)) {
            for (var end : ports(to, toPosition)) {
                Point2D a = start.outside(), b = end.outside();
                List<List<Point2D>> bends = new ArrayList<>();
                bends.add(List.of(new Point2D(a.getX(), b.getY())));
                bends.add(List.of(new Point2D(b.getX(), a.getY())));
                for (double x : xLanes) {
                    bends.add(List.of(new Point2D(x, a.getY()), new Point2D(x, b.getY())));
                }
                for (double y : yLanes) {
                    bends.add(List.of(new Point2D(a.getX(), y), new Point2D(b.getX(), y)));
                }
                for (var bend : bends) {
                    List<Point2D> path = new ArrayList<>();
                    path.add(start.anchor());
                    path.add(a);
                    path.addAll(bend);
                    path.add(b);
                    path.add(end.anchor());
                    var clean = simplify(path);
                    if (clean.size() < 2) continue;
                    double score = score(clean);
                    if (score < shortest) {
                        shortest = score;
                        best = clean;
                    }
                }
            }
        }
        for (int i = 1; i < best.size(); i++) occupied.add(new Segment(best.get(i-1), best.get(i)));
        return best;
    }

    private static List<Port> ports(Rectangle2D r, double fraction) {
        double x = r.getMinX() + r.getWidth() * fraction;
        double y = r.getMinY() + r.getHeight() * fraction;
        return List.of(
                new Port(new Point2D(x, r.getMinY()), new Point2D(x, r.getMinY() - STUB)),
                new Port(new Point2D(x, r.getMaxY()), new Point2D(x, r.getMaxY() + STUB)),
                new Port(new Point2D(r.getMinX(), y), new Point2D(r.getMinX() - STUB, y)),
                new Port(new Point2D(r.getMaxX(), y), new Point2D(r.getMaxX() + STUB, y)));
    }

    private static List<Point2D> simplify(List<Point2D> path) {
        List<Point2D> clean = new ArrayList<>();
        for (var p : path) {
            if (!clean.isEmpty() && clean.getLast().equals(p)) continue;
            if (clean.size() >= 2) {
                var last = clean.getLast();
                var prior = clean.get(clean.size() - 2);
                var nextDirection = p.subtract(last);
                var oldDirection = last.subtract(prior);
                if (oldDirection.dotProduct(nextDirection) < 0) return List.of();
                if (oldDirection.dotProduct(nextDirection) > 0) clean.removeLast();
            }
            clean.add(p);
        }
        return clean;
    }

    private double score(List<Point2D> path) {
        double cost = (path.size() - 2) * 24;
        for (int i = 1; i < path.size(); i++) {
            Segment segment = new Segment(path.get(i-1), path.get(i));
            for (var box : boxes) {
                if (segment.minX() < box.getMaxX() && segment.maxX() > box.getMinX()
                        && segment.minY() < box.getMaxY() && segment.maxY() > box.getMinY()) {
                    return Double.POSITIVE_INFINITY;
                }
            }
            cost += segment.a.distance(segment.b);
            for (var used : occupied) cost += segment.crossingCost(used);
        }
        return cost;
    }

    private record Port(Point2D anchor, Point2D outside) {}

    private record Segment(Point2D a, Point2D b) {
        double minX() { return Math.min(a.getX(), b.getX()); }
        double maxX() { return Math.max(a.getX(), b.getX()); }
        double minY() { return Math.min(a.getY(), b.getY()); }
        double maxY() { return Math.max(a.getY(), b.getY()); }

        double crossingCost(Segment other) {
            double overlapX = Math.min(maxX(), other.maxX()) - Math.max(minX(), other.minX());
            double overlapY = Math.min(maxY(), other.maxY()) - Math.max(minY(), other.minY());
            if (overlapX < 0 || overlapY < 0) return 0;
            return 20 + 3 * (overlapX + overlapY);
        }
    }
}
