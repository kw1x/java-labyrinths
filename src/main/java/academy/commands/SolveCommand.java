package academy.commands;

import academy.maze.Solver;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import academy.maze.solvers.AStarSolver;
import academy.maze.solvers.DijkstraSolver;
import academy.maze.util.MazeFileService;
import academy.maze.util.MazeRenderer;
import java.nio.file.Paths;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/** Команда для решения лабиринта. Поддерживает алгоритмы A* и Dijkstra для поиска пути. */
@Command(name = "solve", description = "Solve a maze")
public class SolveCommand implements Runnable {

    @Option(
            names = {"--algorithm"},
            description = "Solving algorithm: astar or dijkstra",
            required = true)
    private String algorithm;

    @Option(
            names = {"--file"},
            description = "Input maze file path",
            required = true)
    private String filePath;

    @Option(
            names = {"--start"},
            description = "Start point in format x,y",
            required = true)
    private String startPoint;

    @Option(
            names = {"--end"},
            description = "End point in format x,y",
            required = true)
    private String endPoint;

    @Option(
            names = {"--output"},
            description = "Output file path (optional, prints to console if not specified)")
    private String outputPath;

    @Override
    public void run() {
        try {
            // Чтение лабиринта из файла
            MazeFileService fileService = new MazeFileService();
            Maze maze = fileService.readMaze(Paths.get(filePath));

            // Парсинг точек старта и финиша
            Point start = parsePoint(startPoint);
            Point end = parsePoint(endPoint);

            // Валидация точек
            validatePoint(maze, start, "start");
            validatePoint(maze, end, "end");

            // Выбор решателя на основе алгоритма
            Solver solver = createSolver(algorithm);

            // Решение лабиринта
            Path path = solver.solve(maze, start, end);

            // Проверка, найден ли путь
            if (path.points().length == 0) {
                System.err.println("Error: No path found from " + startPoint + " to " + endPoint);
                System.exit(1);
                return;
            }

            // Вывод или сохранение результата
            if (outputPath != null && !outputPath.isEmpty()) {
                fileService.writeMazeWithSolution(maze, path, start, end, Paths.get(outputPath));
                System.out.println("Solution saved to: " + outputPath);
            } else {
                MazeRenderer renderer = new MazeRenderer();
                System.out.print(renderer.render(maze, path, start, end));
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error solving maze: " + e.getMessage());
            System.exit(1);
        }
    }

    private Point parsePoint(String pointStr) {
        try {
            String[] parts = pointStr.split(",");
            if (parts.length != 2) {
                throw new IllegalArgumentException("Invalid point format: " + pointStr + ". Expected format: x,y");
            }
            int x = Integer.parseInt(parts[0].trim());
            int y = Integer.parseInt(parts[1].trim());
            return new Point(x, y);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Invalid point coordinates: " + pointStr + ". Both x and y must be integers");
        }
    }

    private void validatePoint(Maze maze, Point point, String pointName) {
        int width = maze.cells()[0].length;
        int height = maze.cells().length;

        if (point.x() < 0 || point.x() >= width || point.y() < 0 || point.y() >= height) {
            throw new IllegalArgumentException(String.format(
                    "Point %s (%d,%d) is out of maze bounds (width: %d, height: %d)",
                    pointName, point.x(), point.y(), width, height));
        }
    }

    private Solver createSolver(String algorithm) {
        return switch (algorithm.toLowerCase()) {
            case "astar" -> new AStarSolver();
            case "dijkstra" -> new DijkstraSolver();
            default ->
                throw new IllegalArgumentException("Unknown algorithm: " + algorithm + ". Supported: astar, dijkstra");
        };
    }
}
