/*
 * ATOM SQ JamesB Maintenance v1.1.14: show selected Bitwig Remote Controls
 * page alongside selected device on INST main page. No extra MIDI writes.
 * GPL-3.0-or-later maintenance modification, 2026.
 */
package com.presonus.compat;

import com.bitwig.extension.controller.api.CursorRemoteControlsPage;

public final class RemotePageDisplay {
    private static volatile CursorRemoteControlsPage activePage;
    private static final int MAX_DEVICE_FIELD = 22;

    private RemotePageDisplay() {}

    public static void bind(CursorRemoteControlsPage page) {
        if (page != null) activePage = page;
    }

    /** In other modes, keep JamesB's original device name byte-for-byte. */
    public static String describe(String deviceName, boolean instMainPage) {
        if (!instMainPage || activePage == null) return deviceName;
        String pageName;
        try {
            CursorRemoteControlsPage page = activePage;
            int index = page.selectedPageIndex().get();
            String[] names = page.pageNames().get();
            pageName = names != null && index >= 0 && index < names.length ? names[index] : null;
        } catch (RuntimeException ex) {
            return deviceName;
        }
        if (pageName == null || pageName.isBlank()) return deviceName;
        String dev = clean(deviceName);
        String pg = clean(pageName);
        // Preserve both identities in the fixed-width ATOM SQ centre text area.
        if (dev.isEmpty()) return shorten("RC: " + pg, MAX_DEVICE_FIELD);
        int dmax = Math.min(10, Math.max(5, MAX_DEVICE_FIELD - 3 - Math.min(12, pg.length())));
        dev = shorten(dev, dmax);
        pg = shorten(pg, MAX_DEVICE_FIELD - dev.length() - 3);
        return dev + " / " + pg;
    }

    private static String clean(String s) {
        if (s == null) return "";
        StringBuilder b = new StringBuilder(Math.min(s.length(), 32));
        for (int i = 0; i < s.length() && b.length() < 32; i++) {
            char ch = s.charAt(i);
            b.append(ch >= 32 && ch < 127 ? ch : ' ');
        }
        return b.toString().strip();
    }
    private static String shorten(String s, int max) {
        if (max <= 0) return "";
        return s.length() <= max ? s : s.substring(0, max);
    }
}
