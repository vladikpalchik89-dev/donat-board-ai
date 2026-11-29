package com.donatboardai;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class Tasks {

    private static final ExecutorService DISK = Executors.newSingleThreadExecutor();

    private Tasks() {
    }

    public static void run(Runnable work) {
        DISK.execute(work);
    }
}
