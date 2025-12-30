package academy.maze.solvers;

import academy.maze.Solver;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;

/**
 * Абстрактный базовый класс для решателей лабиринтов. Содержит общую логику валидации входных данных и проверки
 * корректности точек, которая используется всеми конкретными алгоритмами поиска пути. Следует принципу DRY (Don't
 * Repeat Yourself), устраняя дублирование кода между различными алгоритмами решения.
 */
public abstract class AbstractMazeSolver implements Solver {
    /** Направления движения: право, вниз, влево, вверх. */
    static final int[][] DIRECTIONS = {{0, 1}, {1, 0}, {0, -1}, {-1, 0}};

    /** Пустой путь, возвращаемый когда решение не найдено. */
    protected static final Path EMPTY_PATH = new Path(new Point[0]);

    @Override
    public final Path solve(Maze maze, Point start, Point end) {
        CellType[][] cells = maze.cells();

        // Валидация входных данных
        if (!isValid(cells, start) || !isValid(cells, end)) {
            return EMPTY_PATH;
        }

        if (cells[start.y()][start.x()] == CellType.WALL || cells[end.y()][end.x()] == CellType.WALL) {
            return EMPTY_PATH;
        }

        return findPath(cells, start, end);
    }

    /**
     * Находит путь между двумя точками. Конкретный алгоритм поиска определяется подклассами.
     *
     * @param cells массив ячеек лабиринта
     * @param start начальная точка
     * @param end конечная точка
     * @return найденный путь или пустой путь, если решение не существует
     */
    protected abstract Path findPath(CellType[][] cells, Point start, Point end);

    /**
     * Проверяет, что точка находится в пределах лабиринта.
     *
     * @param cells массив ячеек лабиринта
     * @param point проверяемая точка
     * @return true, если точка валидна, иначе false
     */
    protected boolean isValid(CellType[][] cells, Point point) {
        return point.y() >= 0 && point.y() < cells.length && point.x() >= 0 && point.x() < cells[0].length;
    }
}
