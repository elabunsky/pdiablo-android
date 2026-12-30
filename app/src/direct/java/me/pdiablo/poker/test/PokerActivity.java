// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker.test;

import me.pdiablo.poker.R;

import android.net.Uri;
import com.google.androidbrowserhelper.trusted.LauncherActivity;

/** Open the game in the user's browser profile. OAuth stays entirely in the browser. */
public final class PokerActivity extends LauncherActivity {
    @Override
    protected Uri getLaunchingUrl() {
        // Never allow an explicit intent from another app to supply a login URL.
        return Uri.parse(getString(R.string.start_url));
    }
}
