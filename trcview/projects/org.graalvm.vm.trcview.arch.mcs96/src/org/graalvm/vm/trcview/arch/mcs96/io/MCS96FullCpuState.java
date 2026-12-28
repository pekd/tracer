package org.graalvm.vm.trcview.arch.mcs96.io;

public class MCS96FullCpuState extends MCS96CpuState {
    private final short[] reg;
    private final short psw;

    public MCS96FullCpuState(MCS96CpuState last) {
        super(last.getStep());
        pc = (short) last.getPC();
        machinecode = last.getMachinecode();
        reg = new short[6];
        for (int i = 0; i < 6; i++) {
            reg[i] = last.getReg(i);
        }
        psw = last.getPSW();
    }

    @Override
    public short getReg(int i) {
        return reg[i];
    }

    @Override
    public short getPSW() {
        return psw;
    }
}
