package com.thanh.eventmanageradmin.cloud;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Handler;
import android.os.Looper;

import com.thanh.eventmanageradmin.R;
import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;
import com.thanh.eventmanageradmin.model.Session;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Uploads all local events and their sessions to the Firebase Realtime Database REST API.
 * The whole events tree is replaced with one PUT, so edits and deletions made on the phone
 * also reach the cloud. Network work runs on a background thread to keep the UI responsive.
 */
public class CloudUploader {

    /** Reports the outcome of an upload on the main thread. */
    public interface Callback {
        void onResult(Result result);
    }

    /** Possible outcomes of an upload. */
    public enum Result { SUCCESS, NOT_CONFIGURED, NO_NETWORK, FAILED }

    private static final int TIMEOUT_MS = 15000;

    private final Context context;
    private final EventDatabaseHelper dbHelper;
    private final SyncState syncState;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public CloudUploader(Context context) {
        this.context = context.getApplicationContext();
        dbHelper = EventDatabaseHelper.getInstance(context);
        syncState = new SyncState(context);
    }

    /**
     * Returns true if the device has a working internet connection.
     */
    public boolean isOnline() {
        ConnectivityManager manager = context.getSystemService(ConnectivityManager.class);
        Network network = manager.getActiveNetwork();
        NetworkCapabilities capabilities = manager.getNetworkCapabilities(network);
        return capabilities != null
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                && capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED);
    }

    /**
     * Returns true if a database URL has been set in cloud_config.xml.
     */
    public boolean isConfigured() {
        return context.getString(R.string.firebase_database_url).startsWith("https://");
    }

    /**
     * Uploads everything on a background thread and reports back on the main thread.
     */
    public void uploadAll(Callback callback) {
        if (!isConfigured()) {
            callback.onResult(Result.NOT_CONFIGURED);
            return;
        }
        if (!isOnline()) {
            callback.onResult(Result.NO_NETWORK);
            return;
        }
        executor.execute(() -> {
            Result result = upload();
            mainHandler.post(() -> callback.onResult(result));
        });
    }

    private Result upload() {
        long changeNumber = syncState.getChangeNumber();
        try {
            byte[] body = buildEventsJson().toString().getBytes(StandardCharsets.UTF_8);
            int code = putJson(body);
            if (code >= 200 && code < 300) {
                syncState.markUploaded(changeNumber);
                return Result.SUCCESS;
            }
            return Result.FAILED;
        } catch (IOException | JSONException e) {
            return Result.FAILED;
        }
    }

    /**
     * Builds {"e1": {...event, "sessions": {"s1": {...}}}}. Keys start with a letter so
     * Firebase keeps them as an object instead of turning them into a sparse array.
     */
    private JSONObject buildEventsJson() throws JSONException {
        JSONObject root = new JSONObject();
        List<Event> events = dbHelper.getAllEvents();
        for (Event event : events) {
            JSONObject json = new JSONObject();
            json.put("id", event.getId());
            json.put("name", event.getName());
            json.put("date", event.getDate());
            json.put("location", event.getLocation());
            json.put("organiser", event.getOrganiser());
            json.put("type", event.getType());
            json.put("status", event.getStatus());
            json.put("description", event.getDescription());
            json.put("email", event.getEmail());
            json.put("phone", event.getPhone());
            json.put("sessions", buildSessionsJson(event.getId()));
            root.put("e" + event.getId(), json);
        }
        return root;
    }

    private JSONObject buildSessionsJson(long eventId) throws JSONException {
        JSONObject sessions = new JSONObject();
        for (Session session : dbHelper.getSessions(eventId, "")) {
            JSONObject json = new JSONObject();
            json.put("id", session.getId());
            json.put("name", session.getName());
            json.put("time", session.getTime());
            json.put("speaker", session.getSpeaker());
            json.put("room", session.getRoom());
            json.put("type", session.getType());
            json.put("description", session.getDescription());
            sessions.put("s" + session.getId(), json);
        }
        return sessions;
    }

    /**
     * Sends the JSON to the events path and returns the HTTP status code.
     */
    private int putJson(byte[] body) throws IOException {
        String baseUrl = context.getString(R.string.firebase_database_url).replaceAll("/+$", "");
        URL url = new URL(baseUrl + "/events.json");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        try {
            connection.setRequestMethod("PUT");
            connection.setConnectTimeout(TIMEOUT_MS);
            connection.setReadTimeout(TIMEOUT_MS);
            connection.setDoOutput(true);
            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            try (OutputStream output = connection.getOutputStream()) {
                output.write(body);
            }
            return connection.getResponseCode();
        } finally {
            connection.disconnect();
        }
    }
}
