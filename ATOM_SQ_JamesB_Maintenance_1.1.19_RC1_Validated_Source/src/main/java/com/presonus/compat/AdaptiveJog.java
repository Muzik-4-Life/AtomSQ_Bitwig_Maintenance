/* GPL-3.0-or-later. Maintenance addition to JamesB-VS AtomSQ extension.
 * Creates a single Arranger zoom observer at init, never in a MIDI callback.
 * Physical CC29 sensitivity remains the working v1.1.3 value.
 */
package com.presonus.compat;

import com.bitwig.extension.controller.api.Arranger;
import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.DoubleValue;
import com.bitwig.extension.controller.api.ScrollbarModel;
import com.bitwig.extension.controller.api.SettableBeatTimeValue;
import com.bitwig.extension.controller.api.Transport;
import java.util.IdentityHashMap;
import java.util.Map;

public final class AdaptiveJog {
    private static final Map<Transport, DoubleValue> zoomByTransport = new IdentityHashMap<>();
    private AdaptiveJog() {}

    /** Called once AFTER the original extension initializes its transport and controls. */
    public static void attach(Transport transport, ControllerHost host) {
        if (transport == null || host == null) return;
        try {
            Arranger arranger = host.createArranger();
            ScrollbarModel scrollbar = arranger.getHorizontalScrollbarModel();
            DoubleValue zoom = scrollbar.getContentPerPixel();
            zoom.markInterested();
            zoomByTransport.put(transport, zoom);
        } catch (RuntimeException ex) {
            // Do not disrupt controller startup; original one-bar jog remains usable.
            host.println("ATOM SQ: zoom-aware jog unavailable; using one-bar fallback: " + ex);
        }
    }

    public static void detach(Transport transport) {
        zoomByTransport.remove(transport);
    }

    public static double beatStepForZoom(double beatsPerPixel) {
        // Approximate API units (timeline content units/pixel). Hardware calibration
        // is required: these are intentionally explicit, easily changed thresholds.
        if (!Double.isFinite(beatsPerPixel) || beatsPerPixel <= 0) return 4.0;
        if (beatsPerPixel >= 0.125) return 16.0; // 4 bars in 4/4
        if (beatsPerPixel >= 0.030) return 4.0;  // 1 bar
        if (beatsPerPixel >= 0.0075) return 1.0; // 1 beat
        return 0.25;                             // 1/16 note
    }

    public static double nextPosition(double current, double direction, double grid) {
        if (!Double.isFinite(direction) || direction == 0) return Double.isFinite(current) ? Math.max(0, current) : 0;
        if (!Double.isFinite(current) || current <= 0) current = 0;
        if (!Double.isFinite(grid) || grid <= 0) grid = 4.0;
        // A step from an exact grid line should move forward or backward once.
        double units = current / grid;
        double destination = direction > 0
            ? (Math.floor(units + 1e-10) + 1.0) * grid
            : (Math.ceil(units - 1e-10) - 1.0) * grid;
        return Math.max(0, destination);
    }

    public static void step(Transport transport, double direction) {
        if (transport == null || !Double.isFinite(direction) || direction == 0) return;
        DoubleValue zoom = zoomByTransport.get(transport);
        double grid = 4.0;
        if (zoom != null) {
            try { grid = beatStepForZoom(zoom.get()); }
            catch (RuntimeException ignored) { /* preserve original 1-bar fallback */ }
        }
        SettableBeatTimeValue position = transport.playStartPosition();
        position.set(nextPosition(position.get(), direction, grid));
    }
}
