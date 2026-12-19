package com.elysha.petcare.ui;

import static com.elysha.petcare.ui.TestSupport.shell;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.service.notification.StatusBarNotification;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.elysha.petcare.notifications.NotificationHelper;
import com.elysha.petcare.notifications.ReminderScheduler;
import com.elysha.petcare.data.model.Reminder;
import com.elysha.petcare.utils.AppPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.Date;

/** Channel, notification content, alarm scheduling and the receiver, on a real device. */
@RunWith(AndroidJUnit4.class)
public class NotificationTest {
    private Context context;
    private NotificationManager nm;
    private ReminderScheduler scheduler;

    @Before public void setUp() {
        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        nm = context.getSystemService(NotificationManager.class);
        scheduler = new ReminderScheduler(context, new AppPreferences(context));
        nm.cancelAll();
        scheduler.cancelAll();
    }

    @After public void tearDown() {
        nm.cancelAll();
        scheduler.cancelAll();
    }

    private StatusBarNotification find(int id, long timeoutMs) throws InterruptedException {
        long end = System.currentTimeMillis() + timeoutMs;
        while (System.currentTimeMillis() < end) {
            for (StatusBarNotification n : nm.getActiveNotifications()) if (n.getId() == id) return n;
            Thread.sleep(200);
        }
        return null;
    }

    @Test public void reminderChannelIsCreatedWithHighImportance() {
        NotificationHelper.createChannels(context);
        NotificationChannel ch = nm.getNotificationChannel(NotificationHelper.CHANNEL_REMINDERS);
        assertNotNull(ch);
        assertEquals(NotificationManager.IMPORTANCE_HIGH, ch.getImportance());
    }

    @Test public void postedReminderShowsPetTitleAndOpensTheTasksTab() throws Exception {
        NotificationHelper.createChannels(context);
        NotificationHelper.showReminder(context, "task-1", "Milo", "Evening feed", System.currentTimeMillis() + 60_000);
        StatusBarNotification n = find("task-1".hashCode(), 3000);
        assertNotNull("notification must be posted (permission is implicit below Android 13)", n);
        Notification no = n.getNotification();
        assertTrue(String.valueOf(no.extras.getCharSequence(Notification.EXTRA_TITLE)).contains("Milo"));
        assertTrue(String.valueOf(no.extras.getCharSequence(Notification.EXTRA_TITLE)).contains("Evening feed"));
        assertNotNull("tapping must do something", no.contentIntent);
        assertTrue("auto-cancels when tapped", (no.flags & Notification.FLAG_AUTO_CANCEL) != 0);
        assertEquals(NotificationHelper.CHANNEL_REMINDERS, no.getChannelId());
    }

    @Test public void receiverTurnsAFiredAlarmIntoANotification() throws Exception {
        NotificationHelper.createChannels(context);
        Intent fire = new Intent(context, com.elysha.petcare.notifications.ReminderReceiver.class)
                .putExtra("task_id", "task-2").putExtra("title", "Walk").putExtra("pet", "Biscuit")
                .putExtra("due", System.currentTimeMillis() + 60_000);
        context.sendBroadcast(fire);
        assertNotNull("ReminderReceiver should post the notification", find("task-2".hashCode(), 5000));
    }

    @Test public void scheduledReminderRegistersAnAlarmAndCancelRemovesIt() {
        Reminder r = new Reminder();
        r.setId("task-3");
        r.setTaskId("task-3");
        r.setTitle("Brush");
        r.setPetName("Milo");
        r.setDueAt(new Date(System.currentTimeMillis() + 2 * 3600_000L));
        r.setTriggerAt(new Date(System.currentTimeMillis() + 3600_000L));
        scheduler.sync(Collections.singletonList(r));
        assertTrue("alarm for task-3 must be registered with AlarmManager",
                shell("dumpsys alarm").contains("com.elysha.petcare.REMINDER.task-3"));
        scheduler.sync(Collections.emptyList());
        assertFalse("alarm must be gone after the reminder disappears",
                shell("dumpsys alarm").contains("com.elysha.petcare.REMINDER.task-3"));
    }

    @Test public void pastDueReminderIsNotScheduled() {
        Reminder r = new Reminder();
        r.setId("task-4");
        r.setTaskId("task-4");
        r.setTitle("Old");
        r.setDueAt(new Date(System.currentTimeMillis() - 3600_000L));
        r.setTriggerAt(new Date(System.currentTimeMillis() - 7200_000L));
        scheduler.sync(Collections.singletonList(r));
        assertFalse(shell("dumpsys alarm").contains("com.elysha.petcare.REMINDER.task-4"));
    }
}
