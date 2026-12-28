package org.graalvm.vm.trcview.arch.mcs96.disasm;

import java.util.ArrayList;
import java.util.List;

import org.graalvm.vm.trcview.arch.BranchTarget;
import org.graalvm.vm.trcview.arch.CodeReader;
import org.graalvm.vm.trcview.arch.Disassembler;
import org.graalvm.vm.trcview.arch.io.InstructionType;
import org.graalvm.vm.trcview.disasm.AssemblerInstruction;
import org.graalvm.vm.trcview.disasm.Operand;
import org.graalvm.vm.trcview.disasm.Token;
import org.graalvm.vm.trcview.disasm.Type;
import org.graalvm.vm.trcview.net.TraceAnalyzer;
import org.graalvm.vm.util.HexFormatter;

public class MCS96Disassembler extends Disassembler {
    private final DisasmEntry[] entries;

    protected MCS96Disassembler(DisasmEntry[] entries) {
        this.entries = entries;
    }

    protected MCS96Disassembler(DisasmEntry[] entries, TraceAnalyzer trc) {
        super(trc);
        this.entries = entries;
    }

    @Override
    public String[] getDisassembly(CodeReader code) {
        AssemblerInstruction asm = disassemble(code);
        if (asm == null) {
            return null;
        } else {
            return getDisassembly(asm);
        }
    }

    @Override
    public AssemblerInstruction disassemble(CodeReader code) {
        try {
            return disasm(code);
        } catch (IndexOutOfBoundsException e) {
            return null;
        }
    }

    @Override
    public BranchTarget getBranchTarget(CodeReader code) {
        // return MCS96InstructionBranchDecoder.getBranchTarget(code);
        return null;
    }

    protected static boolean BIT(int x, int bit) {
        return ((x >> bit) & 1) != 0;
    }

    protected static int BIT(int x, int n, int w) {
        int mask = (1 << w) - 1;
        int result = x >> n;
        return result & mask;
    }

    protected Token regname8(byte reg, @SuppressWarnings("unused") boolean isDest) {
        switch (reg) {
            case 0x00:
                return new Token(Type.REGISTER, "0");

            case 0x08:
                return new Token(Type.REGISTER, "int_mask");

            case 0x09:
                return new Token(Type.REGISTER, "int_pending");

            case 0x1c:
                return new Token(Type.REGISTER, "al");

            case 0x1d:
                return new Token(Type.REGISTER, "ah");

            case 0x1e:
                return new Token(Type.REGISTER, "dl");

            case 0x1f:
                return new Token(Type.REGISTER, "dh");

            case 0x20:
                return new Token(Type.REGISTER, "bl");

            case 0x21:
                return new Token(Type.REGISTER, "bh");

            case 0x22:
                return new Token(Type.REGISTER, "cl");

            case 0x23:
                return new Token(Type.REGISTER, "ch");

            default: {
                int addr = Byte.toUnsignedInt(reg);
                String name = getName(addr);
                if (name == null) {
                    return new Token(Type.LABEL, HexFormatter.tohex(addr, 2), addr);
                } else {
                    return new Token(Type.LABEL, name, addr);
                }
            }
        }
    }

    protected Token regname16(byte reg, @SuppressWarnings("unused") boolean isDest) {
        switch (reg) {
            case 0x00:
                return new Token(Type.REGISTER, "0");

            case 0x18:
                return new Token(Type.REGISTER, "sp");

            case 0x1c:
                return new Token(Type.REGISTER, "ax");

            case 0x1e:
                return new Token(Type.REGISTER, "dx");

            case 0x20:
                return new Token(Type.REGISTER, "bx");

            case 0x22:
                return new Token(Type.REGISTER, "cx");

            default: {
                int addr = Byte.toUnsignedInt(reg);
                String name = getName(addr);
                if (name == null) {
                    return new Token(Type.LABEL, HexFormatter.tohex(Byte.toUnsignedInt(reg), 2), addr);
                } else {
                    return new Token(Type.LABEL, name, addr);
                }
            }
        }
    }

