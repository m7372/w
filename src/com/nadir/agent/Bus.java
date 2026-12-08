package com.nadir.agent;
import java.util.concurrent.*;
/** جدولة أعمال الوكيل داخل التطبيق. */
final class Bus { private static final ExecutorService Q=Executors.newSingleThreadExecutor(); private Bus(){} static void submit(Runnable r){Q.submit(r);} static void shutdown(){Q.shutdown();} }
