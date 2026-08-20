import java.nio.file.Files;
import java.nio.file.Paths;
import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        // Check if file path is provided
        if (args.length == 0) {
            System.out.println("Usage: java Main <source_file>");
            return;
        }

        String filePath = args[0];

        try {
            // Read file content into String
            String sourceCode = new String(Files.readAllBytes(Paths.get(filePath)));

            // Pass to interpreter
            Interpreter.run(sourceCode);

        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
}