    private Operand regnameIndirect(byte reg) {
        if (BIT(reg, 0)) {
            return new Operand(new Token(Type.OTHER, "["), regname16((byte) (reg & 0xFE), false), new Token(Type.OTHER, "]"));
        } else {
            return new Operand(new Token(Type.OTHER, "["), regname16(reg, false), new Token(Type.OTHER, "]"));
        }

    }

    private Operand regnameIndexed(byte reg, byte delta) {
        if (reg == 0x00) {
            if (delta < 0) {
                int value = Byte.toUnsignedInt(delta) | 0xFF00;
                return new Operand(Type.OFFSET, HexFormatter.tohex(value, 4), delta);
            } else {
                return new Operand(Type.OFFSET, HexFormatter.tohex(delta, 2), delta);
            }
        } else {
            if (delta < 0) {
                return new Operand(new Token(Type.OTHER, "-"),
                                new Token(Type.OFFSET, HexFormatter.tohex(-delta, 2), delta),
                                new Token(Type.OTHER, "["),
                                regname16(reg, false),
                                new Token(Type.OTHER, "]"));
            } else {
                return new Operand(new Token(Type.OFFSET, HexFormatter.tohex(delta, 2), delta),
                                new Token(Type.OTHER, "["),
                                regname16(reg, false),
                                new Token(Type.OTHER, "]"));
            }
        }
    }

    protected static class DisasmEntry {
        protected final String opcode;
        protected final String opcodeFE;
        protected final DASM mode;
        protected final InstructionType type;

        protected DisasmEntry(String opcode, String opcodeFE, DASM mode, InstructionType type) {
            this.opcode = opcode;
            this.opcodeFE = opcodeFE;
            this.mode = mode;
            this.type = type;
        }
    }

    protected static final int STEP_OVER = 1;
    protected static final int STEP_COND = 2;

    // @formatter:off
    protected static enum DASM {
            none(1),              /* No parameters */
            nop_2(2),             /* One ignored parameter byte */
            rel8(2),              /* Relative, 8 bits */
            rel11(2),             /* Relative, 11 bits */
            rel16(3),             /* Relative, 16 bits */
            rrel8(3),             /* Register (8-bit) + relative, 8 bits */
            brrel8(3),            /* Bit test + register + relative, 8 bits */
            wrrel8(3),            /* Register (16-bit) + relative, 8 bits */
            direct_1b(2),         /* Register-direct references, 1 operator, 8 bits */
            direct_2b(3),         /* Register-direct references, 2 operators, 8 bits */
            direct_2e(3),         /* Register-direct references, 2 operators, 8 bits extended to 16 */
            direct_3b(4),         /* Register-direct references, 3 operators, 8 bits */
            direct_3e(4),         /* Register-direct references, 3 operators, 8 bits extended to 16 */
            direct_1w(2),         /* Register-direct references, 1 operator, 16 bits */
            direct_2w(3),         /* Register-direct references, 2 operators, 16 bits */
            direct_3w(4),         /* Register-direct references, 3 operators, 16 bits */
            immed_1b(2),          /* Immediate references to byte, 1 operator, 8 bits */
            immed_2b(3),          /* Immediate references to byte, 2 operators, 8 bits */
            immed_2e(3),          /* Immediate references to byte, 2 operators, 8 bits extended to 16 */
            immed_or_reg_2b(3),   /* Immediate references to byte or register, 2 operators, 8 bits */
            immed_3b(4),          /* Immediate references to byte, 3 operators, 8 bits */
            immed_3e(4),          /* Immediate references to byte, 3 operators, 8 bits extended to 16 */
            immed_1w(3),          /* Immediate references to word, 1 operator, 16 bits */
            immed_2w(4),          /* Immediate references to word, 2 operators, 16 bits */
            immed_or_reg_2w(3),   /* Immediate references to byte or register, 2 operators, 16 bits */
            immed_3w(5),          /* Immediate references to word, 3 operators, 16 bits */
            indirect_1n(2),       /* Indirect normal, 1 operator */
            indirect_1w(2),       /* Indirect, normal or auto-incrementing, 1 operator, 16 bits */
            indirect_2b(3),       /* Indirect, normal or auto-incrementing, 2 operators, 8 bits */
            indirect_2w(3),       /* Indirect, normal or auto-incrementing, 2 operators, 16 bits */
            indirect_3b(4),       /* Indirect, normal or auto-incrementing, 3 operators, 8 bits */
            indirect_3e(4),       /* Indirect, normal or auto-incrementing, 3 operators, 8 bits extended to 16 */
            indirect_3w(4),       /* Indirect, normal or auto-incrementing, 3 operators, 16 bits */
            indexed_1w(3),        /* Indexed, short or long, 1 operator, 16 bits */
            indexed_2b(4),        /* Indexed, short or long, 2 operators, 8 bits */
            indexed_2w(4),        /* Indexed, short or long, 2 operators, 16 bits */
            indexed_3b(5),        /* Indexed, short or long, 3 operators, 8 bits */
            indexed_3e(5),        /* Indexed, short or long, 3 operators, 8 bits extended to 16 */
            indexed_3w(5);         /* Indexed, short or long, 3 operators, 16 bits */

