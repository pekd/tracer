package org.graalvm.vm.trcview.arch.mcs96.io;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

import org.graalvm.vm.posix.api.mem.Mman;
import org.graalvm.vm.trcview.arch.io.ArchTraceReader;
import org.graalvm.vm.trcview.arch.io.Event;
import org.graalvm.vm.trcview.arch.io.MemoryDumpEvent;
import org.graalvm.vm.trcview.arch.io.MemoryEventI16;
import org.graalvm.vm.trcview.arch.io.MemoryEventI8;
import org.graalvm.vm.trcview.arch.io.MmapEvent;
import org.graalvm.vm.util.HexFormatter;
import org.graalvm.vm.util.io.LEInputStream;
import org.graalvm.vm.util.io.WordInputStream;
import org.graalvm.vm.util.log.Trace;

public class MCS96TraceReader extends ArchTraceReader {
    private static final Logger log = Trace.create(MCS96TraceReader.class);

    private static final int TYPE_MAP = 0;
    private static final int TYPE_DUMP = 1;
    private static final int TYPE_STEP = 2;
    private static final int TYPE_READ_I8 = 3;
    private static final int TYPE_READ_I16 = 4;
    private static final int TYPE_WRITE_I8 = 5;
    private static final int TYPE_WRITE_I16 = 6;

    private static final int STEP_LIMIT = 2_000;

    private final WordInputStream in;

    private long step = 0;
    private MCS96CpuState last = new MCS96ZeroCpuState(0);

    public MCS96TraceReader(InputStream in) {
        this.in = new LEInputStream(in);
    }

    @Override
    public Event read() throws IOException {
        int type;
        try {
            type = in.read8bit();
        } catch (EOFException e) {
            return null;
        }

        switch (type) {
            case TYPE_MAP: {
                int namelen = in.read8bit();
                long address = Integer.toUnsignedLong(in.read32bit());
                long length = Integer.toUnsignedLong(in.read32bit());
                byte[] rawName = new byte[namelen];
                in.read(rawName);
                String name = new String(rawName, StandardCharsets.UTF_8);
                return new MmapEvent(0, address, length, Mman.PROT_READ | Mman.PROT_WRITE | Mman.PROT_EXEC, Mman.MAP_FIXED | Mman.MAP_PRIVATE | Mman.MAP_ANONYMOUS, -1, 0, name, address, null);
            }
            case TYPE_DUMP: {
                long address = Integer.toUnsignedLong(in.read32bit());
                long length = Integer.toUnsignedLong(in.read32bit());
                if (length == 0) {
                    // skip this dump event, return the next one
                    log.warning("Suspicious DUMP event of length 0 encountered for address 0x" + HexFormatter.tohex(address, 4));
                    return read();
                }
                byte[] data = new byte[(int) length];
                in.read(data);
                return new MemoryDumpEvent(0, address, data);
            }
            case TYPE_STEP: {
                int bitfield = in.read8bit();
                int changes = Integer.bitCount(bitfield);
                MCS96CpuState state;
                if (changes == 0) {
                    state = new MCS96TinyDeltaCpuState(step++, in, last);
                } else if (changes == 1) {
                    state = new MCS96SmallDeltaCpuState(step++, in, bitfield, last);
                } else {
                    state = new MCS96DeltaCpuState(step++, in, bitfield, last);
                }
                if ((step % STEP_LIMIT) == 0) {
                    state = new MCS96FullCpuState(state);
                }
                last = state;
                return state;
            }
            case TYPE_READ_I8: {
                byte value = (byte) in.read8bit();
                long address = Short.toUnsignedLong(in.read16bit());
                return new MemoryEventI8(false, 0, address, false, value);
            }
            case TYPE_READ_I16: {
                short value = in.read16bit();
                long address = Short.toUnsignedLong(in.read16bit());
                return new MemoryEventI16(false, 0, address, false, value);
            }
            case TYPE_WRITE_I8: {
                byte value = (byte) in.read8bit();
                long address = Short.toUnsignedLong(in.read16bit());
                return new MemoryEventI8(false, 0, address, true, value);
            }
            case TYPE_WRITE_I16: {
                short value = in.read16bit();
                long address = Short.toUnsignedLong(in.read16bit());
                return new MemoryEventI16(false, 0, address, true, value);
            }
        }

        throw new IOException("unknown record: " + type + " [position " + tell() + "]");
    }

    @Override
    public long tell() {
        return in.tell();
    }
}
