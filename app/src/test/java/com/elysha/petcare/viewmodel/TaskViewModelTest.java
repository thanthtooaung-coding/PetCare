package com.elysha.petcare.viewmodel;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.R;
import com.elysha.petcare.data.model.CareTask;
import com.elysha.petcare.data.model.Pet;
import com.elysha.petcare.data.model.TaskStatus;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.RoutineRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.utils.ErrorSink;
import com.elysha.petcare.utils.Resource;
import com.elysha.petcare.utils.UiMessage;
import com.google.android.gms.tasks.Tasks;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;

public class TaskViewModelTest {
    @Rule public InstantTaskExecutorRule rule = new InstantTaskExecutorRule();

    private TaskRepository repo;
    private final MutableLiveData<Resource<List<CareTask>>> tasks = new MutableLiveData<>();
    private final MutableLiveData<Resource<List<Pet>>> pets = new MutableLiveData<>();
    private final List<Exception> reported = new ArrayList<>();
    private TaskViewModel vm;

    private static CareTask task(String id, String title, boolean done, Date due) {
        CareTask t = new CareTask();
        t.setId(id);
        t.setTitle(title);
        t.setPetId("p1");
        t.setPetName("Milo");
        t.setCompleted(done);
        t.setDueAt(due);
        return t;
    }

    @Before public void setUp() {
        repo = mock(TaskRepository.class);
        PetRepository petRepo = mock(PetRepository.class);
        when(repo.observeTasks()).thenReturn(tasks);
        when(petRepo.observePets()).thenReturn(pets);
        when(repo.setCompleted(any(), anyBoolean())).thenReturn(Tasks.forResult(null));
        when(repo.deleteTask(any(), any())).thenReturn(Tasks.forResult(null));
        when(repo.saveTask(any())).thenReturn(Tasks.forResult(null));
        when(repo.resetTasks(anyList())).thenReturn(Tasks.forResult(null));
        ErrorSink sink = reported::add;
        vm = new TaskViewModel(repo, petRepo, mock(RoutineRepository.class), mock(AuthRepository.class), sink);
    }

    private static boolean anyBoolean() { return org.mockito.ArgumentMatchers.anyBoolean(); }

    private Date today(int hour) {
        return com.elysha.petcare.utils.DateUtils.toDate(LocalDate.now(), hour, 0, ZoneId.systemDefault());
    }

    @Test public void completingATaskWritesAndOffersUndo() {
        CareTask t = task("1", "Feed", false, today(23));
        vm.setCompleted(t, true);
        verify(repo).setCompleted(t, true);
        UiMessage m = vm.getMessages().getValue().peek();
        assertEquals(R.string.task_completed_msg, m.resId);
        assertSame(t, m.undoTask);
        assertFalse("undo goes back to pending", m.undoToCompleted);
    }

    @Test public void completingAnAlreadyCompletedTaskDoesNothingButExplains() {
        CareTask t = task("1", "Feed", true, today(8));
        vm.setCompleted(t, true);
        verify(repo, never()).setCompleted(any(), anyBoolean());
        assertEquals(R.string.task_already_completed, vm.getMessages().getValue().peek().resId);
    }

    @Test public void deleteCallsRepositoryAndAnnounces() {
        CareTask t = task("1", "Feed", false, today(8));
        vm.delete(t);
        verify(repo).deleteTask(eq(t), any());
        assertEquals(R.string.task_deleted, vm.getMessages().getValue().peek().resId);
    }

    @Test public void resetOnlyTouchesTasksCompletedToday() {
        CareTask doneToday = task("1", "Feed", true, today(8));
        CareTask doneYesterday = task("2", "Walk", true,
                com.elysha.petcare.utils.DateUtils.toDate(LocalDate.now().minusDays(1), 8, 0, ZoneId.systemDefault()));
        CareTask pendingToday = task("3", "Groom", false, today(9));
        tasks.setValue(Resource.success(Arrays.asList(doneToday, doneYesterday, pendingToday)));

        assertEquals(Collections.singletonList(doneToday), vm.completedToday());
        vm.resetToday();
        verify(repo).resetTasks(Collections.singletonList(doneToday));
        assertEquals(R.string.reset_done, vm.getMessages().getValue().peek().resId);
    }

    @Test public void resetWithNothingCompletedSaysSoAndWritesNothing() {
        tasks.setValue(Resource.success(Collections.singletonList(task("1", "Feed", false, today(8)))));
        vm.resetToday();
        verify(repo, never()).resetTasks(anyList());
        assertEquals(R.string.reset_nothing, vm.getMessages().getValue().peek().resId);
    }

    @Test public void filteredListFollowsStatusFilter() {
        Date past = new Date(System.currentTimeMillis() - 3_600_000L);
        Date future = new Date(System.currentTimeMillis() + 3_600_000L);
        tasks.setValue(Resource.success(Arrays.asList(
                task("1", "Overdue one", false, past),
                task("2", "Later", false, future),
                task("3", "Finished", true, past))));
        vm.getFilteredTasks().observeForever(r -> { });
        assertEquals(3, vm.getFilteredTasks().getValue().data.size());
        vm.setStatusFilter(TaskStatus.OVERDUE);
        assertEquals(1, vm.getFilteredTasks().getValue().data.size());
        vm.setStatusFilter(TaskStatus.COMPLETED);
        assertEquals("3", vm.getFilteredTasks().getValue().data.get(0).getId());
        vm.setStatusFilter(null);
        vm.setQuery("later");
        assertEquals(1, vm.getFilteredTasks().getValue().data.size());
    }

    @Test public void errorsFromTheListPassThrough() {
        tasks.setValue(Resource.error(new Exception("boom")));
        vm.getFilteredTasks().observeForever(r -> { });
        assertTrue(vm.getFilteredTasks().getValue().isError());
    }

    @Test public void formValidationFlagsMissingFields() {
        FormErrors e = vm.validate("", null, null, null);
        assertTrue(e.hasErrors());
        assertNotEquals(0, e.title);
        assertNotEquals(0, e.pet);
        assertNotEquals(0, e.date);
        assertNotEquals(0, e.time);
        assertFalse(vm.validate("Feed", "p1", LocalDate.now(), 9).hasErrors());
    }

    @Test public void failedWriteIsReportedThroughTheErrorSink() {
        Exception boom = new Exception("write failed");
        when(repo.saveTask(any())).thenReturn(Tasks.forException(boom));
        vm.save(task("1", "Feed", false, today(8)));
        assertEquals(Collections.singletonList(boom), reported);
    }
}
