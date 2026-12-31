// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker.test;

import me.pdiablo.poker.R;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;
import android.os.Build;
import android.view.WindowManager;
import androidx.browser.trusted.TrustedWebActivityDisplayMode;
import com.google.androidbrowserhelper.trusted.LauncherActivity;

/** Open the game in the user's browser profile. OAuth stays entirely in the browser. */
public final class PokerActivity extends LauncherActivity {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable deadline = () -> decide(null);
    private ReleaseFeed feed;
    private AndroidRelease installed;
    private boolean decided, pendingLaunch, foreground;

    @Override protected boolean shouldLaunchImmediately() {
        return false;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (isFinishing()) return;
        feed = new ReleaseFeed(getSharedPreferences("direct_updates", MODE_PRIVATE));
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? info.getLongVersionCode() : info.versionCode;
            installed = AndroidRelease.parse(getPackageName(), Long.toString(code), info.versionName);
        } catch (PackageManager.NameNotFoundException ignored) {
            // A failed version lookup should never prevent access to the game.
        }
        // Even a recently checked "up to date" result may predate a new release.
        setContentView(R.layout.check_release);
        main.postDelayed(deadline, 1500);
        new Thread(() -> {
            AndroidRelease latest = feed.fetch();
            // A late response may populate the cache, but it never interrupts a game.
            main.post(() -> decide(latest));
        }, "pdiablo-release").start();
    }

    private void decide(AndroidRelease latest) {
        if (decided || isFinishing() || isDestroyed()) return;
        decided = true;
        main.removeCallbacks(deadline);
        if (latest == null) latest = feed.cached();
        if (installed != null && feed.shouldOffer(latest, installed.code)) {
            showOffer(installed.name, latest);
            return;
        }
        enterGame();
    }

    private void showOffer(String installed, AndroidRelease latest) {
        setContentView(R.layout.new_release);
        TextView versions = findViewById(R.id.versions);
        versions.setText(getString(R.string.update_versions, installed, latest.name));
        findViewById(R.id.later).setOnClickListener(v -> {
            feed.later(latest);
            v.setEnabled(false);
            enterGame();
        });
        findViewById(R.id.download).setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(latest.download()))
                        .addCategory(Intent.CATEGORY_BROWSABLE));
                // Starting a download neither installs the APK nor snoozes the offer.
                finish();
            } catch (ActivityNotFoundException | SecurityException ignored) {
                Toast.makeText(this, R.string.no_browser, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void enterGame() {
        pendingLaunch = !foreground;
        if (foreground && !isFinishing()) launchTwa();
    }

    @Override protected void onResume() {
        super.onResume();
        foreground = true;
        if (pendingLaunch) enterGame();
    }

    @Override protected void onPause() {
        foreground = false;
        super.onPause();
    }

    @Override protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    // Keep immersive mode, but ask the browser to avoid the physical cutout.
    // The website also handles insets for edge-to-edge browser implementations.
    @Override
    protected TrustedWebActivityDisplayMode getDisplayMode() {
        int cutout = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER : 0;
        return new TrustedWebActivityDisplayMode.ImmersiveMode(true, cutout);
    }

    @Override
    protected Uri getLaunchingUrl() {
        // Never allow an explicit intent from another app to supply a login URL.
        Uri start = Uri.parse(getString(R.string.start_url));
        if (installed == null) return start;
        // The fragment stays in this browser tab and is not sent to the server.
        return start.buildUpon().encodedFragment(feed.launchFragment(installed)).build();
    }
}
