package academy.maze.solvers;

import static org.assertj.core.api.Assertions.assertThat;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@DisplayName("Тесты алгоритмов решения лабиринтов")
class SolverTest {

    static Stream<Arguments> solverProvider() {
        return Stream.of(Arguments.of(new AStarSolver(), "A*"), Arguments.of(new DijkstraSolver(), "Dijkstra"));
    }

    @ParameterizedTest(name = "{1}: Поиск пути в простом лабиринте")
    @MethodSource("solverProvider")
    @DisplayName("Должен найти путь в простом лабиринте")
    void shouldFindPathInSimpleMaze(AbstractMazeSolver solver, String solverName) {
        // Arrange - создаем простой лабиринт 5x5
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(3, 3);

        // Act
        Path path = solver.solve(maze, start, end);

        // Assert
        assertThat(path.points()).isNotEmpty();
        assertThat(path.points()[0]).isEqualTo(start);
        assertThat(path.points()[path.points().length - 1]).isEqualTo(end);
    }

    @ParameterizedTest(name = "{1}: Путь не найден через стену")
    @MethodSource("solverProvider")
    @DisplayName("Не должен найти путь, если он заблокирован стенами")
    void shouldNotFindPathWhenBlocked(AbstractMazeSolver solver, String solverName) {
        // Arrange - создаем лабиринт с непроходимой стеной
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(3, 3);

        // Act
        Path path = solver.solve(maze, start, end);

        // Assert
        assertThat(path.points()).isEmpty();
    }

    @ParameterizedTest(name = "{1}: Оптимальный путь в лабиринте с несколькими маршрутами")
    @MethodSource("solverProvider")
    @DisplayName("Должен найти оптимальный путь в лабиринте с несколькими возможными маршрутами")
    void shouldFindOptimalPathInMazeWithMultiplePaths(AbstractMazeSolver solver, String solverName) {
        // Arrange - создаем лабиринт с двумя путями разной длины
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(5, 3);

        // Act
        Path path = solver.solve(maze, start, end);

        // Assert
        assertThat(path.points()).isNotEmpty();
        assertThat(path.points()[0]).isEqualTo(start);
        assertThat(path.points()[path.points().length - 1]).isEqualTo(end);

        // Проверяем, что путь оптимальный (кратчайший)
        // Манхэттенское расстояние = 4 + 2 = 6, минимальный путь = 7 точек (включая start и end)
        assertThat(path.points().length).isLessThanOrEqualTo(7);
    }

    @ParameterizedTest(name = "{1}: Путь в сложном лабиринте")
    @MethodSource("solverProvider")
    @DisplayName("Должен найти путь в более сложном лабиринте")
    void shouldFindPathInComplexMaze(AbstractMazeSolver solver, String solverName) {
        // Arrange - создаем более сложный лабиринт 11x11
        CellType[][] cells = {
            {
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.PATH,
                CellType.WALL
            },
            {
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL,
                CellType.WALL
            }
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(9, 9);

        // Act
        Path path = solver.solve(maze, start, end);

        // Assert
        assertThat(path.points()).isNotEmpty();
        assertThat(path.points()[0]).isEqualTo(start);
        assertThat(path.points()[path.points().length - 1]).isEqualTo(end);
        verifyPathContinuity(path);
    }

    @ParameterizedTest(name = "{1}: Старт равен финишу")
    @MethodSource("solverProvider")
    @DisplayName("Должен обработать случай, когда старт равен финишу")
    void shouldHandleSameStartAndEnd(AbstractMazeSolver solver, String solverName) {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point point = new Point(1, 1);

        // Act
        Path path = solver.solve(maze, point, point);

        // Assert - путь должен содержать только одну точку
        assertThat(path.points()).hasSize(1);
        assertThat(path.points()[0]).isEqualTo(point);
    }

    @ParameterizedTest(name = "{1}: Некорректные координаты старта")
    @MethodSource("solverProvider")
    @DisplayName("Не должен найти путь при некорректных координатах старта")
    void shouldReturnEmptyPathForInvalidStartPoint(AbstractMazeSolver solver, String solverName) {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point invalidStart = new Point(-1, 1);
        Point end = new Point(1, 1);

        // Act
        Path path = solver.solve(maze, invalidStart, end);

        // Assert
        assertThat(path.points()).isEmpty();
    }

    @ParameterizedTest(name = "{1}: Некорректные координаты финиша")
    @MethodSource("solverProvider")
    @DisplayName("Не должен найти путь при некорректных координатах финиша")
    void shouldReturnEmptyPathForInvalidEndPoint(AbstractMazeSolver solver, String solverName) {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point invalidEnd = new Point(10, 10);

        // Act
        Path path = solver.solve(maze, start, invalidEnd);

        // Assert
        assertThat(path.points()).isEmpty();
    }

    @ParameterizedTest(name = "{1}: Старт на стене")
    @MethodSource("solverProvider")
    @DisplayName("Не должен найти путь, если старт находится на стене")
    void shouldReturnEmptyPathWhenStartIsWall(AbstractMazeSolver solver, String solverName) {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point wallStart = new Point(0, 0);
        Point end = new Point(1, 1);

        // Act
        Path path = solver.solve(maze, wallStart, end);

        // Assert
        assertThat(path.points()).isEmpty();
    }

    @ParameterizedTest(name = "{1}: Финиш на стене")
    @MethodSource("solverProvider")
    @DisplayName("Не должен найти путь, если финиш находится на стене")
    void shouldReturnEmptyPathWhenEndIsWall(AbstractMazeSolver solver, String solverName) {
        // Arrange
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point wallEnd = new Point(2, 2);

        // Act
        Path path = solver.solve(maze, start, wallEnd);

        // Assert
        assertThat(path.points()).isEmpty();
    }

    @Test
    @DisplayName("A* должен быть оптимальным в лабиринте с препятствиями")
    void aStarShouldBeOptimalWithObstacles() {
        // Arrange
        AStarSolver solver = new AStarSolver();
        CellType[][] cells = {
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.WALL, CellType.WALL, CellType.WALL, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.PATH, CellType.WALL},
            {CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL, CellType.WALL}
        };
        Maze maze = new Maze(cells);
        Point start = new Point(1, 1);
        Point end = new Point(5, 1);

        // Act
        Path path = solver.solve(maze, start, end);

        // Assert
        assertThat(path.points()).isNotEmpty();
        // Прямой путь по верхней линии: 5 точек (1,1 -> 2,1 -> 3,1 -> 4,1 -> 5,1)
        assertThat(path.points().length).isEqualTo(5);
    }

    /** Проверяет, что все точки пути связаны и находятся рядом (соседние ячейки). */
    private void verifyPathContinuity(Path path) {
        Point[] points = path.points();
        for (int i = 0; i < points.length - 1; i++) {
            Point current = points[i];
            Point next = points[i + 1];

            int dx = Math.abs(current.x() - next.x());
            int dy = Math.abs(current.y() - next.y());

            // Проверяем, что точки соседние (сдвиг на 1 по одной из осей)
            assertThat(dx + dy).isEqualTo(1);
        }
    }
}
