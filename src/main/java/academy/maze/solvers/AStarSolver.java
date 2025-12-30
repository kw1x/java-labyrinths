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

/**
 * Решатель лабиринта с использованием алгоритма A* (A-star). Использует эвристическую функцию (манхэттенское
 * расстояние) для оптимизации поиска.
 */
public class AStarSolver implements Solver {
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

        // Приоритетная очередь для A*
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(node -> node.fScore));

        // Карты для хранения стоимостей и предков
        Map<Point, Double> gScore = new HashMap<>();
        Map<Point, Point> cameFrom = new HashMap<>();

        // Инициализация начальной точки
        gScore.put(start, 0.0);
        openSet.add(new Node(start, 0.0, heuristic(start, end)));

        while (!openSet.isEmpty()) {
            Node current = openSet.poll();

            // Если достигли цели, восстанавливаем путь
            if (current.point.equals(end)) {
                return reconstructPath(cameFrom, current.point);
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

                double tentativeGScore = gScore.get(current.point) + 1.0;

                // Если нашли лучший путь к соседу
                if (tentativeGScore < gScore.getOrDefault(neighbor, Double.POSITIVE_INFINITY)) {
                    cameFrom.put(neighbor, current.point);
                    gScore.put(neighbor, tentativeGScore);
                    double fScore = tentativeGScore + heuristic(neighbor, end);
                    openSet.add(new Node(neighbor, tentativeGScore, fScore));
                }
            }
        }

        // Путь не найден
        return new Path(new Point[0]);
    }

    private double heuristic(Point a, Point b) {
        // Манхэттенское расстояние
        return Math.abs(a.x() - b.x()) + Math.abs(a.y() - b.y());
    }

    private boolean isValid(CellType[][] cells, Point point) {
        return point.y() >= 0 && point.y() < cells.length && point.x() >= 0 && point.x() < cells[0].length;
    }

    private Path reconstructPath(Map<Point, Point> cameFrom, Point current) {
        List<Point> path = new ArrayList<>();
        path.add(current);

        while (cameFrom.containsKey(current)) {
            current = cameFrom.get(current);
            path.add(current);
        }

        Collections.reverse(path);
        return new Path(path.toArray(new Point[0]));
    }

    private record Node(Point point, double gScore, double fScore) {}
}
