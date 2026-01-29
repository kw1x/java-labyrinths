package academy.maze.generators;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("Тесты валидации генераторов лабиринтов")
class GeneratorValidationTest {

    static Stream<Arguments> generatorProvider() {
        return Stream.of(Arguments.of(new DFSGenerator(), "DFS"), Arguments.of(new PrimGenerator(), "Prim"));
    }

    @ParameterizedTest(name = "{1}: Отрицательная ширина")
    @MethodSource("generatorProvider")
    @DisplayName("Должен выбросить исключение при отрицательной ширине")
    void shouldThrowExceptionForNegativeWidth(AbstractMazeGenerator generator, String generatorName) {
        // Act & Assert
        assertThatThrownBy(() -> generator.generate(-5, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Width and height must be at least 1");
    }

    @ParameterizedTest(name = "{1}: Отрицательная высота")
    @MethodSource("generatorProvider")
    @DisplayName("Должен выбросить исключение при отрицательной высоте")
    void shouldThrowExceptionForNegativeHeight(AbstractMazeGenerator generator, String generatorName) {
        // Act & Assert
        assertThatThrownBy(() -> generator.generate(10, -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Width and height must be at least 1");
    }

    @ParameterizedTest(name = "{1}: Нулевая ширина")
    @MethodSource("generatorProvider")
    @DisplayName("Должен выбросить исключение при нулевой ширине")
    void shouldThrowExceptionForZeroWidth(AbstractMazeGenerator generator, String generatorName) {
        // Act & Assert
        assertThatThrownBy(() -> generator.generate(0, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Width and height must be at least 1");
    }

    @ParameterizedTest(name = "{1}: Нулевая высота")
    @MethodSource("generatorProvider")
    @DisplayName("Должен выбросить исключение при нулевой высоте")
    void shouldThrowExceptionForZeroHeight(AbstractMazeGenerator generator, String generatorName) {
        // Act & Assert
        assertThatThrownBy(() -> generator.generate(10, 0))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Width and height must be at least 1");
    }

    @ParameterizedTest(name = "{1}: Минимальный лабиринт 1x1")
    @MethodSource("generatorProvider")
    @DisplayName("Должен успешно сгенерировать минимальный лабиринт 1x1")
    void shouldGenerateMinimalMaze(AbstractMazeGenerator generator, String generatorName) {
        // Act
        Maze maze = generator.generate(1, 1);

        // Assert
        assertThat(maze).isNotNull();
        assertThat(maze.cells()).isNotNull();
        assertThat(maze.cells().length).isEqualTo(3); // 1*2+1 = 3
        assertThat(maze.cells()[0].length).isEqualTo(3);
    }

    @ParameterizedTest(name = "{1}: Корректные размеры лабиринта")
    @MethodSource("generatorProvider")
    @DisplayName("Должен сгенерировать лабиринт с корректными размерами")
    void shouldGenerateMazeWithCorrectDimensions(AbstractMazeGenerator generator, String generatorName) {
        // Arrange
        int width = 10;
        int height = 15;

        // Act
        Maze maze = generator.generate(width, height);

        // Assert
        assertThat(maze).isNotNull();
        assertThat(maze.cells()).isNotNull();
        assertThat(maze.cells().length).isEqualTo(height * 2 + 1);
        assertThat(maze.cells()[0].length).isEqualTo(width * 2 + 1);
    }

    @ParameterizedTest(name = "{1}: Лабиринт должен содержать стены и пути")
    @MethodSource("generatorProvider")
    @DisplayName("Сгенерированный лабиринт должен содержать как стены, так и пути")
    void shouldContainWallsAndPaths(AbstractMazeGenerator generator, String generatorName) {
        // Arrange
        int width = 5;
        int height = 5;

        // Act
        Maze maze = generator.generate(width, height);

        // Assert
        boolean hasWalls = false;
        boolean hasPaths = false;

        for (CellType[] row : maze.cells()) {
            for (CellType cell : row) {
                if (cell == CellType.WALL) {
                    hasWalls = true;
                } else if (cell == CellType.PATH) {
                    hasPaths = true;
                }
                if (hasWalls && hasPaths) {
                    break;
                }
            }
            if (hasWalls && hasPaths) {
                break;
            }
        }

        assertThat(hasWalls).isTrue();
        assertThat(hasPaths).isTrue();
    }

    @ParameterizedTest(name = "{1}: Внешние стены должны быть закрыты")
    @MethodSource("generatorProvider")
    @DisplayName("Все внешние ячейки лабиринта должны быть стенами")
    void shouldHaveWallsOnBorders(AbstractMazeGenerator generator, String generatorName) {
        // Arrange
        int width = 10;
        int height = 10;

        // Act
        Maze maze = generator.generate(width, height);
        CellType[][] cells = maze.cells();

        // Assert - проверяем верхнюю и нижнюю границы
        for (int x = 0; x < cells[0].length; x++) {
            assertThat(cells[0][x]).isEqualTo(CellType.WALL);
            assertThat(cells[cells.length - 1][x]).isEqualTo(CellType.WALL);
        }

        // Проверяем левую и правую границы
        for (int y = 0; y < cells.length; y++) {
            assertThat(cells[y][0]).isEqualTo(CellType.WALL);
            assertThat(cells[y][cells[0].length - 1]).isEqualTo(CellType.WALL);
        }
    }

    @Test
    @DisplayName("DFS и Prim должны генерировать разные лабиринты с разными seed")
    void shouldGenerateDifferentMazesWithDifferentSeeds() {
        // Arrange
        DFSGenerator generator1 = new DFSGenerator(12345L);
        DFSGenerator generator2 = new DFSGenerator(67890L);

        // Act
        Maze maze1 = generator1.generate(10, 10);
        Maze maze2 = generator2.generate(10, 10);

        // Assert - проверяем, что лабиринты отличаются
        boolean different = false;
        for (int y = 0; y < maze1.cells().length; y++) {
            for (int x = 0; x < maze1.cells()[y].length; x++) {
                if (maze1.cells()[y][x] != maze2.cells()[y][x]) {
                    different = true;
                    break;
                }
            }
            if (different) {
                break;
            }
        }

        assertThat(different).isTrue();
    }

    @Test
    @DisplayName("Генератор должен создавать одинаковые лабиринты с одинаковым seed")
    void shouldGenerateSameMazeWithSameSeed() {
        // Arrange
        long seed = 42L;
        DFSGenerator generator1 = new DFSGenerator(seed);
        DFSGenerator generator2 = new DFSGenerator(seed);

        // Act
        Maze maze1 = generator1.generate(10, 10);
        Maze maze2 = generator2.generate(10, 10);

        // Assert - проверяем, что лабиринты идентичны
        for (int y = 0; y < maze1.cells().length; y++) {
            for (int x = 0; x < maze1.cells()[y].length; x++) {
                assertThat(maze1.cells()[y][x]).isEqualTo(maze2.cells()[y][x]);
            }
        }
    }

    @ParameterizedTest(name = "{1}: Большой лабиринт 50x50")
    @MethodSource("generatorProvider")
    @DisplayName("Должен корректно сгенерировать большой лабиринт")
    void shouldGenerateLargeMaze(AbstractMazeGenerator generator, String generatorName) {
        // Act
        Maze maze = generator.generate(50, 50);

        // Assert
        assertThat(maze).isNotNull();
        assertThat(maze.cells()).isNotNull();
        assertThat(maze.cells().length).isEqualTo(101); // 50*2+1
        assertThat(maze.cells()[0].length).isEqualTo(101);
    }
}
