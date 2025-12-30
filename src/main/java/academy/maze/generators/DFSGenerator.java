package academy.maze.generators;

import academy.maze.Generator;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Генератор лабиринта с использованием алгоритма поиска в глубину (DFS). Создает лабиринт путем рекурсивного обхода в
 * глубину с случайным выбором направлений.
 */
public class DFSGenerator implements Generator {
    private static final int[][] DIRECTIONS = {{0, 2}, {2, 0}, {0, -2}, {-2, 0}};
    private final Random random;

    public DFSGenerator() {
        this.random = new Random();
    }

    public DFSGenerator(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public Maze generate(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Width and height must be at least 1");
        }

        // Преобразуем размеры в нечетные числа для правильной генерации
        int actualWidth = width * 2 + 1;
        int actualHeight = height * 2 + 1;

        CellType[][] cells = new CellType[actualHeight][actualWidth];

        // Инициализируем все ячейки как стены
        for (int y = 0; y < actualHeight; y++) {
            for (int x = 0; x < actualWidth; x++) {
                cells[y][x] = CellType.WALL;
            }
        }

        // Начинаем генерацию с позиции (1,1)
        dfs(cells, 1, 1);

        return new Maze(cells);
    }

    private void dfs(CellType[][] cells, int x, int y) {
        cells[y][x] = CellType.PATH;

        // Создаем список направлений и перемешиваем его
        List<int[]> directions = new ArrayList<>(List.of(DIRECTIONS));
        Collections.shuffle(directions, random);

        for (int[] dir : directions) {
            int newX = x + dir[0];
            int newY = y + dir[1];

            // Проверяем, что новая позиция в пределах поля и еще не посещена
            if (isValid(cells, newX, newY) && cells[newY][newX] == CellType.WALL) {
                // Убираем стену между текущей и новой ячейкой
                cells[y + dir[1] / 2][x + dir[0] / 2] = CellType.PATH;
                dfs(cells, newX, newY);
            }
        }
    }

    private boolean isValid(CellType[][] cells, int x, int y) {
        return y > 0 && y < cells.length - 1 && x > 0 && x < cells[0].length - 1;
    }
}
