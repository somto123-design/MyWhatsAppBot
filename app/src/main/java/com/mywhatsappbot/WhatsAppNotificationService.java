package com.mywhatsappbot;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.app.Notification;
import android.app.RemoteInput;
import android.os.Bundle;
import android.content.Intent;

public class WhatsAppNotificationService
        extends NotificationListenerService {

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {

        if (!sbn.getPackageName().equals("com.whatsapp")) {
            return;
        }

        Notification notification = sbn.getNotification();

        if (notification == null ||
            notification.extras == null) {
            return;
        }

        CharSequence message =
            notification.extras.getCharSequence(
                Notification.EXTRA_TEXT
            );

        if (message == null) return;

        String received = message.toString().toLowerCase();

        String reply = getReply(received);

        if (reply == null) return;

        Notification.Action[] actions =
            notification.actions;

        if (actions == null) return;

        for (Notification.Action action : actions) {

            RemoteInput[] inputs = action.getRemoteInputs();

            if (inputs == null || inputs.length == 0) {
                continue;
            }

            Bundle results = new Bundle();

            for (RemoteInput input : inputs) {
                results.putCharSequence(
                    input.getResultKey(), reply
                );
            }

            Intent intent = new Intent();

            RemoteInput.addResultsToIntent(
                inputs, intent, results
            );

            try {
                action.actionIntent.send(
                    this, 0, intent
                );
                break;

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private String getReply(String message) {

        if (message.contains("hello") ||
            message.contains("hi")) {
            return "Hello! How are you?";
        }

        if (message.contains("price")) {
            return "Please tell me what price you want to know.";
        }

        if (message.contains("how are you")) {
            return "I'm fine, thanks for asking!";
        }

        return "Thanks for your message! I'll get back to you shortly.";
    }
}
