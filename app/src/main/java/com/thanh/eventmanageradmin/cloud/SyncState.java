package com.thanh.eventmanageradmin.cloud;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers whether the local database has changes that are not in the cloud yet.
 * Uses two counters so that a change made during an upload still counts as not uploaded.
 */
public class SyncState {

    private static final String PREFS_NAME = "cloud_sync";
    private static final String KEY_CHANGE_NUMBER = "change_number";
    private static final String KEY_UPLOADED_NUMBER = "uploaded_number";

    private final SharedPreferences prefs;

    public SyncState(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Records that the local data changed.
     */
    public void markChanged() {
        prefs.edit().putLong(KEY_CHANGE_NUMBER, getChangeNumber() + 1).apply();
    }

    /**
     * Returns the number of the latest local change.
     */
    public long getChangeNumber() {
        return prefs.getLong(KEY_CHANGE_NUMBER, 0);
    }

    /**
     * Records that the cloud now holds the data as it was at the given change number.
     */
    public void markUploaded(long changeNumber) {
        prefs.edit().putLong(KEY_UPLOADED_NUMBER, changeNumber).apply();
    }

    /**
     * Returns true if the data changed since the last successful upload.
     */
    public boolean hasPendingChanges() {
        return getChangeNumber() != prefs.getLong(KEY_UPLOADED_NUMBER, 0);
    }
}
