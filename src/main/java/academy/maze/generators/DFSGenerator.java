package academy.maze.generators;

import academy.maze.dto.CellType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Генератор лабиринта с использованием алгоритма поиска в глубину (DFS). Создает лабиринт путем рекурсивного обхода в
 * глубину с случайным выбором направлений.
 */
public class DFSGenerator extends AbstractMazeGenerator {
    private static final int[][] DIRECTIONS = {{0, 2}, {2, 0}, {0, -2}, {-2, 0}};

    public DFSGenerator() {
        super();
    }

    public DFSGenerator(long seed) {
        super(seed);
    }

    @Override
    protected void generateMaze(CellType[][] cells, int width, int height) {
        // Начинаем генерацию с позиции (1,1)
        dfs(cells, 1, 1);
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
