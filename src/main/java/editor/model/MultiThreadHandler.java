package editor.model;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class MultiThreadHandler {
   private static final ExecutorService executor = Executors.newCachedThreadPool();
   private static final ScheduledExecutorService scheduledExecutor = Executors.newSingleThreadScheduledExecutor();

   public static void submit(Runnable runnable) {
      executor.execute(runnable);
   }

   public static <V> V submitCallable(Callable<V> callable) {
      try {
         return executor.submit(callable).get();
      } catch (InterruptedException | ExecutionException e) {
         e.printStackTrace();
         return null;
      }
   }

   public static void submit(Runnable runnable, int seconds) {
      scheduledExecutor.schedule(runnable, seconds, TimeUnit.SECONDS);
   }
}
