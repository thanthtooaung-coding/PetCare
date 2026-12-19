package com.elysha.petcare.utils;

import com.elysha.petcare.data.model.CareTask;

import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Builds the text that is pre-filled into the SMS app. */
public final class SmsMessageBuilder {
    private SmsMessageBuilder() {
    }

    public static String build(CareTask task, String senderName, ZoneId zone, Locale locale) {
        DateTimeFormatter df = DateTimeFormatter.ofPattern("EEE d MMM, HH:mm", locale);
        StringBuilder sb = new StringBuilder();
        sb.append("PetCare task for ").append(nonEmpty(task.getPetName(), "my pet")).append(":\n");
        sb.append(nonEmpty(task.getTitle(), "Task"));
        Date due = task.getDueAt();
        if (due != null) sb.append("\nWhen: ").append(df.format(DateUtils.toLocalDateTime(due, zone)));
        if (!Validators.isBlank(task.getDescription())) sb.append("\nDetails: ").append(task.getDescription().trim());
        if (!Validators.isBlank(senderName)) sb.append("\nFrom: ").append(senderName.trim());
        return sb.toString();
    }

    private static String nonEmpty(String s, String fallback) {
        return Validators.isBlank(s) ? fallback : s.trim();
    }
}
