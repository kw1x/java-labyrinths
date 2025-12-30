package academy.maze.util;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import java.util.HashSet;
import java.util.Set;

/** Рендерер для визуализации лабиринта в консоли. Отвечает за отображение лабиринта с возможным путем. */
public class MazeRenderer {
    private static final char WALL_CHAR = '#';
    private static final char PATH_CHAR = ' ';
    private static final char START_CHAR = 'O';
    private static final char END_CHAR = 'X';
    private static final char SOLUTION_CHAR = '.';

    /**
     * Рендерит лабиринт в строковое представление.
     *
     * @param maze лабиринт для отображения
     * @return строковое представление лабиринта
     */
    public String render(Maze maze) {
        return render(maze, null, null, null);
    }

    /**
     * Рендерит лабиринт с путем решения.
     *
     * @param maze лабиринт для отображения
     * @param path путь решения (может быть null)
     * @param start начальная точка (может быть null)
     * @param end конечная точка (может быть null)
     * @return строковое представление лабиринта с путем
     */
    public String render(Maze maze, Path path, Point start, Point end) {
        CellType[][] cells = maze.cells();
        StringBuilder sb = new StringBuilder();

        // Создаем множество точек пути для быстрого поиска
        Set<Point> pathPoints = new HashSet<>();
        if (path != null && path.points().length > 0) {
            for (Point point : path.points()) {
                pathPoints.add(point);
            }
        }

        for (int y = 0; y < cells.length; y++) {
            for (int x = 0; x < cells[y].length; x++) {
                Point current = new Point(x, y);

                // Определяем символ для текущей ячейки
                char symbol;
                if (start != null && current.equals(start)) {
                    symbol = START_CHAR;
                } else if (end != null && current.equals(end)) {
                    symbol = END_CHAR;
                } else if (pathPoints.contains(current)) {
                    symbol = SOLUTION_CHAR;
                } else if (cells[y][x] == CellType.WALL) {
                    symbol = WALL_CHAR;
                } else {
                    symbol = PATH_CHAR;
                }

                sb.append(symbol);
            }
            sb.append('\n');
        }

        return sb.toString();
    }
}
