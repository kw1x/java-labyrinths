package academy;

import academy.commands.GenerateCommand;
import academy.commands.InteractiveCommand;
import academy.commands.SolveCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(
        name = "maze-app",
        version = "1.0",
        description = "Maze generator and solver CLI application.",
        mixinStandardHelpOptions = true,
        subcommands = {GenerateCommand.class, SolveCommand.class, InteractiveCommand.class})
public class Application implements Runnable {

    public static void main(String[] args) {
        // Устанавливаем системный разделитель строк для совместимости с тестами
        System.setProperty("line.separator", "\n");

        // Если нет аргументов, запускаем интерактивный режим
        if (args.length == 0) {
            args = new String[] {"interactive"};
        }

        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public void run() {
        // При запуске без команд показываем справку
        new CommandLine(this).usage(System.out);
    }
}
