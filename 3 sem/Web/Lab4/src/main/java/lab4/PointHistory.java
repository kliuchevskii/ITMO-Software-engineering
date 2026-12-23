package lab4;

import java.time.*;
import java.util.*;
import org.springframework.stereotype.Component;

@Component
public class PointHistory {
    public record Point(String x, String y, int radius, boolean hit) {}
    public record Stats(int total, int hits, int misses, ZonedDateTime cleared) {}
    private final List<Point> points = new ArrayList<>();
    private int hits;
    private ZonedDateTime cleared;

    public synchronized void add(Point point) {
        points.add(point);
        if (point.hit()) hits++;
    }

    public synchronized List<Point> rows() { return List.copyOf(points); }

    public synchronized Stats stats() {
        return new Stats(points.size(), hits, points.size() - hits, cleared);
    }

    public synchronized void clear() {
        points.clear();
        hits = 0;
        cleared = ZonedDateTime.now(ZoneId.of("Europe/Moscow"));
    }
}
