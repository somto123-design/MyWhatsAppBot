package com.mywhatsappbot;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Color;
import android.view.Gravity;

public class MainActivity extends Activity {

    TextView status;
    Button settingsButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(35, 50, 35, 35);
        layout.setGravity(Gravity.CENTER_HORIZONTAL);
        layout.setBackgroundColor(Color.WHITE);

        TextView title = new TextView(this);
        title.setText("MY WHATSAPP BOT");
        title.setTextSize(26);
        title.setTextColor(Color.BLACK);
        title.setGravity(Gravity.CENTER);

        TextView description = new TextView(this);
        description.setText("Your personal automatic reply assistant");
        description.setTextSize(16);
        description.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 50, 0, 30);

        settingsButton = new Button(this);

        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
            );
            startActivity(intent);
        });

        layout.addView(title);
        layout.addView(description);
        layout.addView(status);
        layout.addView(settingsButton);

        setContentView(layout);

        updateStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateStatus();
    }

    private void updateStatus() {

        String enabled = Settings.Secure.getString(
            getContentResolver(),
            "enabled_notification_listeners"
        );

        boolean isEnabled = enabled != null &&
            enabled.contains(getPackageName());

        if (isEnabled) {
            status.setText("BOT ACCESS: ENABLED");
            status.setTextColor(Color.rgb(0, 150, 0));

            settingsButton.setText("NOTIFICATION ACCESS ENABLED");
        } else {
            status.setText("BOT ACCESS: DISABLED");
            status.setTextColor(Color.RED);

            settingsButton.setText("ENABLE NOTIFICATION ACCESS");
        }
    }
}
