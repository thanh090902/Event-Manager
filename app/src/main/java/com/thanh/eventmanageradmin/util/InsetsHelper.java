package com.thanh.eventmanageradmin.util;

import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Keeps screen content clear of the status bar, action bar and navigation bar.
 * Apps targeting Android 15+ are drawn edge-to-edge, so without this the content
 * starts at the very top of the screen, hidden behind the action bar.
 */
public final class InsetsHelper {

    private InsetsHelper() {
    }

    /**
     * Adds the system bar insets to the view's padding. AppCompat already includes the
     * action bar height in the top inset it passes to the content view.
     * The keyboard (IME) inset is included at the bottom so forms can scroll above it.
     *
     * @param view the root view of the activity layout
     */
    public static void applySystemBarInsets(View view) {
        final int left = view.getPaddingLeft();
        final int top = view.getPaddingTop();
        final int right = view.getPaddingRight();
        final int bottom = view.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (v, windowInsets) -> {
            Insets bars = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(left + bars.left, top + bars.top,
                    right + bars.right, bottom + bars.bottom);
            return windowInsets;
        });
    }
}
