package org.graalvm.vm.trcview.arch.mcs96.disasm;

import org.graalvm.vm.trcview.arch.io.InstructionType;
import org.graalvm.vm.trcview.disasm.Token;
import org.graalvm.vm.trcview.disasm.Type;
import org.graalvm.vm.trcview.net.TraceAnalyzer;

public class I8x9xDisassembler extends MCS96Disassembler {
    private static final DisasmEntry[] entries = {
                    new DisasmEntry("skip", null, DASM.immed_1b, InstructionType.OTHER),
                    new DisasmEntry("clr", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("not", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("neg", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("xch", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("dec", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("ext", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("inc", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("shr", null, DASM.immed_or_reg_2w, InstructionType.OTHER),
                    new DisasmEntry("shl", null, DASM.immed_or_reg_2w, InstructionType.OTHER),
                    new DisasmEntry("shra", null, DASM.immed_or_reg_2w, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("shrl", null, DASM.immed_or_reg_2w, InstructionType.OTHER),
                    new DisasmEntry("shll", null, DASM.immed_or_reg_2w, InstructionType.OTHER),
                    new DisasmEntry("shral", null, DASM.immed_or_reg_2w, InstructionType.OTHER),
                    new DisasmEntry("norml", null, DASM.direct_2e, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("clrb", null, DASM.direct_1b, InstructionType.OTHER),
                    new DisasmEntry("notb", null, DASM.direct_1b, InstructionType.OTHER),
                    new DisasmEntry("negb", null, DASM.direct_1b, InstructionType.OTHER),
                    new DisasmEntry("xchb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("decb", null, DASM.direct_1b, InstructionType.OTHER),
                    new DisasmEntry("extb", null, DASM.direct_1b, InstructionType.OTHER),
                    new DisasmEntry("incb", null, DASM.direct_1b, InstructionType.OTHER),
                    new DisasmEntry("shrb", null, DASM.immed_or_reg_2b, InstructionType.OTHER),
                    new DisasmEntry("shlb", null, DASM.immed_or_reg_2b, InstructionType.OTHER),
                    new DisasmEntry("shrab", null, DASM.immed_or_reg_2b, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("sjmp", null, DASM.rel11, InstructionType.JMP),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("scall", null, DASM.rel11, InstructionType.CALL),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbc", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("jbs", null, DASM.brrel8, InstructionType.JCC),
                    new DisasmEntry("and", null, DASM.direct_3w, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.immed_3w, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.indirect_3w, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.indexed_3w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.direct_3w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.immed_3w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.indirect_3w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.indexed_3w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.direct_3w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.immed_3w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.indirect_3w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.indexed_3w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.direct_3w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.immed_3w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.indirect_3w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.indexed_3w, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.direct_3b, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.immed_3b, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.indirect_3b, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.indexed_3b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.direct_3b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.immed_3b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.indirect_3b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.indexed_3b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.direct_3b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.immed_3b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.indirect_3b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.indexed_3b, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.direct_3e, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.immed_3e, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.indirect_3e, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.indexed_3e, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("and", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("add", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("sub", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("mulu", "mul", DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("andb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("addb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("subb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("mulub", "mulb", DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("or", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("or", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("or", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("or", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("xor", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("xor", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("xor", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("xor", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("cmp", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("cmp", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("cmp", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("cmp", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("divu", "div", DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("divu", "div", DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("divu", "div", DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("divu", "div", DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("orb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("orb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("orb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("orb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("xorb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("xorb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("xorb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("xorb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("cmpb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("cmpb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("cmpb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("cmpb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("divub", "divb", DASM.direct_2e, InstructionType.OTHER),
                    new DisasmEntry("divub", "divb", DASM.immed_2e, InstructionType.OTHER),
                    new DisasmEntry("divub", "divb", DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("divub", "divb", DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("ld", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("ld", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("ld", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("ld", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("addc", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("addc", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("addc", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("addc", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("subc", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("subc", null, DASM.immed_2w, InstructionType.OTHER),
                    new DisasmEntry("subc", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("subc", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("ldbze", null, DASM.direct_2e, InstructionType.OTHER),
                    new DisasmEntry("ldbze", null, DASM.immed_2e, InstructionType.OTHER),
                    new DisasmEntry("ldbze", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("ldbze", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("ldb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("ldb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("ldb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("ldb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("addcb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("addcb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("addcb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("addcb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("subcb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("subcb", null, DASM.immed_2b, InstructionType.OTHER),
                    new DisasmEntry("subcb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("subcb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("ldbse", null, DASM.direct_2e, InstructionType.OTHER),
                    new DisasmEntry("ldbse", null, DASM.immed_2e, InstructionType.OTHER),
                    new DisasmEntry("ldbse", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("ldbse", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("st", null, DASM.direct_2w, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("st", null, DASM.indirect_2w, InstructionType.OTHER),
                    new DisasmEntry("st", null, DASM.indexed_2w, InstructionType.OTHER),
                    new DisasmEntry("stb", null, DASM.direct_2b, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("stb", null, DASM.indirect_2b, InstructionType.OTHER),
                    new DisasmEntry("stb", null, DASM.indexed_2b, InstructionType.OTHER),
                    new DisasmEntry("push", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("push", null, DASM.immed_1w, InstructionType.OTHER),
                    new DisasmEntry("push", null, DASM.indirect_1w, InstructionType.OTHER),
                    new DisasmEntry("push", null, DASM.indexed_1w, InstructionType.OTHER),
                    new DisasmEntry("pop", null, DASM.direct_1w, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("pop", null, DASM.indirect_1w, InstructionType.OTHER),
                    new DisasmEntry("pop", null, DASM.indexed_1w, InstructionType.OTHER),
                    new DisasmEntry("jnst", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jnh", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jgt", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jnc", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jnvt", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jnv", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jge", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jne", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jst", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jh", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jle", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jc", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jvt", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jv", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("jlt", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("je", null, DASM.rel8, InstructionType.JCC),
                    new DisasmEntry("djnz", null, DASM.rrel8, InstructionType.JCC),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("br", null, DASM.indirect_1n, InstructionType.JMP_INDIRECT),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("ljmp", null, DASM.rel16, InstructionType.JMP),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("lcall", null, DASM.rel16, InstructionType.CALL),
                    new DisasmEntry("ret", null, DASM.none, InstructionType.RET),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("pushf", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("popf", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("trap", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("clrc", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("setc", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("di", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("ei", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("clrvt", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("nop", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("???", null, DASM.none, InstructionType.OTHER),
                    new DisasmEntry("rst", null, DASM.none, InstructionType.OTHER),
    };

    public I8x9xDisassembler() {
        super(entries);
    }

    public I8x9xDisassembler(TraceAnalyzer trc) {
        super(entries, trc);
    }

    @Override
    protected Token regname8(byte reg, boolean isDest) {
        switch (reg) {
            case 0x02:
                return new Token(Type.REGISTER, isDest ? "ad_command" : "ad_result_lo");

            case 0x03:
                return new Token(Type.REGISTER, isDest ? "hsi_mode" : "ad_result_hi");

            case 0x06:
                return new Token(Type.REGISTER, isDest ? "hso_command" : "hsi_status");

            case 0x07:
                return new Token(Type.REGISTER, "sbuf");

            case 0x0a:
                if (isDest) {
                    return new Token(Type.REGISTER, "watchdog");
                }
                break;

            case 0x0e:
                return new Token(Type.REGISTER, isDest ? "baud_rate" : "port0");

            case 0x0f:
                return new Token(Type.REGISTER, "port1");

            case 0x10:
                return new Token(Type.REGISTER, "port2");

            case 0x11:
                return new Token(Type.REGISTER, isDest ? "sp_con" : "sp_stat");

            case 0x15:
                return new Token(Type.REGISTER, isDest ? "ioc0" : "ios0");

            case 0x16:
                return new Token(Type.REGISTER, isDest ? "ioc1" : "ios1");

            case 0x17:
                if (isDest) {
                    return new Token(Type.REGISTER, "pwm_control");
                }
                break;
        }

        return super.regname8(reg, isDest);
    }

    @Override
    protected Token regname16(byte reg, boolean isDest) {
        switch (reg) {
            case 0x04:
                return new Token(Type.REGISTER, isDest ? "hso_time" : "hsi_time");

            case 0x0a:
                if (!isDest) {
                    return new Token(Type.REGISTER, "timer1");
                }
                break;

            case 0x0c:
                if (!isDest) {
                    return new Token(Type.REGISTER, "timer2");
                }
                break;
        }

        return super.regname16(reg, isDest);
    }
}
