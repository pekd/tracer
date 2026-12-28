package org.graalvm.vm.trcview.arch;

import static org.graalvm.vm.trcview.disasm.Type.OTHER;

import java.util.logging.Logger;

import org.graalvm.vm.posix.elf.Symbol;
import org.graalvm.vm.trcview.analysis.ComputedSymbol;
import org.graalvm.vm.trcview.analysis.type.DataType;
import org.graalvm.vm.trcview.analysis.type.Field;
import org.graalvm.vm.trcview.analysis.type.Struct;
import org.graalvm.vm.trcview.analysis.type.Type;
import org.graalvm.vm.trcview.arch.io.InstructionType;
import org.graalvm.vm.trcview.arch.io.StepFormat;
import org.graalvm.vm.trcview.data.Variable;
import org.graalvm.vm.trcview.disasm.AssemblerInstruction;
import org.graalvm.vm.trcview.disasm.Operand;
import org.graalvm.vm.trcview.disasm.Token;
import org.graalvm.vm.trcview.net.TraceAnalyzer;
import org.graalvm.vm.util.log.Levels;
import org.graalvm.vm.util.log.Trace;

public abstract class Disassembler {
    private static final Logger log = Trace.create(Disassembler.class);

    protected final TraceAnalyzer trc;

    protected Disassembler() {
        this.trc = null;
    }

    protected Disassembler(TraceAnalyzer trc) {
        this.trc = trc;
    }

    public TraceAnalyzer getTraceAnalyzer() {
        return trc;
    }

    public abstract String[] getDisassembly(CodeReader code);

    public AssemblerInstruction disassemble(CodeReader code) {
        String[] parts = getDisassembly(code);
        if (parts.length == 1) {
            return new AssemblerInstruction(parts[0]);
        } else {
            Operand[] operands = new Operand[parts.length - 1];
            for (int i = 0; i < operands.length; i++) {
                Token token = new Token(OTHER, parts[i + 1]);
                operands[i] = new Operand(token);
            }
            return new AssemblerInstruction(parts[0], operands);
        }
    }

    protected static String[] getDisassembly(AssemblerInstruction asm) {
        Operand[] operands = asm.getOperands();
        String[] result = new String[operands.length + 1];
        result[0] = asm.getMnemonic();
        for (int i = 0; i < operands.length; i++) {
            result[i + 1] = operands[i].toString();
        }
        return result;
    }

    public abstract int getLength(CodeReader code);

    public abstract InstructionType getType(CodeReader code);

    public BranchTarget getBranchTarget(@SuppressWarnings("unused") CodeReader code) {
        return null;
    }

    private static String decode(TraceAnalyzer trc, Type type, long off, StepFormat fmt) {
        long offset = off;
        String prefix = "";

        if (type.getElements() > 1) {
            long idx = off / type.getElementSize();
            offset = off % type.getElementSize();
            prefix = "[" + idx + "]";
        }

        if (type.getType() == DataType.STRUCT) {
            Struct struct = type.getStruct();
            if (struct == null) {
                log.log(Levels.ERROR, "Type is " + type.getType() + " but struct is " + struct);
                // this is an error, fall back to basic field+offset
                if (offset != 0) {
                    return prefix + "+" + fmt.formatOffset(offset);
                } else {
                    return prefix;
                }
            }
            for (Field field : struct.getFields()) {
                if (field.getOffset() <= offset && field.end() > offset) {
                    // found it
                    return prefix + "." + field.getName() + decode(trc, field.getType(), offset - field.getOffset(), fmt);
                }
            }
            log.log(Levels.ERROR, "Field not found at offset " + offset + " in struct " + struct);
            // this is an error, fall back to basic field+offset
            if (offset != 0) {
                return prefix + "+" + fmt.formatOffset(offset);
            } else {
                return prefix;
            }
        } else {
            if (offset != 0) {
                return prefix + "+" + fmt.formatOffset(offset);
            } else {
                return prefix;
            }
        }
    }

    public String getName(long addr) {
        if (trc != null) {
            if (!trc.isSymbolize()) {
                return null;
            }
            ComputedSymbol csym = trc.getComputedSymbol(addr);
            if (csym != null && csym.name != null) {
                return csym.name;
            } else {
                Symbol sym = trc.getSymbol(addr);
                if (sym != null && sym.getName() != null && sym.getValue() == addr) {
                    return sym.getName();
                } else {
                    Variable v = trc.getTypedMemory().get(addr);
                    if (v != null) {
                        StepFormat fmt = trc.getArchitecture().getFormat();
                        String name = v.getName(fmt);
                        Type type = v.getType();
                        long offset = addr - v.getAddress();
                        if (type.getElements() > 1) {
                            // is an array
                            long idx = offset / type.getElementSize();
                            long off = offset % type.getElementSize();
                            if (type.getType() == DataType.STRUCT) {
                                return name + "[" + idx + "]" + decode(trc, type.getElementType(), off, fmt);
                            } else if (off != 0) {
                                return name + "[" + idx + "]" + fmt.formatOffset(off);
                            } else if (idx != 0) {
                                return name + "[" + idx + "]";
                            } else {
                                return name;
                            }
                        } else {
                            if (type.getType() == DataType.STRUCT) {
                                return name + decode(trc, type, offset, fmt);
                            } else if (offset != 0) {
                                return v.getName() + fmt.formatOffset(offset);
                            } else {
                                return v.getName(fmt);
                            }
                        }
                    } else {
                        return null;
                    }
                }
            }
        } else {
            return null;
        }
    }

    public String getLocation(long addr) {
        if (trc != null) {
            if (!trc.isSymbolize()) {
                return null;
            }
            ComputedSymbol csym = trc.getComputedSymbol(addr);
            if (csym != null && csym.name != null) {
                return csym.name;
            } else {
                Symbol sym = trc.getSymbol(addr);
                if (sym != null && sym.getName() != null && sym.getValue() == addr) {
                    return sym.getName();
                } else {
                    return null;
                }
            }
        } else {
            return null;
        }
    }
}
