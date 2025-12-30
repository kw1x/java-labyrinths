package academy.maze.solvers;

import academy.maze.Solver;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/** Решатель лабиринта с использованием алгоритма Дейкстры. Находит кратчайший путь между двумя точками в лабиринте. */
public class DijkstraSolver implements Solver {
    private static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

    @Override
    public Path solve(Maze maze, Point start, Point end) {
        CellType[][] cells = maze.cells();

        // Валидация входных данных
        if (!isValid(cells, start) || !isValid(cells, end)) {
            return new Path(new Point[0]);
        }

        if (cells[start.y()][start.x()] == CellType.WALL || cells[end.y()][end.x()] == CellType.WALL) {
            return new Path(new Point[0]);
        }

        // Приоритетная очередь для Дейкстры
        PriorityQueue<Node> queue = new PriorityQueue<>(Comparator.comparingDouble(node -> node.distance));

        // Карты для хранения расстояний и предков
        Map<Point, Double> distances = new HashMap<>();
        Map<Point, Point> previous = new HashMap<>();

        // Инициализация начальной точки
        distances.put(start, 0.0);
        queue.add(new Node(start, 0.0));

        while (!queue.isEmpty()) {
            Node current = queue.poll();

            // Если достигли цели, восстанавливаем путь
            if (current.point.equals(end)) {
                return reconstructPath(previous, current.point);
            }

            // Если нашли более короткий путь к этой точке, пропускаем
            if (current.distance > distances.getOrDefault(current.point, Double.POSITIVE_INFINITY)) {
                continue;
            }

            // Проверяем всех соседей
            for (int[] dir : DIRECTIONS) {
                int newX = current.point.x() + dir[0];
                int newY = current.point.y() + dir[1];
                Point neighbor = new Point(newX, newY);

                // Проверяем валидность соседа
                if (!isValid(cells, neighbor) || cells[newY][newX] == CellType.WALL) {
                    continue;
                }

                double newDistance = current.distance + 1.0;

                // Если нашли более короткий путь к соседу
                if (newDistance < distances.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    distances.put(neighbor, newDistance);
                    previous.put(neighbor, current.point);
                    queue.add(new Node(neighbor, newDistance));
                }
            }
        }

        // Путь не найден
        return new Path(new Point[0]);
    }

    private boolean isValid(CellType[][] cells, Point point) {
        return point.y() >= 0 && point.y() < cells.length && point.x() >= 0 && point.x() < cells[0].length;
    }

    private Path reconstructPath(Map<Point, Point> previous, Point current) {
        List<Point> path = new ArrayList<>();
        path.add(current);

        while (previous.containsKey(current)) {
            current = previous.get(current);
            path.add(current);
        }

        Collections.reverse(path);
        return new Path(path.toArray(new Point[0]));
    }

    private record Node(Point point, double distance) {}
}
