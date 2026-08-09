import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

/** Mutable drawing surface. Coordinates are one-based, as required by the command specification. */
public final class Canvas {
    private final int width;
    private final int height;
    private final char[][] pixels;

    public Canvas(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Canvas dimensions must be positive");
        }
        this.width = width;
        this.height = height;
        this.pixels = new char[height][width];
        for (char[] row : pixels) Arrays.fill(row, ' ');
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        validatePoint(x1, y1);
        validatePoint(x2, y2);
        if (x1 != x2 && y1 != y2) {
            throw new IllegalArgumentException("Only horizontal or vertical lines are supported");
        }
        if (x1 == x2) {
            int from = Math.min(y1, y2), to = Math.max(y1, y2);
            for (int y = from; y <= to; y++) pixels[y - 1][x1 - 1] = 'x';
        } else {
            int from = Math.min(x1, x2), to = Math.max(x1, x2);
            for (int x = from; x <= to; x++) pixels[y1 - 1][x - 1] = 'x';
        }
    }

    public void drawRectangle(int x1, int y1, int x2, int y2) {
        validatePoint(x1, y1);
        validatePoint(x2, y2);
        if (x1 > x2 || y1 > y2) {
            throw new IllegalArgumentException("Rectangle requires upper-left and lower-right corners");
        }
        drawLine(x1, y1, x2, y1);
        drawLine(x1, y2, x2, y2);
        drawLine(x1, y1, x1, y2);
        drawLine(x2, y1, x2, y2);
    }

    public void fill(int x, int y, char colour) {
        validatePoint(x, y);
        char original = pixels[y - 1][x - 1];
        if (original == colour) return;
        Deque<Point> pending = new ArrayDeque<>();
        pending.add(new Point(x - 1, y - 1));
        while (!pending.isEmpty()) {
            Point point = pending.removeFirst();
            if (!inside(point.x, point.y) || pixels[point.y][point.x] != original) continue;
            pixels[point.y][point.x] = colour;
            pending.add(new Point(point.x + 1, point.y));
            pending.add(new Point(point.x - 1, point.y));
            pending.add(new Point(point.x, point.y + 1));
            pending.add(new Point(point.x, point.y - 1));
        }
    }

    private void validatePoint(int x, int y) {
        if (!inside(x - 1, y - 1)) throw new IllegalArgumentException("Point is outside the canvas");
    }

    private boolean inside(int x, int y) { return x >= 0 && x < width && y >= 0 && y < height; }

    @Override public String toString() {
        StringBuilder result = new StringBuilder();
        String border = "-".repeat(width + 2);
        result.append(border).append('\n');
        for (char[] row : pixels) result.append('|').append(row).append('|').append('\n');
        result.append(border);
        return result.toString();
    }

    private static final class Point {
        private final int x, y;
        private Point(int x, int y) { this.x = x; this.y = y; }
    }
}
