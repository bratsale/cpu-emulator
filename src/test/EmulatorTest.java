package test;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import emulator.*;

public class EmulatorTest {

    private Registers registers;
    private Memory memory;
    private InstructionExecutor executor;

    @BeforeEach
    void setUp() {
        // Inicijalizacija novih, čistih instanci prije svakog testa
        registers = new Registers();
        memory = new Memory();
        executor = new InstructionExecutor(registers, memory);
    }

    // --- Grupa 1: Aritmetičke operacije (10 testova) ---
    @Test
    void testAddPositiveNumbers() {
        registers.set("R0", 5L);
        registers.set("R1", 10L);
        Instruction add = new Instruction("ADD", List.of("R0", "R1"));
        executor.execute(add);
        assertEquals(15L, registers.get("R0"), "ADD ne radi za pozitivne brojeve.");
    }

    @Test
    void testSubResultIsZero() {
        registers.set("R0", 50L);
        registers.set("R1", 50L);
        Instruction sub = new Instruction("SUB", List.of("R0", "R1"));
        executor.execute(sub);
        assertEquals(0L, registers.get("R0"), "SUB ne radi za rezultat nula.");
    }

    @Test
    void testDivByZeroThrowsException() {
        registers.set("R0", 100L);
        registers.set("R1", 0L);
        Instruction div = new Instruction("DIV", List.of("R0", "R1"));
        assertThrows(ArithmeticException.class, () -> executor.execute(div));
    }

    @Test
    void testAddNegativeNumbers() {
        registers.set("R0", -5L);
        registers.set("R1", -10L);
        executor.execute(new Instruction("ADD", List.of("R0", "R1")));
        assertEquals(-15L, registers.get("R0"), "ADD ne radi za negativne brojeve.");
    }

    @Test
    void testAddPositiveAndNegative() {
        registers.set("R0", 50L);
        registers.set("R1", -20L);
        executor.execute(new Instruction("ADD", List.of("R0", "R1")));
        assertEquals(30L, registers.get("R0"), "ADD ne radi za pozitivne i negativne brojeve.");
    }

    @Test
    void testSubNegativeNumbers() {
        registers.set("R0", -10L);
        registers.set("R1", -5L);
        executor.execute(new Instruction("SUB", List.of("R0", "R1")));
        assertEquals(-5L, registers.get("R0"), "SUB ne radi za negativne brojeve.");
    }

    @Test
    void testMulPositiveNumbers() {
        registers.set("R0", 3L);
        registers.set("R1", 4L);
        executor.execute(new Instruction("MUL", List.of("R0", "R1")));
        assertEquals(12L, registers.get("R0"), "MUL ne radi za pozitivne brojeve.");
    }

    @Test
    void testMulNegativeNumbers() {
        registers.set("R0", -3L);
        registers.set("R1", -4L);
        executor.execute(new Instruction("MUL", List.of("R0", "R1")));
        assertEquals(12L, registers.get("R0"), "MUL ne radi za negativne brojeve.");
    }

    @Test
    void testMulByZero() {
        registers.set("R0", 100L);
        registers.set("R1", 0L);
        executor.execute(new Instruction("MUL", List.of("R0", "R1")));
        assertEquals(0L, registers.get("R0"), "MUL ne radi s nulom.");
    }

    @Test
    void testDivPositiveNumbers() {
        registers.set("R0", 20L);
        registers.set("R1", 5L);
        executor.execute(new Instruction("DIV", List.of("R0", "R1")));
        assertEquals(4L, registers.get("R0"), "DIV ne radi za pozitivne brojeve.");
    }

    // --- Grupa 2: Logičke operacije (8 testova) ---
    @Test
    void testAndOperation() {
        registers.set("R0", 0b1100L); // 12
        registers.set("R1", 0b1010L); // 10
        Instruction and = new Instruction("AND", List.of("R0", "R1"));
        executor.execute(and);
        assertEquals(0b1000L, registers.get("R0"), "AND ne radi ispravno.");
    }

