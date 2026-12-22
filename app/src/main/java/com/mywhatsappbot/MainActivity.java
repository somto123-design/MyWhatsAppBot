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
import android.content.ComponentName;
import android.text.TextUtils;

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

        TextView title = new TextView(this);
        title.setText("MY WHATSAPP BOT");
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);

        status = new TextView(this);
        status.setTextSize(18);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 50, 0, 30);

        settingsButton = new Button(this);

        settingsButton.setOnClickListener(v -> {
            startActivity(new Intent(
                Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS
            ));
        });

        layout.addView(title);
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

        ComponentName component = new ComponentName(
            this,
            WhatsAppNotificationService.class
        );

        boolean isEnabled = !TextUtils.isEmpty(enabled)
            && enabled.contains(component.flattenToString());

        if (isEnabled) {
            status.setText("BOT ACCESS: ENABLED");
            status.setTextColor(Color.GREEN);
            settingsButton.setText("ACCESS ENABLED");
        } else {
            status.setText("BOT ACCESS: DISABLED");
            status.setTextColor(Color.RED);
            settingsButton.setText("ENABLE NOTIFICATION ACCESS");
        }
    }
}
