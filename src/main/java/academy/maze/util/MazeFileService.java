package academy.maze.util;

import academy.maze.dto.CellType;
import academy.maze.dto.Maze;
import academy.maze.dto.Point;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Сервис для чтения и записи лабиринтов в файлы. Отвечает за сериализацию и десериализацию лабиринтов. */
public class MazeFileService {
    private static final char WALL_CHAR = '#';

    /**
     * Читает лабиринт из файла.
     *
     * @param filePath путь к файлу
     * @return лабиринт
     * @throws IOException если произошла ошибка чтения
     */
    public Maze readMaze(Path filePath) throws IOException {
        List<String> lines = new ArrayList<>();

        try (BufferedReader reader = Files.newBufferedReader(filePath)) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }

        if (lines.isEmpty()) {
            throw new IllegalArgumentException("Maze file is empty");
        }

        int height = lines.size();
        int width = lines.get(0).length();

        CellType[][] cells = new CellType[height][width];

        for (int y = 0; y < height; y++) {
            String line = lines.get(y);
            for (int x = 0; x < Math.min(line.length(), width); x++) {
                char c = line.charAt(x);
                cells[y][x] = parseCellType(c);
            }
            // Заполняем оставшиеся ячейки стенами, если строка короче
            for (int x = line.length(); x < width; x++) {
                cells[y][x] = CellType.WALL;
            }
        }

        return new Maze(cells);
    }

    /**
     * Записывает лабиринт в файл.
     *
     * @param maze лабиринт
     * @param filePath путь к файлу
     * @throws IOException если произошла ошибка записи
     */
    public void writeMaze(Maze maze, Path filePath) throws IOException {
        MazeRenderer renderer = new MazeRenderer();
        String content = renderer.render(maze);
        writeMazeContent(content, filePath);
    }

    /**
     * Записывает лабиринт с решением в файл.
     *
     * @param maze лабиринт
     * @param path путь решения
     * @param start начальная точка
     * @param end конечная точка
     * @param filePath путь к файлу
     * @throws IOException если произошла ошибка записи
     */
    public void writeMazeWithSolution(Maze maze, academy.maze.dto.Path path, Point start, Point end, Path filePath)
            throws IOException {
        MazeRenderer renderer = new MazeRenderer();
        String content = renderer.render(maze, path, start, end);
        writeMazeContent(content, filePath);
    }

    private void writeMazeContent(String content, Path filePath) throws IOException {
        Path parent = filePath.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer = Files.newBufferedWriter(filePath)) {
            writer.write(content);
        }
    }

    private CellType parseCellType(char c) {
        // Все символы кроме '#' считаются проходимыми
        // Это включает пробел, 'O', 'X', '.' и т.д.
        return (c == WALL_CHAR) ? CellType.WALL : CellType.PATH;
    }
}
