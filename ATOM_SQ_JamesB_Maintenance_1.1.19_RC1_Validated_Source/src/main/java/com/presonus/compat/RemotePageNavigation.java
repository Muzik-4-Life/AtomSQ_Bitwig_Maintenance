/*
 * ATOM SQ JamesB Maintenance v1.1.14: SHIFT + INST main-page buttons 5/6
 * switch device Remote Controls pages. Original unshifted device movement remains.
 * GPL-3.0-or-later, 2026 maintenance modification.
 */
package com.presonus.compat;

import com.bitwig.extension.controller.api.ControllerHost;
import com.bitwig.extension.controller.api.CursorRemoteControlsPage;
import com.bitwig.extension.controller.api.CursorDevice;

public final class RemotePageNavigation {
    private static final long DISPLAY_SETTLE_MS = 80;
    private RemotePageNavigation() { }

    /** forward=false means previous remote-control page; forward=true means next page. */
    public static void changePage(ControllerHost host, CursorDevice device, CursorRemoteControlsPage page, boolean forward) {
        if (host == null || device == null || page == null) return;
        try {
            if (!device.exists().getAsBoolean()) {
                host.showPopupNotification("ATOM SQ: no remote controls available");
                return;
            }
            RemotePageDisplay.bind(page);
            if (forward) page.selectNextPage(true);
            else page.selectPreviousPage(true);
            // The selected-page observable may update on Bitwig's next controller cycle.
            host.scheduleTask(() -> showPageName(host, device, page), DISPLAY_SETTLE_MS);
        } catch (RuntimeException ex) {
            host.println("ATOM SQ: Remote Control page navigation: " + ex);
            host.showPopupNotification("ATOM SQ: page change failed");
        }
    }

    static void showPageName(ControllerHost host, CursorDevice device, CursorRemoteControlsPage page) {
        try {
            if (!device.exists().getAsBoolean()) return;
            int pageIndex = page.selectedPageIndex().get();
            String[] names = page.pageNames().get();
            String name = (names != null && pageIndex >= 0 && pageIndex < names.length)
                ? names[pageIndex] : null;
            if (name == null || name.isBlank()) name = "Page " + (pageIndex + 1);
            // Short, transient DAW popup; no extra MIDI display updates or polling.
            host.showPopupNotification("ATOM SQ RC: " + name);
        } catch (RuntimeException ex) {
            host.println("ATOM SQ: RC page feedback unavailable: " + ex);
        }
    }
}
