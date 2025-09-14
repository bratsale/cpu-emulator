package emulator;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Parser {

    public static List<Instruction> parseFile(Path filePath) throws IOException {
        List<String> lines = Files.readAllLines(filePath);
        List<Instruction> instructions = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty() || line.startsWith(";")) continue;

            // Uklanjamo linije i komentare generalno
            int commentIndex = line.indexOf(';');
            if (commentIndex != -1) {
                line = line.substring(0, commentIndex).trim();
            }

            String[] tokens = line.split("\\s+");
            if (tokens.length == 0) continue;

            String name = tokens[0];
            List<String> operands = new ArrayList<>();

            for (int i = 1; i < tokens.length; i++) {
                operands.add(tokens[i]);
            }

            instructions.add(new Instruction(name, operands));
        }

        return instructions;
    }
}