            public final int length;

        private DASM(int length) {
            this.length = length;
        }
    }
    // @formatter:on

    @Override
    public int getLength(CodeReader code) {
        int len = 0;
        if (code.peekI8(0) == (byte) 0xFE && entries[Byte.toUnsignedInt(code.peekI8(1))].opcodeFE != null) {
            code.nextI8();
            len++;
        }

        DisasmEntry e = entries[Byte.toUnsignedInt(code.peekI8(0))];

        switch (e.mode) {
            case none:
            case nop_2:
            case rel8:
            case rel11:
            case rel16:
            case rrel8:
            case brrel8:
            case wrrel8:
            case direct_1b:
            case direct_1w:
            case direct_2b:
            case direct_2e:
            case direct_2w:
            case direct_3b:
            case direct_3e:
            case direct_3w:
            case immed_1b:
            case immed_2b:
            case immed_2e:
            case immed_or_reg_2b:
            case immed_3b:
            case immed_3e:
            case immed_1w:
            case immed_2w:
            case immed_or_reg_2w:
            case immed_3w:
            case indirect_1n:
            case indirect_1w:
            case indirect_2b:
            case indirect_2w:
            case indirect_3b:
            case indirect_3e:
            case indirect_3w:
                return len + e.mode.length;
            case indexed_1w:
            case indexed_2b:
            case indexed_2w:
            case indexed_3b:
            case indexed_3e:
            case indexed_3w:
                if ((code.peekI8(1) & 0x01) != 0) {
                    return len + e.mode.length + 1;
                } else {
                    return len + e.mode.length;
                }
            default:
                return 1;
        }
    }

    @Override
    public InstructionType getType(CodeReader code) {
        if (code.peekI8(0) == (byte) 0xFE && entries[Byte.toUnsignedInt(code.peekI8(1))].opcodeFE != null) {
            code.nextI8();
        }

        DisasmEntry e = entries[Byte.toUnsignedInt(code.peekI8(0))];
        return e.type;
    }

    private Operand getLabel(int addr) {
        String name = getName(addr);
        if (name == null) {
            return new Operand(Type.LABEL, HexFormatter.tohex(addr, 4), addr);
        } else {
            return new Operand(Type.LABEL, name, addr);
        }
    }

