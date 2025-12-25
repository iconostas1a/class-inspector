package academy;

import java.util.concurrent.Callable;
import picocli.CommandLine;
import picocli.CommandLine.Command;

@Command(name = "academy.ClassInspector run", version = "1.0", mixinStandardHelpOptions = true)
public class Application implements Callable<Integer> {

    @CommandLine.Option(
            names = {"--class", "-c"},
            required = true)
    private String className;

    @CommandLine.Option(
            names = {"--format", "-f"},
            defaultValue = "TEXT")
    private Format format;

    enum Format {
        TEXT,
        JSON
    }

    public static void main(String[] args) {
        int exitCode = new CommandLine(new Application()).execute(args);
        System.exit(exitCode);
    }

    @Override
    public Integer call() {
        try {
            Class<?> clazz = Class.forName(className);
            String output = ClassInspector.inspect(clazz, format.name());
            System.out.println(output);
            return 0;
        } catch (ClassNotFoundException e) {
            System.err.println("Class not found: " + className);
            return 2;
        } catch (IllegalArgumentException e) {
            System.err.println(e.getMessage());
            return 2;
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return 1;
        }
    }
}
