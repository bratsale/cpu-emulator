package emulator;

import java.nio.file.Path;

public class Main {
    public static void main(String[] args) throws Exception {
        CPU cpu = new CPU();
        cpu.run(Path.of("src/test.asm"));
    }
}
