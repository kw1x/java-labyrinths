package academy.commands;

import academy.maze.Generator;
import academy.maze.Solver;
import academy.maze.dto.Maze;
import academy.maze.dto.Path;
import academy.maze.dto.Point;
import academy.maze.generators.DFSGenerator;
import academy.maze.generators.PrimGenerator;
import academy.maze.solvers.AStarSolver;
import academy.maze.solvers.DijkstraSolver;
import academy.maze.util.MazeFileService;
import academy.maze.util.MazeRenderer;
import java.util.Scanner;
import picocli.CommandLine.Command;

/** Интерактивная команда с текстовым меню. Позволяет пользователю работать с программой в интерактивном режиме. */
@Command(name = "interactive", description = "Run in interactive mode with text menu")
public class InteractiveCommand implements Runnable {
    private final Scanner scanner = new Scanner(System.in);
    private final MazeRenderer renderer = new MazeRenderer();
    private final MazeFileService fileService = new MazeFileService();

    @Override
    public void run() {
        printWelcome();

        while (true) {
            printMainMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> generateMaze();
                case "2" -> solveMaze();
                case "3" -> {
                    printGoodbye();
                    return;
                }
                default -> System.out.println("\nНеверный выбор. Попробуйте снова.\n");
            }
        }
    }

    private void printWelcome() {
        System.out.println("\nГЕНЕРАТОР И РЕШАТЕЛЬ ЛАБИРИНТОВ");
        System.out.println("Добро пожаловать в интерактивный режим!\n");
    }

    private void printMainMenu() {
        System.out.println("ГЛАВНОЕ МЕНЮ");
        System.out.println("1. Сгенерировать лабиринт");
        System.out.println("2. Решить лабиринт");
        System.out.println("3. Выход");
        System.out.print("\nВыберите действие (1-3): ");
    }

    private void generateMaze() {
        System.out.println("\nГЕНЕРАЦИЯ ЛАБИРИНТА");

        // Выбор алгоритма
        System.out.println("\nВыберите алгоритм генерации:");
        System.out.println("  1. DFS (Depth-First Search) - поиск в глубину");
        System.out.println("  2. Prim - алгоритм Прима");
        System.out.print("Ваш выбор (1-2): ");
        String algoChoice = scanner.nextLine().trim();

        Generator generator =
                switch (algoChoice) {
                    case "1" -> new DFSGenerator();
                    case "2" -> new PrimGenerator();
                    default -> {
                        System.out.println("Неверный выбор, используется DFS");
                        yield new DFSGenerator();
                    }
                };

        // Ввод размеров
        System.out.print("\nВведите ширину лабиринта (1-50): ");
        int width = readInt(1, 50, 10);

        System.out.print("Введите высоту лабиринта (1-50): ");
        int height = readInt(1, 50, 10);

        // Генерация
        System.out.println("\nГенерирую лабиринт...");
        try {
            Maze maze = generator.generate(width, height);
            System.out.println("Лабиринт успешно сгенерирован!\n");

            // Вывод лабиринта
            System.out.println("Сгенерированный лабиринт:");
            System.out.println(renderer.render(maze));

            // Сохранение
            System.out.print("Сохранить в файл? (y/n): ");
            if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                System.out.print("Введите имя файла: ");
                String filename = scanner.nextLine().trim();
                if (filename.isEmpty()) {
                    filename = "maze.txt";
                }
                fileService.writeMaze(maze, java.nio.file.Path.of(filename));
                System.out.println("Лабиринт сохранен в файл: " + filename);
            }
        } catch (Exception e) {
            System.out.println("Ошибка при генерации: " + e.getMessage());
        }

        System.out.println();
    }

    private void solveMaze() {
        System.out.println("\nРЕШЕНИЕ ЛАБИРИНТА");

        // Ввод файла
        System.out.print("\nВведите имя файла с лабиринтом: ");
        String filename = scanner.nextLine().trim();
        if (filename.isEmpty()) {
            System.out.println("Имя файла не может быть пустым");
            return;
        }

        try {
            // Чтение лабиринта
            System.out.println("Загружаю лабиринт из файла...");
            Maze maze = fileService.readMaze(java.nio.file.Path.of(filename));
            int width = maze.cells()[0].length;
            int height = maze.cells().length;
            System.out.println("Лабиринт загружен! Размер: " + width + "x" + height + "\n");

            // Показываем лабиринт
            System.out.println("Исходный лабиринт:");
            System.out.println(renderer.render(maze));

            // Выбор алгоритма
            System.out.println("\nВыберите алгоритм решения:");
            System.out.println("  1. A* (A-star) - эвристический поиск");
            System.out.println("  2. Dijkstra - алгоритм Дейкстры");
            System.out.print("Ваш выбор (1-2): ");
            String algoChoice = scanner.nextLine().trim();

            Solver solver =
                    switch (algoChoice) {
                        case "1" -> new AStarSolver();
                        case "2" -> new DijkstraSolver();
                        default -> {
                            System.out.println("Неверный выбор, используется A*");
                            yield new AStarSolver();
                        }
                    };

            // Ввод координат
            System.out.println("\nВведите координаты начальной точки:");
            System.out.print("  X (0-" + (width - 1) + "): ");
            int startX = readInt(0, width - 1, 1);
            System.out.print("  Y (0-" + (height - 1) + "): ");
            int startY = readInt(0, height - 1, 1);
            Point start = new Point(startX, startY);

            System.out.println("\nВведите координаты конечной точки:");
            System.out.print("  X (0-" + (width - 1) + "): ");
            int endX = readInt(0, width - 1, width - 2);
            System.out.print("  Y (0-" + (height - 1) + "): ");
            int endY = readInt(0, height - 1, height - 2);
            Point end = new Point(endX, endY);

            // Решение
            System.out.println("\nИщу путь...");
            Path path = solver.solve(maze, start, end);

            if (path.points().length == 0) {
                System.out.println("Путь не найден! Проверьте, что:");
                System.out.println("   - Точки находятся в проходимых ячейках");
                System.out.println("   - Между точками существует проходимый путь");
            } else {
                System.out.println("Путь найден! Длина пути: " + path.points().length + " шагов\n");

                // Показываем решение
                System.out.println("Решение:");
                System.out.println(renderer.render(maze, path, start, end));

                // Сохранение
                System.out.print("Сохранить решение в файл? (y/n): ");
                if (scanner.nextLine().trim().equalsIgnoreCase("y")) {
                    System.out.print("Введите имя файла: ");
                    String outFilename = scanner.nextLine().trim();
                    if (outFilename.isEmpty()) {
                        outFilename = "solution.txt";
                    }
                    fileService.writeMazeWithSolution(maze, path, start, end, java.nio.file.Path.of(outFilename));
                    System.out.println("Решение сохранено в файл: " + outFilename);
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println();
    }

    private int readInt(int min, int max, int defaultValue) {
        try {
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.out.println("   (используется значение по умолчанию: " + defaultValue + ")");
                return defaultValue;
            }
            int value = Integer.parseInt(input);
            if (value < min || value > max) {
                System.out.println("   Значение вне диапазона, используется " + defaultValue);
                return defaultValue;
            }
            return value;
        } catch (NumberFormatException e) {
            System.out.println("   Некорректный ввод, используется " + defaultValue);
            return defaultValue;
        }
    }

    private void printGoodbye() {
        System.out.println("\nСпасибо за использование программы!");
        System.out.println("До свидания!\n");
    }
}
