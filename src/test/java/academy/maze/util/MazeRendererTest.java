package academy.maze.util;

import static org.assertj.core.api.Assertions.assertThat;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Тесты отображения лабиринтов в консоли")
class MazeRendererTest {

    private MazeRenderer renderer;

    @BeforeEach
    void setUp() {
        renderer = new MazeRenderer();
    }

    @Test
    @DisplayName("Должен корректно отобразить простой лабиринт")
    void shouldRenderSimpleMaze() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);

        // Act
        String rendered = renderer.render(maze);

        // Assert
        String expected = "###\n# #\n###\n";
        assertThat(rendered).isEqualTo(expected);
    }

    @Test
    @DisplayName("Должен отобразить лабиринт с начальной точкой")
    void shouldRenderMazeWithStartPoint() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);

        // Act
        String rendered = renderer.render(maze, null, start, null);

        // Assert
        assertThat(rendered).contains("O");
        assertThat(rendered.indexOf("O")).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Должен отобразить лабиринт с конечной точкой")
    void shouldRenderMazeWithEndPoint() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point end = new Point(3, 1);

        // Act
        String rendered = renderer.render(maze, null, null, end);

        // Assert
        assertThat(rendered).contains("X");
        assertThat(rendered.indexOf("X")).isGreaterThanOrEqualTo(0);
    }

    @Test
    @DisplayName("Должен отобразить лабиринт с начальной и конечной точками")
    void shouldRenderMazeWithStartAndEndPoints() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(3, 1);

        // Act
        String rendered = renderer.render(maze, null, start, end);

        // Assert
        String expected = "#####\n#O X#\n#####\n";
        assertThat(rendered).isEqualTo(expected);
    }

    @Test
    @DisplayName("Должен отобразить лабиринт с путем решения")
    void shouldRenderMazeWithSolutionPath() {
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

        // Act
        String rendered = renderer.render(maze, path, start, end);

        // Assert
        // Путь должен быть отображен точками, но start и end имеют приоритет
        assertThat(rendered).contains("O"); // старт
        assertThat(rendered).contains("X"); // конец
        assertThat(rendered).contains("."); // промежуточная точка пути
    }

    @Test
    @DisplayName("Должен отобразить более сложный лабиринт с путем")
    void shouldRenderComplexMazeWithPath() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(5, 3);
        Path path = new Path(new Point[] {
            new Point(1, 1),
            new Point(1, 2),
            new Point(1, 3),
            new Point(2, 3),
            new Point(3, 3),
            new Point(4, 3),
            new Point(5, 3)
        });

        // Act
        String rendered = renderer.render(maze, path, start, end);

        // Assert
        String[] lines = rendered.split("\n");
        assertThat(lines).hasSizeGreaterThan(0);

        // Проверяем наличие всех ключевых символов
        assertThat(rendered).contains("O"); // начальная точка
        assertThat(rendered).contains("X"); // конечная точка
        assertThat(rendered).contains("."); // точки пути
        assertThat(rendered).contains("#"); // стены
    }

    @Test
    @DisplayName("Должен корректно отображать стены и пустые пространства")
    void shouldCorrectlyDisplayWallsAndPaths() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.PATH, CellType.WALL, CellType.PATH},
            {CellType.WALL, CellType.PATH, CellType.WALL}
        };
        Maze maze = new Maze(cells);

        // Act
        String rendered = renderer.render(maze);

        // Assert
        String expected = "# #\n # \n# #\n";
        assertThat(rendered).isEqualTo(expected);
    }

    @Test
    @DisplayName("Должен обрабатывать лабиринт без пути")
    void shouldHandleMazeWithoutPath() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(1, 1);
        Path emptyPath = new Path(new Point[0]);

        // Act
        String rendered = renderer.render(maze, emptyPath, start, end);

        // Assert
        // Должен отобразить только старт (который совпадает с концом)
        assertThat(rendered).contains("O");
    }

    @Test
    @DisplayName("Должен корректно отображать минимальный лабиринт")
    void shouldRenderMinimalMaze() {
        // Arrange
        CellType[][] cells = {{CellType.PATH}};
        Maze maze = new Maze(cells);

        // Act
        String rendered = renderer.render(maze);

        // Assert
        assertThat(rendered).isEqualTo(" \n");
    }

    @Test
    @DisplayName("Должен отображать каждую строку лабиринта на новой строке")
    void shouldRenderEachRowOnNewLine() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);

        // Act
        String rendered = renderer.render(maze);

        // Assert
        String[] lines = rendered.split("\n");
        assertThat(lines).hasSize(3);
        assertThat(lines[0]).hasSize(3);
        assertThat(lines[1]).hasSize(3);
        assertThat(lines[2]).hasSize(3);
    }

    @Test
    @DisplayName("Приоритет символов: start и end имеют приоритет над путем")
    void shouldPrioritizeStartAndEndOverPath() {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point point = new Point(1, 1);
        Path path = new Path(new Point[] {point});

        // Act
        String withStart = renderer.render(maze, path, point, null);
        String withEnd = renderer.render(maze, path, null, point);

        // Assert
        assertThat(withStart).contains("O").doesNotContain(".");
        assertThat(withEnd).contains("X").doesNotContain(".");
    }
}
