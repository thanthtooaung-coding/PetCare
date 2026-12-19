package com.elysha.petcare.notifications;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.MainActivity;

import java.text.DateFormat;
import java.util.Date;

public final class NotificationHelper {
    public static final String CHANNEL_REMINDERS = "care_reminders";

    private NotificationHelper() {
    }

    public static void createChannels(Context context) {
        NotificationChannel ch = new NotificationChannel(CHANNEL_REMINDERS,
                context.getString(R.string.channel_reminders_name), NotificationManager.IMPORTANCE_HIGH);
        ch.setDescription(context.getString(R.string.channel_reminders_desc));
        NotificationManager nm = context.getSystemService(NotificationManager.class);
        if (nm != null) nm.createNotificationChannel(ch);
    }

    /** Runtime permission exists from Android 13; below that notifications are always allowed. */
    public static boolean canNotify(Context context) {
        if (Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            return false;
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled();
    }

    public static void showReminder(Context context, String taskId, String petName, String title, long dueAtMillis) {
        if (!canNotify(context)) return;
        Intent open = new Intent(context, MainActivity.class)
                .putExtra(MainActivity.EXTRA_OPEN_TAB, MainActivity.TAB_TASKS)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(context, taskId.hashCode(), open,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        String due = DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(dueAtMillis));
        NotificationCompat.Builder b = new NotificationCompat.Builder(context, CHANNEL_REMINDERS)
                .setSmallIcon(R.drawable.ic_pets)
                .setContentTitle(context.getString(R.string.notif_title, petName == null ? "" : petName, title))
                .setContentText(context.getString(R.string.notif_text, due))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_REMINDER)
                .setAutoCancel(true)
                .setContentIntent(pi);
        try {
            NotificationManagerCompat.from(context).notify(taskId.hashCode(), b.build());
        } catch (SecurityException ignored) {
            // Permission revoked between the check and the call.
        }
    }
}
