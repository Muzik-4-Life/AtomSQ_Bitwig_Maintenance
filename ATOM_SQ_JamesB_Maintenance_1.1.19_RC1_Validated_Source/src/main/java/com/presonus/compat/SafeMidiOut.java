/* JamesB ATOM SQ Maintenance: straightforward output path, GPL-3.0-or-later.
 * v1.1.6 removes maintenance-added start-up pacing (2s/14ms delay). It was
 * not present in JamesB's original and appears consistent with LED flicker.
 * No incoming MIDI, native-mode sequencing or LED states are changed here.
 * Stable LCD text is still de-duplicated, with cache invalidation on mode reset.
 */
package com.presonus.compat;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.MidiOut;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public final class SafeMidiOut implements MidiOut {
    private final MidiOut physical;
    private final ControllerHost host;
    private final Map<Integer, byte[]> lastScreen = new HashMap<>();
    private boolean closed;

    private SafeMidiOut(MidiOut physical, ControllerHost host) {
        this.physical = physical;
        this.host = host;
    }

    public static MidiOut wrap(MidiOut physical, ControllerHost host) {
        return physical == null || host == null ? physical : new SafeMidiOut(physical, host);
    }

    public static void beginShutdown(MidiOut out) {
        if (out instanceof SafeMidiOut gate) {
            gate.closed = true;
            gate.lastScreen.clear();
        }
    }

    private static int screenSlot(byte[] data) {
        if (data == null || data.length < 9) return -1;
        final int[] prefix = {0xF0, 0x00, 0x01, 0x06, 0x22, 0x12};
        for (int i = 0; i < prefix.length; i++)
            if ((data[i] & 255) != prefix[i]) return -1;
        return data[6] & 255;
    }

    private static boolean screenReset(byte[] data) {
        return data != null && data.length >= 7
            && (data[0] & 255) == 0xF0 && (data[1] & 255) == 0x00
            && (data[2] & 255) == 0x01 && (data[3] & 255) == 0x06
            && (data[4] & 255) == 0x22
            && ((data[5] & 255) == 0x13 || (data[5] & 255) == 0x14);
    }

    private static boolean screenReset(String hex) {
        if (hex == null) return false;
        String normalized = hex.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
        return normalized.startsWith("F00001062213") || normalized.startsWith("F00001062214");
    }

    @Override public void sendMidi(int status, int data1, int data2) {
        // Always allow the original controller's native-mode shutdown command.
        if (closed && !(status == 0x8F && data1 == 0 && data2 == 0)) return;
        physical.sendMidi(status, data1, data2);
    }

    @Override public void sendSysex(String data) {
        if (closed) return;
        if (screenReset(data)) lastScreen.clear();
        physical.sendSysex(data);
    }

    private void textOrRaw(byte[] data, boolean bytesVariant) {
        if (data == null || closed) return;
        byte[] copy = data.clone();
        if (screenReset(copy)) lastScreen.clear();
        int slot = screenSlot(copy);
        if (slot >= 0 && Arrays.equals(lastScreen.get(slot), copy)) return;
        if (bytesVariant) physical.sendSysexBytes(copy);
        else physical.sendSysex(copy);
        if (slot >= 0) lastScreen.put(slot, copy);
    }

    @Override public void sendSysex(byte[] data) { textOrRaw(data, false); }
    @Override public void sendSysexBytes(byte[] data) { textOrRaw(data, true); }
    @Override public void setShouldSendMidiBeatClock(boolean flag) {
        physical.setShouldSendMidiBeatClock(flag);
    }
}
