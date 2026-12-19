package com.elysha.petcare.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.elysha.petcare.AppContainer;
import com.elysha.petcare.PetCareApp;
import com.elysha.petcare.data.firebase.FirestoreRefs;
import com.elysha.petcare.data.model.Reminder;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;

import java.util.ArrayList;
import java.util.List;

/**
 * Alarms do not survive a restart or an app update, so they are rebuilt from the reminder
 * documents. The local Firestore cache is used first, so this works without a connection.
 */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();
        if (!Intent.ACTION_BOOT_COMPLETED.equals(action) && !Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) return;
        AppContainer c = PetCareApp.container(context);
        String uid = c.authRepository.uid();
        if (uid == null) return;
        PendingResult result = goAsync();
        FirestoreRefs.sub(c.firestore, uid, FirestoreRefs.REMINDERS).get(Source.CACHE).addOnCompleteListener(t -> {
            try {
                if (t.isSuccessful() && t.getResult() != null) {
                    List<Reminder> list = new ArrayList<>();
                    for (QueryDocumentSnapshot d : t.getResult()) {
                        list.add(d.toObject(Reminder.class, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE));
                    }
                    c.reminderScheduler.sync(list);
                }
            } finally {
                result.finish();
            }
        });
    }
}
