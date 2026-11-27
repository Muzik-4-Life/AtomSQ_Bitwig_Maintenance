/*
 * ATOM SQ JamesB Maintenance 1.1.18: reliable ASCII parameter display.
 * No extra raw MIDI input callbacks, MIDI out, LED changes, or MIDI remapping.
 * EXPERIMENTAL: value-observer fallback can also react to software/automation changes.
 */
package com.presonus.compat;

import com.bitwig.extension.controller.api.*;
import java.util.Arrays;
import java.util.Objects;

public final class EncoderFeedback {
    private static final int COUNT = 8;
    private static final int WIDTH = 22;
    private static final long HOLD_NS = 1_400_000_000L;
    private static final long REFRESH_NS = 90_000_000L;
    private static volatile CursorRemoteControlsPage controls;
    private static volatile CursorDevice device;
    private static volatile int activeIndex = -1;
    private static volatile int touchedPage = -1;
    private static volatile String touchedDevice;
    private static volatile long touchedAt;
    private static volatile String lastRendered = "";
    private static volatile int renderedIndex = -1;
    private static volatile long renderedAt;
    private static int lastObservedPage = Integer.MIN_VALUE;
    private static String lastObservedDevice;
    private static final boolean[] primed = new boolean[COUNT];
    private static final double[] previousValues = new double[COUNT];

    private EncoderFeedback() {}

    /** Bitwig will invoke these value observers whenever a bound Remote Control changes. */
    public static void attach(MidiIn ignoredMidi, CursorDevice cursor, CursorRemoteControlsPage page) {
        if (cursor == null || page == null) return;
        device = cursor;
        controls = page;
        activeIndex = -1;
        synchronized (EncoderFeedback.class) {
            Arrays.fill(primed, false);
            lastObservedPage = Integer.MIN_VALUE;
            lastObservedDevice = null;
        }
        for (int i = 0; i < COUNT; i++) {
            final int slot = i;
            try {
                RemoteControl control = page.getParameter(slot);
                if (control == null) continue;
                control.name().markInterested();
                SettableRangedValue value = control.value();
                if (value == null) continue;
                value.displayedValue().markInterested();
                // Unlike the v1.1.15 raw MIDI listener, these callbacks come from
                // the same parameter model that the working knob bindings control.
                value.addValueObserver(new com.bitwig.extension.callback.DoubleValueChangedCallback() {
                    @Override public void valueChanged(double newValue) {
                        onRemoteValue(slot, newValue);
                    }
                });
            } catch (RuntimeException ignored) { /* unassigned or unavailable control */ }
        }
    }

    private static synchronized void onRemoteValue(int slot, double newValue) {
        if (slot < 0 || slot >= COUNT || !Double.isFinite(newValue)) return;
        CursorDevice d = device;
        CursorRemoteControlsPage p = controls;
        if (d == null || p == null) return;
        int pageIndex;
        String deviceName;
        try {
            if (!d.exists().getAsBoolean()) return;
            pageIndex = p.selectedPageIndex().get();
            deviceName = d.name().get();
        } catch (RuntimeException ex) { return; }

        // A new page/device sends initial value snapshots for many controls.
        // Ignore the initial snapshot of each slot, rather than misreporting it
        // as a knob turn. No timer or background polling is required.
        if (pageIndex != lastObservedPage || !Objects.equals(deviceName,lastObservedDevice)) {
            lastObservedPage = pageIndex;
            lastObservedDevice = deviceName;
            Arrays.fill(primed, false);
            activeIndex = -1;
        }
        if (!primed[slot]) {
            primed[slot] = true;
            previousValues[slot] = newValue;
            return;
        }
        if (Double.compare(newValue, previousValues[slot]) == 0) return;
        previousValues[slot] = newValue;
        activeIndex = slot;
        touchedPage = pageIndex;
        touchedDevice = deviceName;
        touchedAt = System.nanoTime();
        renderedIndex = -1;
    }

    /** Called from the original INST centre Device-line render path on Bitwig flush. */
    public static String describe(String normalDeviceAndPage, boolean instMain) {
        if (!instMain) return normalDeviceAndPage;
        int i = activeIndex;
        if (i < 0 || i >= COUNT) return normalDeviceAndPage;
        long now = System.nanoTime();
        if (now - touchedAt > HOLD_NS || now - touchedAt < 0) return normalDeviceAndPage;
        CursorRemoteControlsPage p = controls;
        CursorDevice d = device;
        if (p == null || d == null) return normalDeviceAndPage;
        try {
            if (!d.exists().getAsBoolean()) return normalDeviceAndPage;
            if (p.selectedPageIndex().get() != touchedPage) return normalDeviceAndPage;
            if (!Objects.equals(d.name().get(), touchedDevice)) return normalDeviceAndPage;
            if (i == renderedIndex && now - renderedAt < REFRESH_NS) return lastRendered;
            RemoteControl remote = p.getParameter(i);
            if (remote == null) return normalDeviceAndPage;
            String name = clean(remote.name().get());
            String value = clean(remote.value().displayedValue().get());
            if (name.isBlank()) return normalDeviceAndPage;
            String result = format(i, name, value);
            lastRendered = result;
            renderedIndex = i;
            renderedAt = now;
            return result;
        } catch (RuntimeException ex) { return normalDeviceAndPage; }
    }

    public static String format(int index, String rawName, String rawValue) {
        String prefix = "K" + (index+1) + " ";
        String name = clean(rawName), value = clean(rawValue);
        if (name.isBlank()) return prefix.stripTrailing();
        if (value.isBlank()) return prefix + shorten(name, WIDTH-prefix.length());
        value = shorten(value, Math.min(value.length(), 11));
        int nameSpace = Math.max(1,WIDTH-prefix.length()-2-value.length());
        return prefix + shorten(name,nameSpace) + ": " + value;
    }

    private static String clean(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(32);
        for (int i = 0; i < s.length() && b.length() < 48; i++) {
            char ch = s.charAt(i);
            // The ATOM SQ text protocol is ASCII-oriented. Do not silently erase
            // negative signs or units from the human-readable Bitwig values.
            // Bound the result just as before to avoid oversized display text.
            if (ch >= 32 && ch < 127) { // common path: no temporary strings
                b.append(ch);
                continue;
            }
            String ascii = switch (ch) {
                case '\u2212', '\u2010', '\u2011', '\u2013', '\u2014' -> "-";
                case '\u00b5', '\u03bc' -> "u"; // microseconds / micrometres
                case '\u00b0' -> "deg";              // temperature / angle
                case '\u00d7' -> "x";
                case '\u221e' -> "inf";
                case '\u00a0', '\u202f' -> " ";   // non-breaking spaces
                default -> " ";
            };
            b.append(ascii, 0, Math.min(ascii.length(), 48 - b.length()));
        }
        return b.toString().strip();
    }
    private static String shorten(String s,int length) {
        return length<=0?"":s.length()>length?s.substring(0,length):s;
    }
}
