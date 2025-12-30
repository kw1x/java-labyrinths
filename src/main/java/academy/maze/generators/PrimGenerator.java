package academy.maze.generators;

import academy.maze.Generator;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Генератор лабиринта с использованием алгоритма Прима. Создает лабиринт путем постепенного добавления ячеек из списка
 * стен-границ.
 */
public class PrimGenerator implements Generator {
    private static final int[][] DIRECTIONS = {{0, 2}, {2, 0}, {0, -2}, {-2, 0}};
    private final Random random;

    public PrimGenerator() {
        this.random = new Random();
    }

    public PrimGenerator(long seed) {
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

        // Список стен-границ
        List<Wall> walls = new ArrayList<>();

        // Начинаем с случайной ячейки
        int startX = 1;
        int startY = 1;
        cells[startY][startX] = CellType.PATH;

        // Добавляем все соседние стены начальной ячейки
        addWalls(walls, cells, startX, startY);

        // Пока есть стены в списке
        while (!walls.isEmpty()) {
            // Выбираем случайную стену
            Wall wall = walls.remove(random.nextInt(walls.size()));

            // Определяем две ячейки, разделенные этой стеной
            int x1 = wall.x - wall.dx;
            int y1 = wall.y - wall.dy;
            int x2 = wall.x + wall.dx;
            int y2 = wall.y + wall.dy;

            // Если только одна из ячеек посещена
            if (isValid(cells, x1, y1) && isValid(cells, x2, y2)) {
                boolean cell1Visited = cells[y1][x1] == CellType.PATH;
                boolean cell2Visited = cells[y2][x2] == CellType.PATH;

                if (cell1Visited != cell2Visited) {
                    // Делаем стену проходом
                    cells[wall.y][wall.x] = CellType.PATH;

                    // Делаем непосещенную ячейку проходом
                    int newX = cell1Visited ? x2 : x1;
                    int newY = cell1Visited ? y2 : y1;
                    cells[newY][newX] = CellType.PATH;

                    // Добавляем соседние стены новой ячейки
                    addWalls(walls, cells, newX, newY);
                }
            }
        }

        return new Maze(cells);
    }

    private void addWalls(List<Wall> walls, CellType[][] cells, int x, int y) {
        for (int[] dir : DIRECTIONS) {
            int wallX = x + dir[0] / 2;
            int wallY = y + dir[1] / 2;
            int nextX = x + dir[0];
            int nextY = y + dir[1];

            if (isValid(cells, wallX, wallY) && cells[wallY][wallX] == CellType.WALL && isValid(cells, nextX, nextY)) {
                walls.add(new Wall(wallX, wallY, dir[0] / 2, dir[1] / 2));
            }
        }
    }

    private boolean isValid(CellType[][] cells, int x, int y) {
        return y > 0 && y < cells.length - 1 && x > 0 && x < cells[0].length - 1;
    }

    private record Wall(int x, int y, int dx, int dy) {}
}
