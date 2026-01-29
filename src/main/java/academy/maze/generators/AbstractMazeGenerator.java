package academy.maze.generators;

import academy.maze.Generator;
import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.util.Random;

/**
 * Абстрактный базовый класс для генераторов лабиринтов. Содержит общую логику инициализации и валидации, которая
 * используется всеми конкретными реализациями генераторов. Следует принципу DRY (Don't Repeat Yourself), устраняя
 * дублирование кода между различными алгоритмами генерации.
 */
public abstract class AbstractMazeGenerator implements Generator {
    protected final Random random;

    /** Создает генератор со случайным seed. */
    protected AbstractMazeGenerator() {
        this.random = new Random();
    }

    /**
     * Создает генератор с заданным seed для воспроизводимости результатов.
     *
     * @param seed seed для генератора случайных чисел
     */
    protected AbstractMazeGenerator(long seed) {
        this.random = new Random(seed);
    }

    @Override
    public final Maze generate(int width, int height) {
        validateDimensions(width, height);

        // Преобразуем размеры в нечетные числа для правильной генерации
        int actualWidth = width * 2 + 1;
        int actualHeight = height * 2 + 1;

        CellType[][] cells = initializeCells(actualWidth, actualHeight);
        generateMaze(cells, width, height);

        return new Maze(cells);
    }

    /**
     * Валидирует размеры лабиринта.
     *
     * @param width ширина лабиринта
     * @param height высота лабиринта
     * @throws IllegalArgumentException если размеры меньше 1
     */
    protected void validateDimensions(int width, int height) {
        if (width < 1 || height < 1) {
            throw new IllegalArgumentException("Width and height must be at least 1");
        }
    }

    /**
     * Инициализирует массив ячеек, заполняя его стенами.
     *
     * @param width ширина массива
     * @param height высота массива
     * @return инициализированный массив ячеек
     */
    protected CellType[][] initializeCells(int width, int height) {
        CellType[][] cells = new CellType[height][width];

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                cells[y][x] = CellType.WALL;
            }
        }

        return cells;
    }

    /**
     * Генерирует лабиринт, заполняя массив ячеек. Конкретная логика генерации определяется подклассами.
     *
     * @param cells массив ячеек для заполнения
     * @param width исходная ширина лабиринта (до преобразования в нечетные числа)
     * @param height исходная высота лабиринта (до преобразования в нечетные числа)
     */
    protected abstract void generateMaze(CellType[][] cells, int width, int height);
}
