// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker.test;

import me.pdiablo.poker.R;

import android.net.Uri;
import android.os.Build;
import android.view.WindowManager;
import androidx.browser.trusted.TrustedWebActivityDisplayMode;
import com.google.androidbrowserhelper.trusted.LauncherActivity;

/** Open the game in the user's browser profile. OAuth stays entirely in the browser. */
public final class PokerActivity extends LauncherActivity {
    // Let the page draw its background behind the camera cutout. The page
    // uses safe-area insets for text and buttons, including after rotation.
    @Override
    protected TrustedWebActivityDisplayMode getDisplayMode() {
        int cutout = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                ? WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES : 0;
        return new TrustedWebActivityDisplayMode.ImmersiveMode(true, cutout);
    }

    @Override
    protected Uri getLaunchingUrl() {
        // Never allow an explicit intent from another app to supply a login URL.
        return Uri.parse(getString(R.string.start_url));
    }
}
