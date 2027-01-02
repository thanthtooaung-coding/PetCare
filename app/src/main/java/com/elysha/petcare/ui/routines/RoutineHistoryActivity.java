package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareRoutine;
import com.elysha.petcare.data.model.TaskCompletion;
import com.elysha.petcare.schedule.RoutineHistory;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.CategoryStyle;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiUtils;
import com.elysha.petcare.viewmodel.RoutineViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.color.MaterialColors;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/** When a routine was completed: a summary with this week, then daily, weekly or monthly totals. */
public class RoutineHistoryActivity extends BaseActivity {
    private static final String EXTRA_ID = "routine_id";
    private static final String EXTRA_TITLE = "title";

    public static Intent intent(Context c, String routineId, String title) {
        return new Intent(c, RoutineHistoryActivity.class).putExtra(EXTRA_ID, routineId).putExtra(EXTRA_TITLE, title);
    }

    private final HistoryAdapter adapter = new HistoryAdapter();
    private List<TaskCompletion> records = new ArrayList<>();
    private MaterialButtonToggleGroup modes;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_routine_history);
        applyInsets();
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        ((TextView) findViewById(R.id.routine_name)).setText(getIntent().getStringExtra(EXTRA_TITLE));

        RoutineViewModel vm = viewModel(RoutineViewModel.class);
        String id = getIntent().getStringExtra(EXTRA_ID);
        RecyclerView list = findViewById(R.id.list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        modes = findViewById(R.id.history_mode);
        modes.addOnButtonCheckedListener((g, button, checked) -> {
            if (checked) showRows();
        });
        EmptyView empty = new EmptyView(findViewById(R.id.empty));
        View loading = findViewById(R.id.loading);

        vm.getRoutines().observe(this, r -> {
            CareRoutine routine = vm.getRoutineById(id);
            if (routine != null) showRoutine(routine);
        });
        vm.history(id).observe(this, r -> {
            if (r == null) return;
            loading.setVisibility(r.isLoading() ? View.VISIBLE : View.GONE);
            if (r.isError()) {
                empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(r.error), 0, null);
                return;
            }
            if (!r.isSuccess()) return;
            records = RoutineHistory.newestFirst(r.data);
            showSummary();
            showRows();
            if (records.isEmpty()) empty.show(R.drawable.ic_history, R.string.empty_history_title, R.string.empty_history_message, 0, null);
            else empty.hide();
        });
    }

    private void showRoutine(CareRoutine r) {
        ((TextView) findViewById(R.id.routine_name)).setText(r.getTitle());
        String when = RoutineAdapter.summary(this, r);
        ((TextView) findViewById(R.id.routine_when)).setText(r.getPetName() == null ? when
                : getString(R.string.task_subtitle_fmt, r.getPetName(), when));
        CategoryStyle.apply((ImageView) findViewById(R.id.routine_icon), r.getCategory());
    }

    private void showSummary() {
        String total = getResources().getQuantityString(R.plurals.history_total, records.size(), records.size());
        ((TextView) findViewById(R.id.history_summary)).setText(records.isEmpty() ? getString(R.string.routine_history_empty)
                : total + "\n" + getString(R.string.history_last_fmt, UiUtils.formatDateTime(this, records.get(0).getCompletedAt())));
        WeekStrip.show(findViewById(R.id.this_week), RoutineHistory.week(records, LocalDate.now(), ZoneId.systemDefault()),
                MaterialColors.getColor(modes, com.google.android.material.R.attr.colorOnPrimaryContainer));
    }

    private void showRows() {
        // Nothing to switch between while the list is empty.
        modes.setVisibility(records.isEmpty() ? View.GONE : View.VISIBLE);
        int mode = modes.getCheckedButtonId();
        if (mode == R.id.history_monthly) adapter.show(RoutineHistory.months(records, ZoneId.systemDefault()));
        else if (mode == R.id.history_weekly) adapter.show(RoutineHistory.weeks(records, ZoneId.systemDefault()));
        else adapter.show(records);
    }
}
