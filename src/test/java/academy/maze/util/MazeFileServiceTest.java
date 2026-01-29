package academy.maze.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

@DisplayName("Тесты работы с файлами лабиринтов")
class MazeFileServiceTest {

    @TempDir
    java.nio.file.Path tempDir;

    private MazeFileService fileService;

    @BeforeEach
    void setUp() {
        fileService = new MazeFileService();
    }

    @Test
    @DisplayName("Должен корректно записать и прочитать простой лабиринт")
    void shouldWriteAndReadSimpleMaze() throws IOException {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze originalMaze = new Maze(cells);
        java.nio.file.Path filePath = tempDir.resolve("test_maze.txt");

        // Act
        fileService.writeMaze(originalMaze, filePath);
        Maze readMaze = fileService.readMaze(filePath);

        // Assert
        assertThat(readMaze).isNotNull();
        assertThat(readMaze.cells().length).isEqualTo(3);
        assertThat(readMaze.cells()[0].length).isEqualTo(3);

        // Проверяем содержимое
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                assertThat(readMaze.cells()[y][x]).isEqualTo(originalMaze.cells()[y][x]);
            }
        }
    }

    @Test
    @DisplayName("Должен корректно записать лабиринт с решением")
    void shouldWriteMazeWithSolution() throws IOException {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(3, 1);
        Path path = new Path(new Point[] {new Point(1, 1), new Point(2, 1), new Point(3, 1)});
        java.nio.file.Path filePath = tempDir.resolve("maze_solution.txt");

        // Act
        fileService.writeMazeWithSolution(maze, path, start, end, filePath);

        // Assert
        assertThat(Files.exists(filePath)).isTrue();
        String content = Files.readString(filePath);
        assertThat(content).contains("O"); // начальная точка
        assertThat(content).contains("X"); // конечная точка
        assertThat(content).contains("."); // путь
    }

    @Test
    @DisplayName("Должен выбросить исключение при чтении несуществующего файла")
    void shouldThrowExceptionWhenReadingNonExistentFile() {
        // Arrange
        java.nio.file.Path nonExistentFile = tempDir.resolve("non_existent.txt");

        // Act & Assert
        assertThatThrownBy(() -> fileService.readMaze(nonExistentFile)).isInstanceOf(NoSuchFileException.class);
    }

    @Test
    @DisplayName("Должен выбросить исключение при чтении пустого файла")
    void shouldThrowExceptionWhenReadingEmptyFile() throws IOException {
        // Arrange
        java.nio.file.Path emptyFile = tempDir.resolve("empty.txt");
        Files.createFile(emptyFile);

        // Act & Assert
        assertThatThrownBy(() -> fileService.readMaze(emptyFile))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Maze file is empty");
    }

    @Test
    @DisplayName("Должен создать родительские директории при записи")
    void shouldCreateParentDirectoriesWhenWriting() throws IOException {
        // Arrange
        CellType[][] cells = {{CellType.WALL, CellType.PATH, CellType.WALL}};
        Maze maze = new Maze(cells);
        java.nio.file.Path filePath = tempDir.resolve("subdir1/subdir2/maze.txt");

        // Act
        fileService.writeMaze(maze, filePath);

        // Assert
        assertThat(Files.exists(filePath)).isTrue();
        assertThat(Files.exists(filePath.getParent())).isTrue();
    }

    @Test
    @DisplayName("Должен корректно обработать большой лабиринт")
    void shouldHandleLargeMaze() throws IOException {
        // Arrange - создаем большой лабиринт 20x20
        CellType[][] cells = new CellType[20][20];
        for (int y = 0; y < 20; y++) {
            for (int x = 0; x < 20; x++) {
                cells[y][x] = (x + y) % 2 == 0 ? CellType.WALL : CellType.PATH;
            }
        }
        Maze originalMaze = new Maze(cells);
        java.nio.file.Path filePath = tempDir.resolve("large_maze.txt");

        // Act
        fileService.writeMaze(originalMaze, filePath);
        Maze readMaze = fileService.readMaze(filePath);

        // Assert
        assertThat(readMaze.cells().length).isEqualTo(20);
        assertThat(readMaze.cells()[0].length).isEqualTo(20);
    }

    @Test
    @DisplayName("Должен корректно читать лабиринт со специальными символами")
    void shouldReadMazeWithSpecialCharacters() throws IOException {
        // Arrange - создаем файл с различными символами
        String mazeContent = "#####\n#O X#\n#.#.#\n#...#\n#####\n";
        java.nio.file.Path filePath = tempDir.resolve("special_maze.txt");
        Files.writeString(filePath, mazeContent);

        // Act
        Maze maze = fileService.readMaze(filePath);

        // Assert
        assertThat(maze).isNotNull();
        assertThat(maze.cells().length).isEqualTo(5);
        assertThat(maze.cells()[0].length).isEqualTo(5);

        // Все символы кроме # должны быть интерпретированы как PATH
        assertThat(maze.cells()[0][0]).isEqualTo(CellType.WALL);
        assertThat(maze.cells()[1][1]).isEqualTo(CellType.PATH); // O интерпретируется как PATH
        assertThat(maze.cells()[1][3]).isEqualTo(CellType.PATH); // X интерпретируется как PATH
    }

    @Test
    @DisplayName("Должен корректно обработать перезапись существующего файла")
    void shouldOverwriteExistingFile() throws IOException {
        // Arrange
        java.nio.file.Path filePath = tempDir.resolve("overwrite_test.txt");

        CellType[][] cells1 = {{CellType.WALL, CellType.WALL, CellType.WALL}};
        Maze maze1 = new Maze(cells1);

        CellType[][] cells2 = {{CellType.PATH, CellType.PATH, CellType.PATH}};
        Maze maze2 = new Maze(cells2);

        // Act
        fileService.writeMaze(maze1, filePath);
        String content1 = Files.readString(filePath);

        fileService.writeMaze(maze2, filePath);
        String content2 = Files.readString(filePath);

        // Assert
        assertThat(content1).isNotEqualTo(content2);
        assertThat(content2).doesNotContain("#");
    }

    @Test
    @DisplayName("Должен сохранять правильный формат с переносами строк")
    void shouldPreserveLineBreaks() throws IOException {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH}
        };
        Maze maze = new Maze(cells);
        java.nio.file.Path filePath = tempDir.resolve("line_breaks.txt");

        // Act
        fileService.writeMaze(maze, filePath);
        String content = Files.readString(filePath);

        // Assert
        String[] lines = content.split("\n");
        assertThat(lines).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("Должен корректно обработать лабиринт с неравными длинами строк")
    void shouldHandleMazeWithUnequalLineLengths() throws IOException {
        // Arrange - создаем файл с неравными строками
        String mazeContent = "###\n#\n###\n";
        java.nio.file.Path filePath = tempDir.resolve("unequal_lines.txt");
        Files.writeString(filePath, mazeContent);

        // Act
        Maze maze = fileService.readMaze(filePath);

        // Assert
        assertThat(maze).isNotNull();
        assertThat(maze.cells().length).isEqualTo(3);
        // Короткая строка должна быть дополнена стенами
        assertThat(maze.cells()[1].length).isEqualTo(3);
        assertThat(maze.cells()[1][1]).isEqualTo(CellType.WALL); // дополненная ячейка
    }
}
