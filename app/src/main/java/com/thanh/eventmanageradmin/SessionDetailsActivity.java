package com.thanh.eventmanageradmin;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.thanh.eventmanageradmin.adapter.SessionAdapter;
import com.thanh.eventmanageradmin.data.EventDatabaseHelper;
import com.thanh.eventmanageradmin.model.Event;
import com.thanh.eventmanageradmin.model.Session;
import com.thanh.eventmanageradmin.util.InsetsHelper;
import com.thanh.eventmanageradmin.util.QrCodeGenerator;

/**
 * Shows all the details of one session with a generated QR code, and lets the user
 * edit or delete it.
 */
public class SessionDetailsActivity extends AppCompatActivity {

    /** Intent extra holding the id of the session to show. */
    public static final String EXTRA_SESSION_ID = "com.thanh.eventmanageradmin.EXTRA_SESSION";

    private EventDatabaseHelper dbHelper;
    private long sessionId;
    private Session session;

    private SessionAdapter.SessionViewHolder sessionCard;
    private TextView idText;
    private TextView descriptionText;
    private ImageView qrImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_session_details);
        setTitle(R.string.title_session_details);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        InsetsHelper.applySystemBarInsets(findViewById(R.id.session_details_root));

        dbHelper = EventDatabaseHelper.getInstance(this);
        sessionId = getIntent().getLongExtra(EXTRA_SESSION_ID, Session.NO_ID);

        View card = findViewById(R.id.card_session);
        card.setClickable(false);
        card.setFocusable(false);
        sessionCard = new SessionAdapter.SessionViewHolder(card);
        idText = findViewById(R.id.text_session_id);
        descriptionText = findViewById(R.id.text_session_description);
        qrImage = findViewById(R.id.image_session_qr);
    }

    /**
     * Reloads from the database so edits appear straight away.
     */
    @Override
    protected void onResume() {
        super.onResume();
        session = dbHelper.getSession(sessionId);
        if (session == null) {
            Toast.makeText(this, R.string.msg_session_not_found, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        sessionCard.bind(session);
        idText.setText(getString(R.string.session_id, session.getId()));
        descriptionText.setText(session.getDescription());
        descriptionText.setVisibility(session.getDescription().isEmpty()
                ? View.GONE : View.VISIBLE);

        int size = getResources().getDimensionPixelSize(R.dimen.qr_size);
        Bitmap qrCode = QrCodeGenerator.generate(buildQrText(), size);
        qrImage.setImageBitmap(qrCode);
    }

    /**
     * Builds the text stored in the QR code: the event, session name and time.
     */
    private String buildQrText() {
        Event event = dbHelper.getEvent(session.getEventId());
        String eventText = event == null ? ""
                : getString(R.string.detail_line, getString(R.string.qr_event), event.getName())
                + "\n";
        return eventText
                + getString(R.string.detail_line, getString(R.string.qr_session),
                session.getName()) + "\n"
                + getString(R.string.detail_line, getString(R.string.label_time),
                session.getTime());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_session_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, SessionFormActivity.class);
            intent.putExtra(SessionFormActivity.EXTRA_EVENT_ID, session.getEventId());
            intent.putExtra(SessionFormActivity.EXTRA_SESSION_ID, sessionId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete) {
            confirmDelete();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void confirmDelete() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.dialog_delete_session_title)
                .setMessage(getString(R.string.dialog_delete_message, session.getName()))
                .setNegativeButton(R.string.dialog_cancel, null)
                .setPositiveButton(R.string.action_delete, (dialog, which) -> {
                    dbHelper.deleteSession(sessionId);
                    Toast.makeText(this,
                            getString(R.string.msg_session_deleted, session.getName()),
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .show();
    }
}