    @Test
    void testNotOperation() {
        registers.set("R0", 0L);
        Instruction not = new Instruction("NOT", List.of("R0"));
        executor.execute(not);
        assertEquals(-1L, registers.get("R0"), "NOT ne radi ispravno.");
    }

    @Test
    void testOrOperation() {
        registers.set("R0", 0b1100L); // 12
        registers.set("R1", 0b1010L); // 10
        executor.execute(new Instruction("OR", List.of("R0", "R1")));
        assertEquals(0b1110L, registers.get("R0"), "OR ne radi ispravno.");
    }

    @Test
    void testXorOperation() {
        registers.set("R0", 0b1100L); // 12
        registers.set("R1", 0b1010L); // 10
        executor.execute(new Instruction("XOR", List.of("R0", "R1")));
        assertEquals(0b0110L, registers.get("R0"), "XOR ne radi ispravno.");
    }

    @Test
    void testAndWithZero() {
        registers.set("R0", 0b1111L); // 15
        registers.set("R1", 0L);
        executor.execute(new Instruction("AND", List.of("R0", "R1")));
        assertEquals(0L, registers.get("R0"), "AND sa nulom ne radi.");
    }

    @Test
    void testOrWithZero() {
        registers.set("R0", 0b1111L); // 15
        registers.set("R1", 0L);
        executor.execute(new Instruction("OR", List.of("R0", "R1")));
        assertEquals(0b1111L, registers.get("R0"), "OR sa nulom ne radi.");
    }

    @Test
    void testXorWithSelf() {
        registers.set("R0", 123L);
        executor.execute(new Instruction("XOR", List.of("R0", "R0")));
        assertEquals(0L, registers.get("R0"), "XOR sa samim sobom ne rezultira nulom.");
    }

    @Test
    void testNotWithNegativeNumber() {
        registers.set("R0", -1L);
        executor.execute(new Instruction("NOT", List.of("R0")));
        assertEquals(0L, registers.get("R0"), "NOT ne radi ispravno na -1.");
    }

    // --- Grupa 3: MOV instrukcija (10 testova) ---
    @Test
    void testMovLiteralToRegister() {
        Instruction mov = new Instruction("MOV", List.of("R0", "42"));
        executor.execute(mov);
        assertEquals(42L, registers.get("R0"));
    }

    @Test
    void testMovRegisterToMemoryDirectly() {
        registers.set("R0", 12345L);
        Instruction mov = new Instruction("MOV", List.of("[100]", "R0"));
        executor.execute(mov);
        assertEquals(12345L, memory.loadLong(100));
    }

    @Test
    void testMovRegisterToRegister() {
        registers.set("R1", 123L);
        Instruction mov = new Instruction("MOV", List.of("R0", "R1"));
        executor.execute(mov);
        assertEquals(123L, registers.get("R0"));
    }

    @Test
    void testMovLiteralToMemoryDirectly() {
        Instruction mov = new Instruction("MOV", List.of("[100]", "42"));
        executor.execute(mov);
        assertEquals(42L, memory.loadLong(100));
    }

    @Test
    void testMovRegisterToMemoryIndirectly() {
        registers.set("R0", 999L); // Vrijednost za spremanje
        registers.set("R1", 200L); // Adresa
        Instruction mov = new Instruction("MOV", List.of("[R1]", "R0"));
        executor.execute(mov);
        assertEquals(999L, memory.loadLong(200));
    }

    @Test
    void testMovMemoryToRegisterDirectly() {
        memory.storeLong(300, 54321L);
        Instruction mov = new Instruction("MOV", List.of("R0", "[300]"));
        executor.execute(mov);
        assertEquals(54321L, registers.get("R0"));
    }

    @Test
    void testMovMemoryToRegisterIndirectly() {
        registers.set("R1", 400L); // Adresa
        memory.storeLong(400, 10101L);
        Instruction mov = new Instruction("MOV", List.of("R0", "[R1]"));
        executor.execute(mov);
        assertEquals(10101L, registers.get("R0"));
    }

