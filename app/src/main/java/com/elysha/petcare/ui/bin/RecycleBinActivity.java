package com.elysha.petcare.ui.bin;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.elysha.petcare.R;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.ui.common.BaseActivity;
import com.elysha.petcare.ui.common.EmptyView;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.UiMessage;
import com.elysha.petcare.viewmodel.RecycleBinViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.snackbar.Snackbar;

/** Everything deleted in the last 30 days, with Restore and Delete forever. */
public class RecycleBinActivity extends BaseActivity {
    public static Intent intent(Context c) {
        return new Intent(c, RecycleBinActivity.class);
    }

    private RecycleBinViewModel vm;

    @Override
    protected void onCreate(@Nullable Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_recycle_bin);
        applyInsets();
        ((MaterialToolbar) findViewById(R.id.toolbar)).setNavigationOnClickListener(v -> finish());
        vm = viewModel(RecycleBinViewModel.class);

        RecyclerView list = findViewById(R.id.list);
        DeletedItemAdapter adapter = new DeletedItemAdapter(vm::restore, this::confirmDeleteForever);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        View loading = findViewById(R.id.loading);
        View info = findViewById(R.id.bin_info);
        EmptyView empty = new EmptyView(findViewById(R.id.empty));

        vm.getItems().observe(this, r -> {
            if (r == null) return;
            loading.setVisibility(r.isLoading() ? View.VISIBLE : View.GONE);
            if (r.isError()) {
                info.setVisibility(View.GONE);
                adapter.submitList(null);
                empty.show(R.drawable.ic_cloud_off, R.string.error_title, ErrorMapper.message(r.error), 0, null);
                return;
            }
            if (!r.isSuccess()) return;
            adapter.submitList(r.data);
            info.setVisibility(r.data.isEmpty() ? View.GONE : View.VISIBLE);
            if (r.data.isEmpty()) empty.show(R.drawable.ic_delete, R.string.bin_empty_title, R.string.bin_empty_message, 0, null);
            else empty.hide();
        });
        vm.getMessages().observe(this, ev -> {
            UiMessage m = ev == null ? null : ev.getContentIfNotHandled();
            if (m == null) return;
            String text = m.arg == null ? getString(m.resId) : getString(m.resId, m.arg);
            Snackbar.make(findViewById(R.id.root), text, Snackbar.LENGTH_LONG).show();
        });
    }

    private void confirmDeleteForever(DeletedItem item) {
        new MaterialAlertDialogBuilder(this, R.style.PetCare_Dialog_Destructive)
                .setTitle(getString(R.string.bin_forever_title, item.name))
                .setMessage(item.type == DeletedItem.Type.PET ? R.string.bin_forever_pet_message : R.string.bin_forever_message)
                .setPositiveButton(R.string.bin_forever, (d, w) -> vm.deleteForever(item))
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
