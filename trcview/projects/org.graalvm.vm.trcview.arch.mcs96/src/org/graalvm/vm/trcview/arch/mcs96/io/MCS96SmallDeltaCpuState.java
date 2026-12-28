package org.graalvm.vm.trcview.arch.mcs96.io;

import java.io.IOException;
import java.util.Arrays;

import org.graalvm.vm.trcview.arch.ByteCodeReader;
import org.graalvm.vm.trcview.arch.mcs96.disasm.I8x9xDisassembler;
import org.graalvm.vm.util.BitTest;
import org.graalvm.vm.util.io.WordInputStream;

public class MCS96SmallDeltaCpuState extends MCS96CpuState {
    private final MCS96CpuState last;
    private final short reg;
    private final short which;
    private final short psw;

    public MCS96SmallDeltaCpuState(long step, WordInputStream in, int bitfield, MCS96CpuState last) throws IOException {
        super(step);

        this.last = last;

        pc = in.read16bit();

        int machinecodeLen = 6;
        machinecode = new byte[machinecodeLen];
        in.read(machinecode);

        // truncate array
        int len = new I8x9xDisassembler().getLength(new ByteCodeReader(machinecode, 0, false));
        machinecode = Arrays.copyOf(machinecode, len);

        which = (short) Integer.numberOfTrailingZeros(bitfield & 0x3F);
        if ((bitfield & 0x3F) != 0) {
            reg = in.read16bit();
        } else {
            reg = 0;
        }

        if (BitTest.test(bitfield, BIT_PSW)) {
            psw = in.read16bit();
        } else {
            psw = last.getPSW();
        }
    }

    @Override
    public short getReg(int i) {
        if (i == which) {
            return reg;
        } else {
            return last.getReg(i);
        }
    }

    @Override
    public short getPSW() {
        return psw;
    }
}
