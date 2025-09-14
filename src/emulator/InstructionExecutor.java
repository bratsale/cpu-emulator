package emulator;

import java.util.List;

public class InstructionExecutor {

    private final Registers registers;
    private final Memory memory;

    private boolean halted = false;

    private int lastComparison = 0;

    public InstructionExecutor(Registers registers, Memory memory) {
        this.registers = registers;
        this.memory = memory;
    }

    public boolean isHalted() {
        return halted;
    }

    public void execute(Instruction instr) {
        String opcode = instr.getName().toUpperCase();
        List<String> operands = instr.getOperands();

        switch (opcode) {
            case "MOV" -> executeMOV(operands);
            case "ADD" -> executeADD(operands);
            case "SUB" -> executeSUB(operands);
            case "MUL" -> executeMUL(operands);
            case "DIV" -> executeDIV(operands);
            case "AND" -> executeAND(operands);
            case "OR"  -> executeOR(operands);
            case "XOR" -> executeXOR(operands);
            case "NOT" -> executeNOT(operands);
            case "CMP" -> executeCMP(operands);
            case "JMP", "JE", "JNE", "JGE", "JL" -> executeJump(opcode, operands);
            case "IN"  -> executeIN(operands);
            case "OUT" -> executeOUT(operands);
            case "HALT" -> halted = true;
            default -> throw new IllegalArgumentException("Nepoznata instrukcija: " + opcode);
        }
    }

    private void executeMOV(List<String> ops) {
        if (ops.size() != 2) throw new IllegalArgumentException("MOV očekuje 2 operanda.");
        String dst = ops.get(0);
        String src = ops.get(1);

        long value = resolveValue(src);
        assignValue(dst, value);
    }


    private void executeADD(List<String> ops) {
        if (ops.size() != 2) {
            throw new IllegalArgumentException("ADD očekuje 2 operanda.");
        }
        long op1 = resolveValue(ops.get(0));
        long op2 = resolveValue(ops.get(1));
        assignValue(ops.get(0), op1 + op2);
    }

    private void executeSUB(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        long result = left - right;
        assignValue(ops.get(0), result);
    }


    private void executeMUL(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        assignValue(ops.get(0), left * right);
    }

    private void executeDIV(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        if (right == 0) throw new ArithmeticException("Dijeljenje nulom.");
        assignValue(ops.get(0), left / right);
    }

    private void executeAND(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        assignValue(ops.get(0), left & right);
    }

    private void executeOR(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        assignValue(ops.get(0), left | right);
    }

    private void executeXOR(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        assignValue(ops.get(0), left ^ right);
    }

    private void executeNOT(List<String> ops) {
        long value = resolveValue(ops.get(0));
        assignValue(ops.get(0), ~value);
    }


    private void executeCMP(List<String> ops) {
        long left = resolveValue(ops.get(0));
        long right = resolveValue(ops.get(1));
        lastComparison = Long.compare(left, right); // -1, 0, 1
    }

    private void executeJump(String opcode, List<String> ops) {
        long target = resolveValue(ops.get(0)); // može biti literal, registar ili [adresa]

        boolean shouldJump = switch (opcode) {
            case "JMP" -> true;
            case "JE"  -> lastComparison == 0;
            case "JNE" -> lastComparison != 0;
            case "JGE" -> lastComparison >= 0;
            case "JL"  -> lastComparison < 0;
            default    -> false;
        };

        if (shouldJump) {
            registers.set("PC", target);
        }
    }


    private void executeIN(List<String> ops) {
        if (ops.size() != 1) throw new IllegalArgumentException("IN očekuje 1 operand");

        System.out.print("Unesi vrijednost za " + ops.get(0) + ": ");
        try {
            long input = new java.util.Scanner(System.in).nextLong();
            registers.set(ops.get(0), input);
        } catch (Exception e) {
            throw new RuntimeException("Neispravan unos za IN instrukciju.");
        }
    }

    private void executeOUT(List<String> ops) {
        if (ops.size() != 1) throw new IllegalArgumentException("OUT očekuje 1 operand");

        long value = registers.get(ops.get(0));
        System.out.println("Vrijednost registra " + ops.get(0) + ": " + value);
    }

    private boolean isRegister(String op) {
        return op.matches("R[0-9]+") || op.equalsIgnoreCase("PC");
    }

    private boolean isMemoryAddress(String op) {
        return op.matches("\\[.*\\]");
    }

    private long resolveValue(String operand) {
        if (isMemoryAddress(operand)) {
            String inner = operand.substring(1, operand.length() - 1);
            long addr = isRegister(inner) ? registers.get(inner) : Long.parseLong(inner);
            return memory.loadLong(addr);
        } else if (isRegister(operand)) {
            return registers.get(operand);
        } else {
            return Long.parseLong(operand);
        }
    }

    private void assignValue(String operand, long value) {
        if (isMemoryAddress(operand)) {
            String inner = operand.substring(1, operand.length() - 1);
            long addr = isRegister(inner) ? registers.get(inner) : Long.parseLong(inner);
            memory.storeLong(addr, value);
        } else if (isRegister(operand)) {
            registers.set(operand, value);
        } else {
            throw new IllegalArgumentException("Lijeva strana MOV mora biti registar ili memorijska adresa.");
        }
    }

}
