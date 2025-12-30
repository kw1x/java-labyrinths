package academy.commands;

import academy.maze.Generator;
import academy.maze.dto.Maze;
import academy.maze.generators.DFSGenerator;
import academy.maze.generators.PrimGenerator;
import academy.maze.util.MazeFileService;
import academy.maze.util.MazeRenderer;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/** Команда для генерации лабиринта. Поддерживает алгоритмы DFS и Prim для генерации. */
@Command(name = "generate", description = "Generate a maze with specified algorithm and dimensions.")
public class GenerateCommand implements Runnable {

    @Option(
            names = {"-a", "--algorithm"},
            description = "Generation algorithm: dfs or prim",
            required = true)
    private String algorithm;

    @Option(
            names = {"-w", "--width"},
            description = "Maze width",
            required = true)
    private int width;

    @Option(
            names = {"-h", "--height"},
            description = "Maze height",
            required = true)
    private int height;

    @Option(
            names = {"-o", "--output"},
            description = "Output file path (optional, prints to console if not specified)")
    private String outputPath;

    @Override
    public void run() {
        try {
            // Валидация параметров
            if (width < 1 || height < 1) {
                System.err.println("Error: Width and height must be at least 1");
                System.exit(1);
                return;
            }

            // Выбор генератора на основе алгоритма
            Generator generator = createGenerator(algorithm);

            // Генерация лабиринта
            Maze maze = generator.generate(width, height);

            // Вывод или сохранение результата
            if (outputPath != null && !outputPath.isEmpty()) {
                MazeFileService fileService = new MazeFileService();
                fileService.writeMaze(maze, java.nio.file.Path.of(outputPath));
                System.out.println("Maze generated and saved to: " + outputPath);
            } else {
                MazeRenderer renderer = new MazeRenderer();
                System.out.print(renderer.render(maze));
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error generating maze: " + e.getMessage());
            System.exit(1);
        }
    }

    private Generator createGenerator(String algorithm) {
        return switch (algorithm.toLowerCase()) {
            case "dfs" -> new DFSGenerator();
            case "prim" -> new PrimGenerator();
            default -> throw new IllegalArgumentException("Unknown algorithm: " + algorithm + ". Supported: dfs, prim");
        };
    }
}
