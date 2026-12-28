package org.graalvm.vm.trcview.arch.mcs96.io;

import java.io.IOException;
import java.util.Arrays;

import org.graalvm.vm.trcview.arch.ByteCodeReader;
import org.graalvm.vm.trcview.arch.mcs96.disasm.I8x9xDisassembler;
import org.graalvm.vm.util.BitTest;
import org.graalvm.vm.util.io.Endianess;
import org.graalvm.vm.util.io.WordInputStream;

public class MCS96DeltaCpuState extends MCS96CpuState {
    private final MCS96CpuState last;
    private final int bitfield;
    private final byte[] data;

    public MCS96DeltaCpuState(long step, WordInputStream in, int bitfield, MCS96CpuState last) throws IOException {
        super(step);

        this.last = last;
        this.bitfield = bitfield;

        pc = in.read16bit();

        int machinecodeLen = 6;
        machinecode = new byte[machinecodeLen];
        in.read(machinecode);

        // truncate array
        int len = new I8x9xDisassembler().getLength(new ByteCodeReader(machinecode, 0, false));
        machinecode = Arrays.copyOf(machinecode, len);

        int size = 0;
        for (int i = 0; i < 6; i++) {
            if ((bitfield & (1 << i)) != 0) {
                size += 2;
            }
        }
        if (BitTest.test(bitfield, BIT_PSW)) {
            size += 2;
        }

        data = new byte[size];
        in.read(data);
    }

    @Override
    public short getReg(int i) {
        if (BitTest.test(bitfield, 1 << i)) {
            int offset = 0;
            for (int j = 0; j < i; j++) {
                if ((bitfield & (1 << j)) != 0) {
                    offset += 2;
                }
            }
            return Endianess.get16bitLE(data, offset);
        } else {
            return last.getReg(i);
        }
    }

    @Override
    public short getPSW() {
        if (BitTest.test(bitfield, BIT_PSW)) {
            int offset = 0;
            for (int i = 0; i < 6; i++) {
                if ((bitfield & (1 << i)) != 0) {
                    offset += 2;
                }
            }
            return Endianess.get16bitLE(data, offset);
        } else {
            return last.getPSW();
        }
    }
}
