package com.elysha.petcare.notifications;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;

import com.elysha.petcare.data.model.Reminder;
import com.elysha.petcare.utils.AppPreferences;

import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Keeps AlarmManager in step with the reminder documents. Alarms are inexact on purpose
 * (setAndAllowWhileIdle): no special exact-alarm permission is needed, and a reminder may arrive
 * a few minutes late while the device is dozing.
 */
public class ReminderScheduler {
    static final String EXTRA_TASK_ID = "task_id";
    static final String EXTRA_TITLE = "title";
    static final String EXTRA_PET = "pet";
    static final String EXTRA_DUE = "due";

    private final Context context;
    private final AppPreferences prefs;

    public ReminderScheduler(Context context, AppPreferences prefs) {
        this.context = context.getApplicationContext();
        this.prefs = prefs;
    }

    private PendingIntent pending(String taskId, Reminder r, int flags) {
        Intent i = new Intent(context, ReminderReceiver.class).setAction("com.elysha.petcare.REMINDER." + taskId);
        if (r != null) {
            i.putExtra(EXTRA_TASK_ID, r.getTaskId() == null ? taskId : r.getTaskId());
            i.putExtra(EXTRA_TITLE, r.getTitle());
            i.putExtra(EXTRA_PET, r.getPetName());
            i.putExtra(EXTRA_DUE, r.getDueAt() == null ? 0L : r.getDueAt().getTime());
        }
        return PendingIntent.getBroadcast(context, taskId.hashCode(), i, flags | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Schedules every future reminder and cancels the ones that no longer exist. */
    public void sync(List<Reminder> reminders) {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am == null) return;
        Set<String> previous = prefs.scheduledReminderIds();
        Set<String> now = new HashSet<>();
        if (prefs.remindersEnabled() && reminders != null) {
            long cutoff = System.currentTimeMillis();
            for (Reminder r : reminders) {
                if (r.getId() == null || r.getTriggerAt() == null) continue;
                long at = r.getTriggerAt().getTime();
                if (r.getDueAt() != null && r.getDueAt().getTime() <= cutoff) continue; // already due
                if (at < cutoff) at = cutoff + 5_000; // lead time already passed: fire shortly
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pending(r.getId(), r, PendingIntent.FLAG_UPDATE_CURRENT));
                now.add(r.getId());
            }
        }
        for (String id : previous) {
            if (!now.contains(id)) cancel(am, id);
        }
        prefs.setScheduledReminderIds(now);
    }

    private void cancel(AlarmManager am, String taskId) {
        PendingIntent pi = pending(taskId, null, PendingIntent.FLAG_NO_CREATE);
        if (pi != null) {
            am.cancel(pi);
            pi.cancel();
        }
    }

    public void cancelAll() {
        AlarmManager am = context.getSystemService(AlarmManager.class);
        if (am != null) {
            for (String id : prefs.scheduledReminderIds()) cancel(am, id);
        }
        prefs.setScheduledReminderIds(new HashSet<>());
    }

    public static Date triggerOf(Reminder r) { return r.getTriggerAt(); }
}
