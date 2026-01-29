package academy.maze.solvers;

import academy.maze.dto.CellType;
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
public class DijkstraSolver extends AbstractMazeSolver {

    @Override
    protected Path findPath(CellType[][] cells, Point start, Point end) {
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
        return EMPTY_PATH;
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
