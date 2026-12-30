// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker.test;

public final class AndroidReleaseTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) {
        String app = AndroidRelease.APP;
        long hour = 3600000L, now = 100 * hour;
        AndroidRelease release = AndroidRelease.parse(app, "5", "0.3.2");
        check(release.download().equals("https://pdiablo.me/downloads/pDiablo-0.3.2.apk"));
        check(!release.shouldOffer(5, 0, 0, now));
        check(!release.shouldOffer(6, 0, 0, now));
        check(release.shouldOffer(4, 0, 0, now));
        check(!release.shouldOffer(4, 5, now, now + 24 * hour - 1));
        check(release.shouldOffer(4, 5, now, now + 24 * hour));
        check(release.shouldOffer(4, 5, now, now - 1));
        check(release.shouldOffer(3, 4, now, now + 1));
        check(!AndroidRelease.fresh(0, now));
        check(!AndroidRelease.fresh(now + hour, now));
        check(AndroidRelease.fresh(now, now + 6 * hour - 1));
        check(!AndroidRelease.fresh(now, now + 6 * hour));
        check(AndroidRelease.parse("me.pdiablo.poker", "5", "0.3.2") == null);
        for (String code : new String[]{null, "", "-1", "0", "9999999999", "1.5", "+5"}) {
            check(AndroidRelease.parse(app, code, "0.3.2") == null);
        }
        for (String name : new String[]{null, "", "../x", "0.3", "1.2.3?x", "https://example.org/"}) {
            check(AndroidRelease.parse(app, "5", name) == null);
        }
        System.out.println("Release validation, version checks, cache and snooze passed");
    }
}
