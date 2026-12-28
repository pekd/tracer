package org.graalvm.vm.trcview.arch.mcs96.io;

public class MCS96ZeroCpuState extends MCS96CpuState {
    public MCS96ZeroCpuState(long step) {
        super(step);

        pc = 0;
        machinecode = new byte[0];
    }

    @Override
    public short getReg(int i) {
        return 0;
    }

    @Override
    public short getPSW() {
        return 0;
    }
}