    @Test
    void testMovInvalidRegisterThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            executor.execute(new Instruction("MOV", List.of("R9", "10")));
        }, "MOV u nepostojeci registar mora baciti izuzetak.");
    }

    // --- Grupa 4: Skokovi i poređenja (12 testova) ---
    @Test
    void testCmpAndJeSuccess() {
        registers.set("R0", 10L);
        registers.set("R1", 10L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JE", List.of("20")));
        assertEquals(20L, registers.get("PC"), "JE nije ispravno skočio.");
    }

    @Test
    void testCmpAndJneSuccess() {
        registers.set("R0", 10L);
        registers.set("R1", 11L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JNE", List.of("20")));
        assertEquals(20L, registers.get("PC"), "JNE nije ispravno skočio.");
    }

    @Test
    void testCmpAndJgeSuccess_Greater() {
        registers.set("R0", 15L);
        registers.set("R1", 10L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JGE", List.of("20")));
        assertEquals(20L, registers.get("PC"), "JGE nije skočio kada je R0 > R1.");
    }

    @Test
    void testCmpAndJgeSuccess_Equal() {
        registers.set("R0", 10L);
        registers.set("R1", 10L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JGE", List.of("20")));
        assertEquals(20L, registers.get("PC"), "JGE nije skočio kada je R0 == R1.");
    }

    @Test
    void testCmpAndJlSuccess() {
        registers.set("R0", 10L);
        registers.set("R1", 15L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JL", List.of("20")));
        assertEquals(20L, registers.get("PC"), "JL nije ispravno skočio.");
    }

    @Test
    void testJmpLiteral() {
        registers.set("PC", 5L);
        executor.execute(new Instruction("JMP", List.of("25")));
        assertEquals(25L, registers.get("PC"), "JMP sa literalom ne radi.");
    }

    @Test
    void testJmpRegister() {
        registers.set("R0", 30L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("JMP", List.of("R0")));
        assertEquals(30L, registers.get("PC"), "JMP s registrom ne radi.");
    }

    @Test
    void testCmpAndJeNoJump() {
        registers.set("R0", 10L);
        registers.set("R1", 11L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JE", List.of("20")));
        assertEquals(5L, registers.get("PC"), "JE je skočio, a nije trebao.");
    }

    @Test
    void testCmpAndJneNoJump() {
        registers.set("R0", 10L);
        registers.set("R1", 10L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JNE", List.of("20")));
        assertEquals(5L, registers.get("PC"), "JNE je skočio, a nije trebao.");
    }

    @Test
    void testCmpAndJgeNoJump() {
        registers.set("R0", 5L);
        registers.set("R1", 10L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JGE", List.of("20")));
        assertEquals(5L, registers.get("PC"), "JGE je skočio, a nije trebao.");
    }

    @Test
    void testCmpAndJlNoJump() {
        registers.set("R0", 15L);
        registers.set("R1", 10L);
        registers.set("PC", 5L);
        executor.execute(new Instruction("CMP", List.of("R0", "R1")));
        executor.execute(new Instruction("JL", List.of("20")));
        assertEquals(5L, registers.get("PC"), "JL je skočio, a nije trebao.");
    }

    // --- Grupa 5: IN i OUT instrukcije (4+ testova) ---
    @Test
    void testOutInstruction() {
        // Privremeno preusmjeravamo System.out u naš stream
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        registers.set("R0", 123L);
        executor.execute(new Instruction("OUT", List.of("R0")));

        // Vraćamo standardni System.out
        System.setOut(originalOut);

        String expectedOutput = "Vrijednost registra R0: 123" + System.lineSeparator();
        assertEquals(expectedOutput, outContent.toString());
    }

    @Test
    void testOutInstructionWithNegativeValue() {
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));

        registers.set("R1", -45L);
        executor.execute(new Instruction("OUT", List.of("R1")));

        System.setOut(originalOut);

        String expectedOutput = "Vrijednost registra R1: -45" + System.lineSeparator();
        assertEquals(expectedOutput, outContent.toString());
    }

    @Test
    void testOutWithInvalidRegisterThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> {
            executor.execute(new Instruction("OUT", List.of("R5")));
        });
    }

    @Test
    void testInInstruction() {
        // Privremeno preusmjeravamo System.in
        String simulatedInput = "456";
        InputStream inContent = new ByteArrayInputStream(simulatedInput.getBytes());
        InputStream originalIn = System.in;
        System.setIn(inContent);

        executor.execute(new Instruction("IN", List.of("R1")));

        // Vraćamo standardni System.in
        System.setIn(originalIn);

        assertEquals(456L, registers.get("R1"));
    }

    @Test
    void testInWithInvalidInputThrowsException() {
        String simulatedInput = "abc"; // Neispravan unos
        InputStream inContent = new ByteArrayInputStream(simulatedInput.getBytes());
        InputStream originalIn = System.in;
        System.setIn(inContent);

        assertThrows(RuntimeException.class, () -> {
            executor.execute(new Instruction("IN", List.of("R1")));
        });

        System.setIn(originalIn);
    }

    // --- Grupa 6: Registers klasa (5 testova) ---
    @Test
    void testRegistersInitialState() {
        assertEquals(0L, registers.get("R0"));
        assertEquals(0L, registers.get("R1"));
        assertEquals(0L, registers.get("R2"));
        assertEquals(0L, registers.get("R3"));
        assertEquals(0L, registers.get("PC"));
    }

    @Test
    void testSetAndGetValidRegister() {
        registers.set("R0", 999L);
        assertEquals(999L, registers.get("R0"));
    }

    @Test
    void testSetThrowsExceptionForUnknownRegister() {
        assertThrows(IllegalArgumentException.class, () -> registers.set("R9", 100L));
    }

    @Test
    void testSetPC() {
        registers.set("PC", 10L);
        assertEquals(10L, registers.get("PC"));
    }

    @Test
    void testSetPCWithNegativeValueThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> registers.set("PC", -1L));
    }

    // --- Grupa 7: Memory klasa (5 testova) ---
    @Test
    void testStoreAndLoadLong() {
        memory.storeLong(500, 987654321L);
        assertEquals(987654321L, memory.loadLong(500));
    }

    @Test
    void testLoadFromEmptyAddressReturnsZero() {
        assertEquals(0L, memory.loadLong(1000));
    }

    @Test
    void testInvalidMemoryAddressThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> memory.loadLong(-1L));
    }

    @Test
    void testMemoryHighAddress() {
        long highAddress = Long.MAX_VALUE / 2;
        memory.storeLong(highAddress, 1L);
        assertEquals(1L, memory.loadLong(highAddress));
    }

    @Test
    void testStoreAndLoadByte() {
        memory.writeByte(100, (byte) 255);
        assertEquals((byte) 255, memory.readByte(100));
    }

    // --- Grupa 8: Ostali testovi ---
    @Test
    void testHaltInstructionSetsHaltedFlag() {
        executor.execute(new Instruction("HALT", List.of()));
        assertTrue(executor.isHalted());
    }

    @Test
    void testInvalidInstructionThrowsException() {
        Instruction invalid = new Instruction("NEPOSTOJECA", List.of());
        assertThrows(IllegalArgumentException.class, () -> executor.execute(invalid));
    }

    @Test
    void testInvalidNumberOfOperandsThrowsException() {
        Instruction invalid = new Instruction("ADD", List.of("R0"));
        assertThrows(IllegalArgumentException.class, () -> executor.execute(invalid));
    }

    @Test
    void testHaltInstructionDoesNotChangePC() {
        registers.set("PC", 10L);
        executor.execute(new Instruction("HALT", List.of()));
        assertEquals(10L, registers.get("PC"), "HALT je promijenio PC.");
    }
}