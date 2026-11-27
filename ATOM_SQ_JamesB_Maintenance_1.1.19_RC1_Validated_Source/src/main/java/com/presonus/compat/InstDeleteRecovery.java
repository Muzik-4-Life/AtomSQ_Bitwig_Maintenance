/* JamesB ATOM SQ Maintenance v1.1.12: reselect surviving track device after INST delete.
 * Preserves 1.1.11's no-focus-jump deletion. Uses only Bitwig's Controller API.
 * GPL-3.0-or-later; maintenance modification 2026.
 */
package com.presonus.compat;

import com.presonus.AtomSQExtension;
import com.presonus.handler.DisplayMode;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorDevice;
import com.bitwig.extension.controller.api.CursorTrack;
import java.util.function.BooleanSupplier;

public final class InstDeleteRecovery {
    private static final long DELETE_SETTLE_MS = 150L;
    private static final long SELECT_SETTLE_MS = 125L;

    private InstDeleteRecovery() {}

    /** Called by the existing INST page-2 Delete binding; never changes panel focus. */
    public static void onDeletePressed(AtomSQExtension extension, DisplayMode display) {
        if (extension == null || display == null) return;
        CursorDevice device = extension.mCursorDevice;
        ControllerHost host = extension.mHost;
        if (device == null || host == null) return;

        BooleanSupplier stillInInst = () -> isActive(extension.mInstLayer)
            || isActive(extension.mInst2Layer) || isActive(extension.mInstEmptyLayer);
        Runnable refresh = () -> {
            if (!stillInInst.getAsBoolean()) return;
            try {
                // Built-in JamesB logic handles INST <-> empty-device transitions.
                extension.flush();
                if (isActive(extension.mInst2Layer) && device.exists().getAsBoolean()) {
                    display.Inst2Mode();
                }
            } catch (RuntimeException ex) {
                host.println("ATOM SQ INST: display recovery failed: " + ex);
            }
        };

        delete(device, host, () -> recoverSelection(
            device, extension.mCursorTrack, host, stillInInst, refresh));
    }

    private static boolean isActive(com.bitwig.extensions.framework.Layer layer) {
        return layer != null && layer.isActive();
    }

    /**
     * Called once after Bitwig settles deletion. Only reselect when no cursor device exists.
     * Re-selects the FIRST surviving device in the current track, not an arbitrary device
     * elsewhere. Bitwig may not immediately publish the new cursor, so refresh once later.
     * There is intentionally no retry loop or background polling.
     */
    static void recoverSelection(CursorDevice device, CursorTrack track, ControllerHost host,
                                 BooleanSupplier stillInInst, Runnable refresh) {
        if (!stillInInst.getAsBoolean()) return;
        try {
            if (!device.exists().getAsBoolean() && track != null) {
                device.selectFirstInChannel(track);
                host.scheduleTask(() -> {
                    if (stillInInst.getAsBoolean()) refresh.run();
                }, SELECT_SETTLE_MS);
            } else {
                refresh.run();
            }
        } catch (RuntimeException ex) {
            host.println("ATOM SQ INST: device re-selection failed: " + ex);
            // If selection fails, leave JamesB's functioning Add a Device screen alone.
        }
    }

    static void delete(CursorDevice device, ControllerHost host, Runnable recover) {
        try {
            if (!device.exists().getAsBoolean()) {
                host.showPopupNotification("ATOM SQ: no device selected for Delete");
                return;
            }
            device.deleteObject();
            host.scheduleTask(recover, DELETE_SETTLE_MS);
        } catch (RuntimeException ex) {
            host.println("ATOM SQ INST Delete: " + ex);
            host.showPopupNotification("ATOM SQ: instrument Delete failed; see console");
        }
    }
}
