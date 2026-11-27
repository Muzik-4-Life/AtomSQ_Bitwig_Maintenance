/* JamesB ATOM SQ Maintenance: v1.1.10 editor mode for Bitwig.
 * Copyright (C) 2026 maintenance contributors; GPL-3.0-or-later.
 * No keyboard emulation; use the existing Bitwig Action API.
 */
package com.presonus.compat;

import com.bitwig.extension.controller.api.Action;
import com.bitwig.extension.controller.api.Application;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.HardwareButton;
import com.bitwig.extension.controller.api.MidiOut;
import com.bitwig.extensions.framework.Layer;
import com.bitwig.extension.api.util.midi.SysexBuilder;


public final class EditorFeatures {
    private EditorFeatures() {}
    private static final String[] LABELS = {
        "NOTE UP", "NOTE DN", "COPY", "NUDGE <", "NUDGE >", "DEL 2X"
    };
    // DEL 2X: two *deliberate* presses within 3 seconds. The controller API
    // does not expose a reliable selected-note-only delete operation, so this
    // invokes Bitwig's context-sensitive remove() only after explicit arming.
    // 250 ms lower bound protects against repeated hardware press events.
    private static long deleteArmedAtNs = 0L;
    private static final long DELETE_MIN_NS = 250_000_000L;
    private static final long DELETE_MAX_NS = 3_000_000_000L;
    private static final int[] SLOTS = {0, 1, 2, 11, 12, 13};
    // Bitwig manual (note event menu): exact Transpose a Semitone Up/Down names.
    // These names are matched exactly against Bitwig's current registered actions.
    // Never silently substitute a different editing operation.
    private static final String[][] ACTION_NAMES = {
        {"Transpose a Semitone Up"},
        {"Transpose a Semitone Down"},
        {},
        {"Nudge Events One Step Backward", "Nudge Events One Step Backwards"},
        {"Nudge Events One Step Forward", "Nudge Events One Step Forwards"},
        {} // DEL 2X is handled separately with a user confirmation
    };
    private static final String[][] ACTION_IDS = {
        {}, // Pitch up: exact documented Bitwig action NAME, not guessed ID.
        {},
        {}, // Pitch down: exact documented Bitwig action NAME, not guessed ID.
        {},
        {},
        {} // No direct global delete action: confirmation via Application.remove()
    };

    /** Bind only while original Edit layer is active. No binding affects other modes. */
    public static void bind(Layer layer, HardwareButton[] buttons,
                            Application app, ControllerHost host) {
        if (layer == null || buttons == null || buttons.length != 6 || app == null || host == null)
            throw new IllegalArgumentException("Editor binding inputs");
        for (int i = 0; i < buttons.length; i++) {
            final int index = i;
            layer.bindPressed(buttons[i], () -> invoke(index, app, host));
        }
    }

    public static void invoke(int index, Application app, ControllerHost host) {
        if (index < 0 || index >= LABELS.length) return;
        try {
            if (index == 5) {
                confirmedDelete(app, host);
                return;
            }
            // Any other EDITOR operation cancels a pending delete.
            deleteArmedAtNs = 0L;
            if (index == 2) { // Existing native Bitwig duplicate API; keep proven working action.
                app.duplicate();
                return;
            }
            Action action = resolve(index, app);
            if (action == null) {
                host.showPopupNotification("ATOM SQ: " + LABELS[index] + " unavailable in this Bitwig version");
                host.println("ATOM SQ Editor: no matching action for " + LABELS[index]);
            } else {
                host.println("ATOM SQ Editor " + LABELS[index] + " -> " + action.getName() + " [" + action.getId() + "]");
                action.invoke();

            }
        } catch (RuntimeException e) {
            host.println("ATOM SQ Editor " + LABELS[index] + " failed: " + e);
            host.showPopupNotification("ATOM SQ: " + LABELS[index] + " failed (see Controller Script Console)");
        }
    }

    private static void confirmedDelete(Application app, ControllerHost host) {
        long now = System.nanoTime();
        long delta = now - deleteArmedAtNs;
        if (deleteArmedAtNs != 0 && delta >= DELETE_MIN_NS && delta <= DELETE_MAX_NS) {
            deleteArmedAtNs = 0;
            // Like Bitwig's Delete key, remove() deletes the CURRENT selection.
            // It does not guarantee the selection is a note rather than a clip/device.
            app.remove();
            host.println("ATOM SQ Editor DEL 2X: Application.remove() invoked by confirmed second press");
            host.showPopupNotification("ATOM SQ: Delete command sent for current selection");
        } else if (deleteArmedAtNs != 0 && delta >= 0 && delta < DELETE_MIN_NS) {
            // Ignore bounce/retrigger; leave first press armed for a deliberate second.
        } else {
            deleteArmedAtNs = now;
            host.showPopupNotification("ATOM SQ: DELETE ARMED — press again to remove selected item");
        }
    }

    private static Action resolve(int index, Application app) {
        // Action ID first: exact matches, never fuzzy search.
        for (String id : ACTION_IDS[index]) {
            Action a = app.getAction(id);
            if (a != null) return a;
        }
        Action[] actions = app.getActions();
        if (actions == null) return null;
        for (String wanted : ACTION_NAMES[index]) {
            for (Action a : actions) {
                if (a == null) continue;
                String n = a.getName();
                if (n != null && n.trim().equalsIgnoreCase(wanted)) return a;
            }
        }
        return null;
    }

    public static void show(MidiOut out, ControllerHost host) {
        if (out == null) return;
        // Public build: no obsolete EDITOR-version diagnostic popup.
        // Use Bitwig's SAME SysEx builder as JamesB's original display methods.
        out.sendSysex("F0000106221300F7");
        out.sendSysex("F0000106221400F7");
        for (int i = 0; i < LABELS.length; i++) out.sendSysex(labelPacket(i));
        // Blank main info line 1 only; mode layout is otherwise as the original.
        out.sendSysex("F0000106221206005B5B00F7");
        out.sendSysex("F0000106221301F7");
    }

    public static byte[] labelPacket(int index) {
        if (index < 0 || index >= LABELS.length)
            throw new IllegalArgumentException("Invalid editor screen label " + index);
        return SysexBuilder.fromHex("F0 00 01 06 22 12")
                .addByte(SLOTS[index])
                .addHex("7F7F00")
                .addByte(0)
                .addString(LABELS[index], LABELS[index].length())
                .terminate();
    }
}
