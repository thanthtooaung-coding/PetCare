package com.elysha.petcare;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.elysha.petcare.bin.RecycleBinRepository;
import com.elysha.petcare.data.cloud.CloudinaryClient;
import com.elysha.petcare.data.repository.AuthRepository;
import com.elysha.petcare.data.repository.ExpenseRepository;
import com.elysha.petcare.data.repository.PetRepository;
import com.elysha.petcare.data.repository.PlaceRepository;
import com.elysha.petcare.geo.GeocodingService;
import com.elysha.petcare.geo.NominatimGeocoder;
import com.elysha.petcare.data.repository.ReminderRepository;
import com.elysha.petcare.data.repository.RoutineRepository;
import com.elysha.petcare.data.repository.TaskRepository;
import com.elysha.petcare.data.repository.UserRepository;
import com.elysha.petcare.notifications.ReminderScheduler;
import com.elysha.petcare.utils.AppPreferences;
import com.elysha.petcare.utils.ErrorMapper;
import com.elysha.petcare.utils.Event;
import com.elysha.petcare.utils.ImageLoader;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Hand-written service locator: one place that builds and shares the app's long-lived objects. */
public class AppContainer {
    public final FirebaseAuth auth;
    public final FirebaseFirestore firestore;
    public final ExecutorService io = Executors.newFixedThreadPool(2);
    public final AppPreferences prefs;
    public final Context appContext;
    public final CloudinaryClient cloudinary;
    public final ImageLoader imageLoader;
    public final AuthRepository authRepository;
    public final UserRepository userRepository;
    public final ReminderRepository reminderRepository;
    public final PetRepository petRepository;
    public final PlaceRepository placeRepository;
    /** Address search / reverse geocoding. Swap the implementation here to change provider. */
    public final GeocodingService geocoder;
    public final TaskRepository taskRepository;
    public final RoutineRepository routineRepository;
    public final RecycleBinRepository recycleBin;
    public final ExpenseRepository expenseRepository;
    public final ReminderScheduler reminderScheduler;

    private final MutableLiveData<Event<Boolean>> sessionExpired = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> errors = new MutableLiveData<>();

    public AppContainer(Context context) {
        Context app = context.getApplicationContext();
        auth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();
        prefs = new AppPreferences(app);
        appContext = app;
        cloudinary = CloudinaryClient.fromBuildConfig();
        imageLoader = new ImageLoader(io);
        authRepository = new AuthRepository(auth, firestore);
        userRepository = new UserRepository(firestore, authRepository);
        reminderRepository = new ReminderRepository(firestore, authRepository, prefs);
        petRepository = new PetRepository(firestore, authRepository, this::onDataError);
        placeRepository = new PlaceRepository(firestore, authRepository, this::onDataError);
        geocoder = new NominatimGeocoder(com.elysha.petcare.BuildConfig.GEOCODER_URL, com.elysha.petcare.BuildConfig.GEOCODER_CONTACT);
        taskRepository = new TaskRepository(firestore, authRepository, reminderRepository, this::onDataError);
        routineRepository = new RoutineRepository(firestore, authRepository, reminderRepository, this::onDataError);
        recycleBin = new RecycleBinRepository(firestore, authRepository, reminderRepository, cloudinary, io, this::reportError);
        expenseRepository = new ExpenseRepository(firestore, authRepository, this::onDataError);
        reminderScheduler = new ReminderScheduler(app, prefs);
    }

    public LiveData<Event<Boolean>> sessionExpired() { return sessionExpired; }

    /** Messages for failures that happen after a screen has closed (for example a failed save). */
    public LiveData<Event<Integer>> errors() { return errors; }

    /** Central handler for background failures. */
    /** A fresh one-shot location helper per screen (it holds that screen's pending callback). */
    public com.elysha.petcare.geo.LocationProvider newLocationProvider() {
        return new com.elysha.petcare.geo.LocationProvider(appContext);
    }

    public void reportError(Exception e) {
        android.util.Log.w("PetCare", "Background operation failed", e);
        if (ErrorMapper.isSessionExpired(e)) {
            sessionExpired.postValue(new Event<>(true));
        } else {
            errors.postValue(new Event<>(ErrorMapper.message(e)));
        }
    }

    private void onDataError(Exception e) {
        if (ErrorMapper.isSessionExpired(e)) sessionExpired.postValue(new Event<>(true));
    }

    /** Signs out and drops everything tied to the previous user. */
    public void signOut() {
        authRepository.logout();
        clearSession();
    }

    public void clearSession() {
        petRepository.resetSession();
        placeRepository.resetSession();
        taskRepository.resetSession();
        routineRepository.resetSession();
        reminderRepository.resetSession();
        expenseRepository.resetSession();
        recycleBin.resetSession();
        userRepository.resetSession();
        reminderScheduler.cancelAll();
        prefs.clearSessionState();
        imageLoader.clearMemory();
    }
}
