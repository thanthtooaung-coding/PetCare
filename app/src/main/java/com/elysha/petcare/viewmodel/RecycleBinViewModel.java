package com.elysha.petcare.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.elysha.petcare.R;
import com.elysha.petcare.bin.DeletedItem;
import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.Event;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.UiMessage;
import com.google.android.gms.tasks.Task;

import java.util.List;

public class RecycleBinViewModel extends ViewModel {
    private final RecycleBinRepository repo;
    private final LiveData<Resource<List<DeletedItem>>> items;
    private final MutableLiveData<Event<UiMessage>> messages = new MutableLiveData<>();

    public RecycleBinViewModel(RecycleBinRepository repo) {
        this.repo = repo;
        this.items = repo.observeBin();
    }

    public LiveData<Resource<List<DeletedItem>>> getItems() { return items; }
    public LiveData<Event<UiMessage>> getMessages() { return messages; }

    public void restore(DeletedItem item) {
        announce(repo.restore(item), new UiMessage(R.string.bin_restored_fmt, item.name));
    }

    public void deleteForever(DeletedItem item) {
        announce(repo.deleteForever(item), new UiMessage(R.string.bin_deleted_forever_fmt, item.name));
    }

    private void announce(Task<Void> work, UiMessage done) {
        work.addOnCompleteListener(Runnable::run, t -> messages.postValue(new Event<>(
                t.isSuccessful() ? done : new UiMessage(ErrorMapper.message(t.getException()), null))));
    }
}
