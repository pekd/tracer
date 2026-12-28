package org.graalvm.vm.trcview.arch.mcs96.io;

import java.io.IOException;
import java.util.Arrays;

import org.graalvm.vm.trcview.arch.ByteCodeReader;
import org.graalvm.vm.trcview.arch.mcs96.disasm.I8x9xDisassembler;
import org.graalvm.vm.util.io.WordInputStream;

public class MCS96TinyDeltaCpuState extends MCS96CpuState {
    private final MCS96CpuState last;

    public MCS96TinyDeltaCpuState(long step, WordInputStream in, MCS96CpuState last) throws IOException {
        super(step);

        this.last = last;

        pc = in.read16bit();

        int machinecodeLen = 6;
        machinecode = new byte[machinecodeLen];
        in.read(machinecode);

        // truncate array
        int len = new I8x9xDisassembler().getLength(new ByteCodeReader(machinecode, 0, false));
        machinecode = Arrays.copyOf(machinecode, len);
    }

    @Override
    public short getReg(int i) {
        return last.getReg(i);
    }

    @Override
    public short getPSW() {
        return last.getPSW();
    }
}
