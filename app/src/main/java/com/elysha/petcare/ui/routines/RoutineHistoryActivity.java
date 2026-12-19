package com.elysha.petcare.ui.routines;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.viewmodel.RoutineViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class RoutineHistoryActivity extends BaseActivity {
    private static final String EXTRA_ID = "routine_id";
    private static final String EXTRA_TITLE = "title";

    public static Intent intent(Context c, String routineId, String title) {
        return new Intent(c, RoutineHistoryActivity.class).putExtra(EXTRA_ID, routineId).putExtra(EXTRA_TITLE, title);
    }

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_routine_history);
        applyInsets();
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());
        String title = getIntent().getStringExtra(EXTRA_TITLE);
        if (title != null) toolbar.setSubtitle(title);

        RoutineViewModel vm = viewModel(RoutineViewModel.class);
        RecyclerView list = findViewById(R.id.list);
        CompletionAdapter adapter = new CompletionAdapter();
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        EmptyView empty = new EmptyView(findViewById(R.id.empty));

        vm.history(getIntent().getStringExtra(EXTRA_ID)).observe(this, r -> {
            if (r == null) return;
            if (r.isError()) {
                empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(r.error), 0, null);
                return;
            }
            if (!r.isSuccess()) return;
            adapter.submitList(r.data);
            if (r.data.isEmpty()) empty.show(R.drawable.ic_history, R.string.empty_history_title, R.string.empty_history_message, 0, null);
            else empty.hide();
        });
    }
}