    public AssemblerInstruction disasm(CodeReader reader) {
        boolean prefixFE = false;
        short pc = (short) reader.getPC();
        if (reader.peekI8(0) == (byte) 0xFE && entries[Byte.toUnsignedInt(reader.peekI8(1))].opcodeFE != null) {
            prefixFE = true;
            reader.nextI8();
            pc++;
        }

        DisasmEntry e = entries[Byte.toUnsignedInt(reader.peekI8(0))];
        String mnemonic = prefixFE ? e.opcodeFE : e.opcode;

        List<Operand> operands = new ArrayList<>();

        switch (e.mode) {
            case none:
                break;

            case nop_2:
                operands.add(new Operand(Type.NUMBER, HexFormatter.tohex(Byte.toUnsignedInt(reader.peekI8(1)), 2), Byte.toUnsignedInt(reader.peekI8(1))));
                break;

            case rel8: {
                int addr = (pc + 2 + reader.peekI8(1)) & 0xFFFF;
                operands.add(getLabel(addr));
                break;
            }

            case rel11: {
                int delta = ((reader.peekI8(0) << 8) | Byte.toUnsignedInt(reader.peekI8(1))) & 0x7ff;
                if ((delta & 0x400) != 0) {
                    delta -= 0x800;
                }
                int addr = (pc + 2 + delta) & 0xFFFF;
                operands.add(getLabel(addr));
                break;
            }

            case rel16: {
                int addr = (pc + 3 + reader.peekI16(1)) & 0xFFFF;
                operands.add(getLabel(addr));
                break;
            }

            case rrel8: {
                int addr = (pc + 3 + reader.peekI8(2)) & 0xFFFF;
                operands.add(new Operand(regname8(reader.peekI8(1), true)));
                operands.add(getLabel(addr));
                break;
            }

            case brrel8: {
                int value = reader.peekI8(0) & 7;
                int addr = (pc + 3 + reader.peekI8(2)) & 0xFFFF;
                operands.add(new Operand(regname8(reader.peekI8(1), false)));
                operands.add(new Operand(Type.NUMBER, Integer.toString(value), value));
                operands.add(getLabel(addr));
                break;
            }

            case wrrel8: {
                int addr = (pc + 3 + reader.peekI8(2)) & 0xFFFF;
                operands.add(new Operand(regname16(reader.peekI8(1), true)));
                operands.add(getLabel(addr));
                break;
            }

            case direct_1b:
                operands.add(new Operand(regname8(reader.peekI8(1), true)));
                break;

            case direct_1w: {
                byte opc = reader.peekI8(0);
                operands.add(new Operand(regname16(reader.peekI8(1), opc == 0x01 || opc == (byte) 0xCC)));
                break;
            }

            case direct_2b: {
                byte opc = reader.peekI8(0);
                operands.add(new Operand(regname8(reader.peekI8(2), opc == (byte) 0xB0)));
                operands.add(new Operand(regname8(reader.peekI8(1), opc == (byte) 0xC4)));
                break;
            }

            case direct_2e: {
                byte opc = reader.peekI8(0);
                operands.add(new Operand(regname16(reader.peekI8(2), (opc & 0xEF) == 0xAC)));
                operands.add(new Operand(regname8(reader.peekI8(1), opc == 0x0F)));
                break;
            }

            case direct_2w: {
                byte opc = reader.peekI8(0);
                operands.add(new Operand(regname16(reader.peekI8(2), opc == (byte) 0xA0)));
                operands.add(new Operand(regname16(reader.peekI8(1), opc == (byte) 0xC0)));
                break;
            }

            case direct_3b:
                operands.add(new Operand(regname8(reader.peekI8(3), true)));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                operands.add(new Operand(regname8(reader.peekI8(1), false)));
                break;

            case direct_3e:
                operands.add(new Operand(regname16(reader.peekI8(3), true)));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                operands.add(new Operand(regname8(reader.peekI8(1), false)));
                break;

            case direct_3w:
                operands.add(new Operand(regname16(reader.peekI8(3), true)));
                operands.add(new Operand(regname16(reader.peekI8(2), false)));
                operands.add(new Operand(regname16(reader.peekI8(1), false)));
                break;

            case immed_1b: {
                int value = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 2), value)));
                break;
            }

            case immed_2b: {
                byte opc = reader.peekI8(0);
                int value = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(regname8(reader.peekI8(2), opc == (byte) 0xB1)));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 2), value)));
                break;
            }

            case immed_2e: {
                byte opc = reader.peekI8(0);
                int value = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(regname16(reader.peekI8(2), (opc & 0xEF) == 0xAD)));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 2), value)));
                break;
            }

            case immed_or_reg_2b: {
                int operand = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                if (operand >= 0x10) {
                    operands.add(new Operand(regname8(reader.peekI8(1), false)));
                } else {
                    operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(operand, 2), operand)));
                }
                break;
            }

            case immed_3b: {
                int value = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(regname8(reader.peekI8(3), true)));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 2), value)));
                break;
            }

            case immed_3e: {
                int value = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(regname16(reader.peekI8(3), true)));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 2), value)));
                break;
            }

            case immed_1w: {
                int value = Short.toUnsignedInt(reader.peekI16(1));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value)));
                break;
            }

            case immed_2w: {
                byte opc = reader.peekI8(0);
                int value = Short.toUnsignedInt(reader.peekI16(1));
                operands.add(new Operand(regname16(reader.peekI8(3), opc == (byte) 0xA1)));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value)));
                break;
            }

            case immed_or_reg_2w: {
                int value = Byte.toUnsignedInt(reader.peekI8(1));
                operands.add(new Operand(regname16(reader.peekI8(2), false)));
                if (value >= 0x10) {
                    operands.add(new Operand(regname8((byte) value, false)));
                } else {
                    operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 2), value)));
                }
                break;
            }

            case immed_3w: {
                int value = Short.toUnsignedInt(reader.peekI16(1));
                operands.add(new Operand(regname16(reader.peekI8(4), true)));
                operands.add(new Operand(regname16(reader.peekI8(3), false)));
                operands.add(new Operand(new Token(Type.OTHER, "#"), new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value)));
                break;
            }

            case indirect_1n:
                operands.add(new Operand(new Token(Type.OTHER, "["), regname16(reader.peekI8(1), false), new Token(Type.OTHER, "]")));
                break;

            case indirect_1w:
                operands.add(regnameIndirect(reader.peekI8(1)));
                break;

            case indirect_2b: {
                byte opc = reader.peekI8(0);
                operands.add(new Operand(regname8(reader.peekI8(2), opc == (byte) 0xB2)));
                operands.add(regnameIndirect(reader.peekI8(1)));
                break;
            }

            case indirect_2w: {
                byte opc = reader.peekI8(0);
                operands.add(new Operand(regname16(reader.peekI8(2), opc == (byte) 0xA2)));
                operands.add(regnameIndirect(reader.peekI8(1)));
                break;
            }

            case indirect_3b:
                operands.add(new Operand(regname8(reader.peekI8(3), true)));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                operands.add(regnameIndirect(reader.peekI8(1)));
                break;

            case indirect_3e:
                operands.add(new Operand(regname16(reader.peekI8(3), true)));
                operands.add(new Operand(regname8(reader.peekI8(2), false)));
                operands.add(regnameIndirect(reader.peekI8(1)));
                break;

            case indirect_3w:
                operands.add(new Operand(regname16(reader.peekI8(3), true)));
                operands.add(new Operand(regname16(reader.peekI8(2), false)));
                operands.add(regnameIndirect(reader.peekI8(1)));
                break;

            case indexed_1w: {
                int word = Byte.toUnsignedInt(reader.peekI8(1));
                if ((word & 0x01) != 0) {
                    int value = Short.toUnsignedInt(reader.peekI16(2));
                    if (word == 0x01) {
                        operands.add(getLabel(value));
                    } else {
                        operands.add(new Operand(new Token(Type.OFFSET, HexFormatter.tohex(value, 4), value), new Token(Type.OTHER, "["),
                                        regname16((byte) (reader.peekI8(1) - 1), false)));
                    }
                } else {
                    operands.add(regnameIndexed(reader.peekI8(1), reader.peekI8(2)));
                }
                break;
            }

            case indexed_2b: {
                boolean isDest = reader.peekI8(0) == (byte) 0xB3;
                if ((reader.peekI8(1) & 0x01) != 0) {
                    int value = Short.toUnsignedInt(reader.peekI16(2));
                    operands.add(new Operand(regname8(reader.peekI8(4), isDest)));
                    if (reader.peekI8(1) == 0x01) {
                        operands.add(getLabel(value));
                    } else {
                        operands.add(new Operand(new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value), new Token(Type.OTHER, "["),
                                        regname16((byte) (reader.peekI8(1) - 1), false), new Token(Type.OTHER, "]")));
                    }
                } else {
                    operands.add(new Operand(regname8(reader.peekI8(3), isDest)));
                    operands.add(regnameIndexed(reader.peekI8(1), reader.peekI8(2)));
                }
                break;
            }

            case indexed_2w: {
                byte opc = reader.peekI8(0);
                boolean isDest = opc == (byte) 0xA3 || (opc & 0xef) == 0xAF;
                if ((reader.peekI8(1) & 0x01) != 0) {
                    int value = Short.toUnsignedInt(reader.peekI16(2));
                    operands.add(new Operand(regname16(reader.peekI8(4), isDest)));
                    if (reader.peekI8(1) == 0x01) {
                        operands.add(getLabel(value));
                    } else {
                        operands.add(new Operand(new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value), new Token(Type.OTHER, "["),
                                        regname16((byte) (reader.peekI8(1) - 1), false), new Token(Type.OTHER, "]")));
                    }
                } else {
                    operands.add(new Operand(regname16(reader.peekI8(3), isDest)));
                    operands.add(regnameIndexed(reader.peekI8(1), reader.peekI8(2)));
                }
                break;
            }

            case indexed_3b:
                if ((reader.peekI8(1) & 0x01) != 0) {
                    int value = Short.toUnsignedInt(reader.peekI16(2));
                    operands.add(new Operand(regname8(reader.peekI8(5), true)));
                    operands.add(new Operand(regname8(reader.peekI8(4), false)));
                    if (reader.peekI8(1) == 0x01) {
                        operands.add(getLabel(value));
                    } else {
                        operands.add(new Operand(new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value), new Token(Type.OTHER, "["),
                                        regname16((byte) (reader.peekI8(1) - 1), false), new Token(Type.OTHER, "]")));
                    }
                } else {
                    operands.add(new Operand(regname8(reader.peekI8(4), true)));
                    operands.add(new Operand(regname8(reader.peekI8(3), false)));
                    operands.add(regnameIndexed(reader.peekI8(1), reader.peekI8(2)));
                }
                break;

            case indexed_3e:
                if ((reader.peekI8(1) & 0x01) != 0) {
                    int value = Short.toUnsignedInt(reader.peekI16(2));
                    operands.add(new Operand(regname16(reader.peekI8(5), true)));
                    operands.add(new Operand(regname8(reader.peekI8(4), false)));
                    if (reader.peekI8(1) == 0x01) {
                        operands.add(getLabel(value));
                    } else {
                        operands.add(new Operand(new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value), new Token(Type.OTHER, "["),
                                        regname16((byte) (reader.peekI8(1) - 1), false), new Token(Type.OTHER, "]")));
                    }
                } else {
                    operands.add(new Operand(regname16(reader.peekI8(4), true)));
                    operands.add(new Operand(regname8(reader.peekI8(3), false)));
                    operands.add(regnameIndexed(reader.peekI8(1), reader.peekI8(2)));
                }
                break;

            case indexed_3w:
                if ((reader.peekI8(1) & 0x01) != 0) {
                    int value = Short.toUnsignedInt(reader.peekI16(2));
                    operands.add(new Operand(regname16(reader.peekI8(5), true)));
                    operands.add(new Operand(regname16(reader.peekI8(4), false)));
                    if (reader.peekI8(1) == 0x01) {
                        operands.add(getLabel(value));
                    } else {
                        operands.add(new Operand(new Token(Type.NUMBER, HexFormatter.tohex(value, 4), value), new Token(Type.OTHER, "["),
                                        regname16((byte) (reader.peekI8(1) - 1), false), new Token(Type.OTHER, "]")));
                    }
                } else {
                    operands.add(new Operand(regname16(reader.peekI8(4), true)));
                    operands.add(new Operand(regname16(reader.peekI8(3), false)));
                    operands.add(regnameIndexed(reader.peekI8(1), reader.peekI8(2)));
                }
                break;
        }

        return new AssemblerInstruction(mnemonic, operands.toArray(new Operand[operands.size()]));
    }
}
