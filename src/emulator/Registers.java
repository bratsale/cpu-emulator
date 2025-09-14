package emulator;

import java.util.HashMap;
import java.util.Map;

public class Registers {
    private final Map<String, Long> registers;
    private long pc; // Program Counter

    /**
     * pc posmatra "linije" samo kao instrukcije
     * odnosno, ako kaže "skoči na liniju 20" misli se na 20. instrukciju po redu u .asm fajlu, ne na 20 liniju fajla
     * TODO: provjeriti treba li to tako :D
     */
    public Registers() {
        registers = new HashMap<>();
        registers.put("R0", 0L);
        registers.put("R1", 0L);
        registers.put("R2", 0L);
        registers.put("R3", 0L);
        this.pc = 0;  // Inicijalizacija pc na 0, veoma bitno zbog test.asm zapamtiti da ide od nule!
    }

    public long get(String name) {
        if (name.equals("PC")) {
            return pc; // Posebno vraćanje za pc
        }
        if (!registers.containsKey(name)) throw new IllegalArgumentException("Nepoznat registar: " + name);
        return registers.get(name);
    }

    public void set(String name, long value) {
        if (name.equals("PC")) {
            if (value < 0) {
                throw new IllegalArgumentException("PC (Program Counter) ne može imati negativnu vrijednost.");
            }
            pc = value;
        } else {
            if (!registers.containsKey(name)) {
                throw new IllegalArgumentException("Nepoznat registar: " + name);
            }
            registers.put(name, value);
        }
    }

    public void dump() {
        System.out.println("=== Registarski sadržaj ===");
        registers.forEach((k, v) -> System.out.printf("%s: %d (0x%X)%n", k, v, v));
        System.out.printf("PC: %d (0x%X)%n", pc, pc);
    }
}
