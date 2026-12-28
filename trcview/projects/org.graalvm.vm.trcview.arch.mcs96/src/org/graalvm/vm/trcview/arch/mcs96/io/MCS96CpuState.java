package org.graalvm.vm.trcview.arch.mcs96.io;

import org.graalvm.vm.trcview.arch.io.CpuState;
import org.graalvm.vm.util.HexFormatter;

public abstract class MCS96CpuState extends MCS96StepEvent implements CpuState {
    private static final int F_ST = 0x0100;
    private static final int F_I = 0x0200;
    private static final int F_C = 0x0800;
    private static final int F_VT = 0x1000;
    private static final int F_V = 0x2000;
    private static final int F_N = 0x4000;
    private static final int F_Z = 0x8000;

    protected static final int BIT_PSW = 1 << 6;

    protected short pc;
    protected byte[] machinecode;

    public MCS96CpuState(long step) {
        super(0, step);
    }

    @Override
    public long getPC() {
        return Short.toUnsignedLong(pc);
    }

    public abstract short getReg(int i);

    public abstract short getPSW();

    @Override
    public long get(String name) {
        switch (name.toLowerCase()) {
            case "pc":
                return getPC();
            case "ax":
                return Short.toUnsignedLong(getReg(2));
            case "al":
                return Byte.toUnsignedLong((byte) getReg(2));
            case "ah":
                return Byte.toUnsignedLong((byte) (getReg(2) >> 8));
            case "bx":
                return Short.toUnsignedInt(getReg(4));
            case "bl":
                return Byte.toUnsignedInt((byte) getReg(4));
            case "bh":
                return Byte.toUnsignedInt((byte) (getReg(4) >> 8));
            case "cx":
                return Short.toUnsignedInt(getReg(5));
            case "cl":
                return Byte.toUnsignedInt((byte) getReg(5));
            case "ch":
                return Byte.toUnsignedInt((byte) (getReg(5) >> 8));
            case "dx":
                return Short.toUnsignedInt(getReg(3));
            case "dl":
                return Byte.toUnsignedInt((byte) getReg(3));
            case "dh":
                return Byte.toUnsignedInt((byte) (getReg(3) >> 8));
            case "psw":
                return Short.toUnsignedInt(getPSW());
            default:
                throw new IllegalArgumentException("unknown register " + name);
        }
    }

    @Override
    public MCS96CpuState getState() {
        return this;
    }

    @Override
    public byte[] getMachinecode() {
        return machinecode;
    }

    private static void psw(StringBuilder buf, short word, char c, int bit) {
        if ((word & bit) != 0) {
            buf.append(c);
        } else {
            buf.append('-');
        }
    }

    private void reg(StringBuilder buf, int i, String name) {
        int reg = Short.toUnsignedInt(getReg(i));
        buf.append("{{");
        buf.append(name);
        buf.append("}}S={{");
        buf.append(HexFormatter.tohex(reg, 4));
        buf.append("}}x");
    }

    @Override
    public String toString() {
        StringBuilder buf = new StringBuilder();
        reg(buf, 2, "AX");
        buf.append(' ');
        reg(buf, 3, "DX");
        buf.append('\n');
        reg(buf, 4, "BX");
        buf.append(' ');
        reg(buf, 5, "CX");
        buf.append('\n');
        reg(buf, 0, "SP");
        buf.append("\n\n");

        short psw = getPSW();
        buf.append("{{PC}}S={{");
        buf.append(HexFormatter.tohex(getPC(), 6));
        buf.append("}}x {{PSW}}S={{");
        buf.append(HexFormatter.tohex(Short.toUnsignedInt(psw), 4));
        buf.append("}}x [");
        psw(buf, psw, 'Z', F_Z);
        buf.append(' ');
        psw(buf, psw, 'N', F_N);
        buf.append(' ');
        psw(buf, psw, 'V', F_V);
        buf.append(' ');
        psw(buf, psw, 'v', F_VT);
        buf.append(' ');
        psw(buf, psw, 'C', F_C);
        buf.append(' ');
        psw(buf, psw, 'I', F_I);
        buf.append(' ');
        psw(buf, psw, 'S', F_ST);
        buf.append("]");

        return buf.toString();
    }
}
