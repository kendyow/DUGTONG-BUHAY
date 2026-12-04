package com.group14.dugtongbuhay;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import java.io.File;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import auth.AccountAccess;
import auth.AccountStore;
import exception.DataStorageException;
import service.DataStore;
import service.Registry;
import service.SampleData;

/**
 * Holds the same objects the console Main creates (Registry, DataStore, AccountAccess),
 * but keeps the data/ folder inside the app's private storage on the phone.
 */
public final class AppCore {

    /** Work that runs on a background thread, such as password hashing. */
    public interface Work<T> {
        T run() throws Exception;
    }

    /** Receives the result back on the main (UI) thread. */
    public interface Done<T> {
        void accept(T result);
    }

    /** Receives a failure back on the main (UI) thread. */
    public interface Failed {
        void accept(Exception error);
    }

    private static AppCore instance;
    private static String startupError;

    public final Registry registry;
    public final DataStore store;
    public final AccountAccess accounts;

    // One worker thread is enough: only one task runs at a time while the UI shows a progress dialog.
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler mainThread = new Handler(Looper.getMainLooper());

    private AppCore(Registry registry, DataStore store, AccountAccess accounts) {
        this.registry = registry;
        this.store = store;
        this.accounts = accounts;
    }

    /** Loads saved records, or creates the sample records on first launch (same as the console Main). */
    static synchronized void start(Context context) {
        if (instance != null) {
            return;
        }
        File dataFolder = new File(context.getFilesDir(), "data");
        try {
            Registry registry = new Registry();
            DataStore store = new DataStore(dataFolder.getAbsolutePath());
            if (store.hasSavedData()) {
                store.load(registry);
            } else {
                SampleData.load(registry);
                store.save(registry);
            }
            AccountAccess accounts = new AccountAccess(
                    new AccountStore(Paths.get(dataFolder.getAbsolutePath())), registry);
            instance = new AppCore(registry, store, accounts);
            startupError = null;
        } catch (Exception e) {
            startupError = e.getMessage();
        }
    }

    /** Returns null if the data could not be loaded; see {@link #getStartupError()}. */
    public static synchronized AppCore get() {
        return instance;
    }

    public static synchronized String getStartupError() {
        return startupError;
    }

    /** Saves all records. Same as ConsoleMenu.autosave, but reports the problem to the caller. */
    public void save() throws DataStorageException {
        store.save(registry);
    }

    /** Saves and returns an error message, or null when the save worked. */
    public String saveQuietly() {
        try {
            save();
            return null;
        } catch (DataStorageException e) {
            return "Could not save changes: " + e.getMessage();
        }
    }

    /**
     * Runs slow work (password hashing takes a few seconds on a phone) off the UI thread.
     * The result is skipped if the screen was closed meanwhile, for example after a rotation.
     */
    public <T> void background(Activity owner, Work<T> work, Done<T> done, Failed failed) {
        worker.execute(() -> {
            try {
                T result = work.run();
                mainThread.post(() -> {
                    if (!owner.isDestroyed()) {
                        done.accept(result);
                    }
                });
            } catch (Exception e) {
                mainThread.post(() -> {
                    if (!owner.isDestroyed()) {
                        failed.accept(e);
                    }
                });
            }
        });
    }
}
