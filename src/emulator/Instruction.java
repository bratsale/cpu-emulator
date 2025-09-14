package emulator;

import java.util.List;

public class Instruction {
    private final String name;
    private final List<String> operands;

    public Instruction(String name, List<String> operands) {
        this.name = name.toUpperCase();
        this.operands = operands;
    }

    public String getName() {
        return name;
    }

    public List<String> getOperands() {
        return operands;
    }

    @Override
    public String toString() {
        return name + " " + String.join(" ", operands);
    }
}
