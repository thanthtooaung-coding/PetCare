package com.elysha.petcare.ui.tasks;

import android.graphics.Canvas;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;

/**
 * Swipe right completes a task, swipe left asks to delete it. The row snaps back after the swipe;
 * the real change arrives through the Firestore listener, so there is no stale half-swiped state.
 */
public class TaskSwipeCallback extends ItemTouchHelper.SimpleCallback {
    public interface Actions {
        CareTask taskAt(int position);

        void onSwipeComplete(CareTask task);

        void onSwipeDelete(CareTask task);
    }

    private final Actions actions;
    private ItemTouchHelper helper;
    private final ColorDrawable bgComplete;
    private final ColorDrawable bgDelete;
    private final Drawable iconComplete;
    private final Drawable iconDelete;

    /** Adds the swipe gestures to a task list. */
    public static void attach(RecyclerView list, Actions actions) {
        TaskSwipeCallback callback = new TaskSwipeCallback(list.getContext(), actions);
        callback.helper = new ItemTouchHelper(callback);
        callback.helper.attachToRecyclerView(list);
    }

    private TaskSwipeCallback(android.content.Context c, Actions actions) {
        super(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT);
        this.actions = actions;
        bgComplete = new ColorDrawable(ContextCompat.getColor(c, R.color.success));
        bgDelete = new ColorDrawable(ContextCompat.getColor(c, R.color.error));
        iconComplete = ContextCompat.getDrawable(c, R.drawable.ic_check);
        iconDelete = ContextCompat.getDrawable(c, R.drawable.ic_delete);
        if (iconComplete != null) iconComplete.setTint(0xFFFFFFFF);
        if (iconDelete != null) iconDelete.setTint(0xFFFFFFFF);
    }

    @Override
    public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
        return false;
    }

    @Override
    public float getSwipeThreshold(@NonNull RecyclerView.ViewHolder viewHolder) {
        return 0.5f;
    }

    @Override
    public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int direction) {
        int pos = vh.getBindingAdapterPosition();
        if (pos == RecyclerView.NO_POSITION) return;
        CareTask task = actions.taskAt(pos);
        // Snap the row back first: the list updates itself once Firestore confirms the change.
        // ItemTouchHelper keeps drawing a swiped row off screen until its view leaves the list. RecyclerView can
        // reuse that same view for the task update, so it would never leave. Ending the swipe here resets it.
        helper.onChildViewDetachedFromWindow(vh.itemView);
        ((android.view.View) vh.itemView.getParent()).invalidate(); // wipes the coloured background off the list
        if (task == null) return;
        if (direction == ItemTouchHelper.RIGHT) actions.onSwipeComplete(task);
        else actions.onSwipeDelete(task);
    }

    @Override
    public void onChildDraw(@NonNull Canvas canvas, @NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh,
                            float dX, float dY, int actionState, boolean active) {
        android.view.View item = vh.itemView;
        if (dX != 0) {
            boolean right = dX > 0;
            ColorDrawable bg = right ? bgComplete : bgDelete;
            Drawable icon = right ? iconComplete : iconDelete;
            if (right) bg.setBounds(item.getLeft(), item.getTop(), item.getLeft() + (int) dX, item.getBottom());
            else bg.setBounds(item.getRight() + (int) dX, item.getTop(), item.getRight(), item.getBottom());
            bg.draw(canvas);
            if (icon != null) {
                int size = icon.getIntrinsicHeight();
                int top = item.getTop() + (item.getHeight() - size) / 2;
                int margin = (int) (24 * item.getResources().getDisplayMetrics().density);
                if (right) icon.setBounds(item.getLeft() + margin, top, item.getLeft() + margin + size, top + size);
                else icon.setBounds(item.getRight() - margin - size, top, item.getRight() - margin, top + size);
                icon.draw(canvas);
            }
        }
        super.onChildDraw(canvas, rv, vh, dX, dY, actionState, active);
    }
}
