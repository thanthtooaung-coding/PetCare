package com.elysha.petcare.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.elysha.petcare.PetCareApp;

/** Fires when an alarm goes off and posts the notification. */
public class ReminderReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String taskId = intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID);
        if (taskId == null) return;
        if (!PetCareApp.container(context).prefs.remindersEnabled()) return;
        NotificationHelper.showReminder(context, taskId,
                intent.getStringExtra(ReminderScheduler.EXTRA_PET),
                intent.getStringExtra(ReminderScheduler.EXTRA_TITLE),
                intent.getLongExtra(ReminderScheduler.EXTRA_DUE, System.currentTimeMillis()));
    }
}
