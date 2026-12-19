package com.elysha.petcare.utils;

import com.elysha.petcare.data.model.CareTask;

/** A one-off message for a snackbar, optionally with an Undo action for a task change. */
public final class UiMessage {
    public final int resId;
    public final String arg;
    public final CareTask undoTask;
    public final boolean undoToCompleted;

    public UiMessage(int resId, String arg) {
        this(resId, arg, null, false);
    }

    public UiMessage(int resId, String arg, CareTask undoTask, boolean undoToCompleted) {
        this.resId = resId;
        this.arg = arg;
        this.undoTask = undoTask;
        this.undoToCompleted = undoToCompleted;
    }
}
