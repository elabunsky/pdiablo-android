// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker.test;

import android.content.SharedPreferences;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;

import javax.net.ssl.HttpsURLConnection;

final class ReleaseFeed {
    private final SharedPreferences preferences;

    ReleaseFeed(SharedPreferences preferences) {
        this.preferences = preferences;
    }

    AndroidRelease cached() {
        if (!AndroidRelease.fresh(preferences.getLong("checked", 0), System.currentTimeMillis())) return null;
        return AndroidRelease.parse(AndroidRelease.APP, preferences.getString("code", ""),
                preferences.getString("name", ""));
    }

    boolean shouldOffer(AndroidRelease release, long installed) {
        return release != null && release.shouldOffer(installed, preferences.getInt("laterCode", 0),
                preferences.getLong("laterTime", 0), System.currentTimeMillis());
    }

    String launchFragment(AndroidRelease installed) {
        return installed.fragment(preferences.getInt("laterCode", 0),
                preferences.getLong("laterTime", 0), System.currentTimeMillis());
    }

    void later(AndroidRelease release) {
        preferences.edit().putInt("laterCode", release.code)
                .putLong("laterTime", System.currentTimeMillis()).apply();
    }

    AndroidRelease fetch() {
        HttpsURLConnection connection = null;
        try {
            connection = (HttpsURLConnection) new URL(AndroidRelease.FEED).openConnection();
            connection.setInstanceFollowRedirects(false);
            connection.setUseCaches(false);
            connection.setConnectTimeout(3500);
            connection.setReadTimeout(3500);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Cache-Control", "no-cache");
            if (connection.getResponseCode() != 200) return null;
            ByteArrayOutputStream body = new ByteArrayOutputStream();
            try (InputStream input = connection.getInputStream()) {
                byte[] buffer = new byte[512];
                int n;
                while ((n = input.read(buffer)) != -1) {
                    if (body.size() + n > 2048) return null;
                    body.write(buffer, 0, n);
                }
            }
            JSONObject json = new JSONObject(body.toString("UTF-8"));
            AndroidRelease release = AndroidRelease.parse(json.optString("applicationId"),
                    json.optString("versionCode"), json.optString("versionName"));
            if (release != null) {
                preferences.edit().putString("code", Integer.toString(release.code))
                        .putString("name", release.name).putLong("checked", System.currentTimeMillis()).apply();
            }
            return release;
        } catch (IOException | JSONException | SecurityException ignored) {
            // Updates are optional. The normal browser launch handles connection problems.
            return null;
        } finally {
            if (connection != null) connection.disconnect();
        }
    }
}
