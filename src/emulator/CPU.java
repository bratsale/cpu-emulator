package emulator;

import java.nio.file.Path;
import java.util.List;

public class CPU {
    private final Memory memory;
    private final Registers registers;
    private final InstructionExecutor executor;

    public CPU() {
        this.memory = new Memory();
        this.registers = new Registers();
        this.executor = new InstructionExecutor(registers, memory);
    }

    public void run(Path asmFile) throws Exception {
        List<Instruction> instructions = Parser.parseFile(asmFile);
        registers.set("PC", 0);

        while (!executor.isHalted()) {
            int pc = (int) registers.get("PC");
            if (pc < 0 || pc >= instructions.size()) {
                System.out.println("Program Counter izvan granica: " + pc);
                break;
            }

            Instruction instr = instructions.get(pc);
            System.out.println("Izvršavam instrukciju: " + instr);
            executor.execute(instr);
            registers.dump();

            int nextPc = (int) registers.get("PC");
            if (nextPc == pc) {
                registers.set("PC", pc + 1);
            }
        }

        registers.dump();
    }
}
