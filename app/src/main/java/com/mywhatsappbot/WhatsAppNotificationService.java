package com.mywhatsappbot;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.app.Notification;
import android.app.RemoteInput;
import android.os.Bundle;
import android.content.Intent;
import android.content.SharedPreferences;
import android.app.PendingIntent;

import java.security.MessageDigest;

public class WhatsAppNotificationService extends NotificationListenerService {

    private static final String PREFS = "bot_preferences";

    private static final long DUPLICATE_TIME = 5 * 60 * 1000;

    private static final Object LOCK = new Object();

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        if (sbn == null) return;

        if (!"com.whatsapp".equals(sbn.getPackageName())) return;

        Notification notification = sbn.getNotification();

        if (notification == null || notification.extras == null) return;

        if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0) return;

        CharSequence messageText = notification.extras.getCharSequence(
                Notification.EXTRA_BIG_TEXT
        );

        if (messageText == null) {
            messageText = notification.extras.getCharSequence(
                    Notification.EXTRA_TEXT
            );
        }

        if (messageText == null) return;

        String message = messageText.toString().trim();

        if (message.isEmpty()) return;

        CharSequence titleText = notification.extras.getCharSequence(
                Notification.EXTRA_TITLE
        );

        String sender = titleText == null ? "unknown" : titleText.toString();

        // Create duplicate protection fingerprint
        String fingerprint = makeHash(sender + "|" + message);

        SharedPreferences prefs = getSharedPreferences(
                PREFS,
                MODE_PRIVATE
        );

        synchronized (LOCK) {

            long currentTime = System.currentTimeMillis();

            long previousTime = prefs.getLong(fingerprint, 0);

            // Stop duplicate replies
            if (currentTime - previousTime < DUPLICATE_TIME) {
                return;
            }

            Notification.Action[] actions = notification.actions;

            if (actions == null) return;

            String reply = getReply();

            for (Notification.Action action : actions) {

                if (action == null || action.actionIntent == null) continue;

                RemoteInput[] inputs = action.getRemoteInputs();

                if (inputs == null || inputs.length == 0) continue;

                Bundle results = new Bundle();

                for (RemoteInput input : inputs) {

                    results.putCharSequence(
                            input.getResultKey(),
                            reply
                    );
                }

                Intent intent = new Intent();

                RemoteInput.addResultsToIntent(
                        inputs,
                        intent,
                        results
                );

                // SAVE BEFORE SENDING
                boolean saved = prefs.edit()
                        .putLong(fingerprint, currentTime)
                        .commit();

                if (!saved) return;

                try {

                    action.actionIntent.send(
                            this,
                            0,
                            intent
                    );

                    break;

                } catch (PendingIntent.CanceledException e) {

                    // Allow another attempt if sending failed
                    prefs.edit()
                            .remove(fingerprint)
                            .commit();

                    e.printStackTrace();
                }
            }
        }
    }

    private String getReply() {

        return "Hi! This is my personal WhatsApp bot replying, not me. I'll reply to you later. You can leave a message here.";
    }

    private String makeHash(String input) {

        try {

            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] bytes = digest.digest(input.getBytes("UTF-8"));

            StringBuilder result = new StringBuilder();

            for (byte b : bytes) {

                result.append(String.format("%02x", b));
            }

            return result.toString();

        } catch (Exception e) {

            return input;
        }
    }
}
