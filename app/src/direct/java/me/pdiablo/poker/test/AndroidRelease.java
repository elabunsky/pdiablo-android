// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker.test;

final class AndroidRelease {
    static final String APP = "me.pdiablo.poker.test";
    static final String FEED = "https://pdiablo.me/android/release.json";
    private static final long HOUR = 60 * 60 * 1000L;
    final int code;
    final String name;

    private AndroidRelease(int code, String name) {
        this.code = code;
        this.name = name;
    }

    static AndroidRelease parse(String app, String code, String name) {
        if (!APP.equals(app) || code == null || !code.matches("[1-9][0-9]{0,8}")
                || name == null || !name.matches("[0-9]{1,5}(\\.[0-9]{1,5}){2}")) return null;
        return new AndroidRelease(Integer.parseInt(code), name);
    }

    // Treat backwards clock changes as an expired interval.
    static boolean fresh(long checked, long now) {
        return checked > 0 && now >= checked && now - checked < 6 * HOUR;
    }

    boolean shouldOffer(long installed, int laterCode, long laterTime, long now) {
        return code > installed && !(laterCode == code && snoozed(laterTime, now));
    }

    private static boolean snoozed(long laterTime, long now) {
        return laterTime > 0 && now >= laterTime && now - laterTime < 24 * HOUR;
    }

    String fragment(int laterCode, long laterTime, long now) {
        String version = "apk=" + code + "&version=" + name;
        if (laterCode <= code || !snoozed(laterTime, now)) return version;
        return version + "&later=" + laterCode + "&until=" + (laterTime + 24 * HOUR);
    }

    String download() {
        // Never follow a download URL supplied by feed data or a caller's intent.
        return "https://pdiablo.me/downloads/pDiablo-" + name + ".apk";
    }
}
