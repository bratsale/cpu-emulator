package emulator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Memory {
    private final Map<Long, Byte> memory = new HashMap<>();
    public static List<Instruction> instructions = new ArrayList<>();

    public byte readByte(long address) {
        validateAddress(address);
        return memory.getOrDefault(address, (byte) 0);
    }

    public void writeByte(long address, byte value) {
        validateAddress(address);
        memory.put(address, value);
    }

    /*
    Da ne komplikujemo sa BigInt, u Javi ne možemo predstaviti 2^64 preko long-a jer ne postoji unsigned long
    Pa prema tome long ide od -2^63 do 2^63, i onda smo za uslov stavili samo address < 0 jer se podrazumijeva
    Da vrijednost ide do MAX_LONG
     */
    private void validateAddress(long address) {
        // Za 64-bitni prostor memorije
        if (address < 0) {
            throw new IllegalArgumentException("Nevažeća memorijska adresa: " + address);
        }
    }


    public void dump(long from, long to) {
        System.out.printf("=== Memorija od 0x%X do 0x%X ===%n", from, to);
        for (long i = from; i <= to; i++) {
            byte b = readByte(i);
            System.out.printf("0x%016X: %02X (%c)%n", i, b, (char) b);
        }
    }

    public long loadLong(long address) {
        validateAddress(address);
        long value = 0;
        for (int i = 0; i < 8; i++) {
            value <<= 8;
            value |= (readByte(address + i) & 0xFF);
        }
        return value;
    }

    public void storeLong(long address, long value) {
        validateAddress(address);
        for (int i = 7; i >= 0; i--) {
            byte b = (byte) (value & 0xFF);
            writeByte(address + i, b);
            value >>= 8;
        }
    }

}
