package wtf.novoline.utils;

public abstract class ScheduledTask {
   private TaskTiming timing;
   private long createdAt;
   private final int delay;

   public ScheduledTask(int delay, TaskTiming timing) {
      this.timing = timing;
      this.delay = delay;
      this.createdAt = System.nanoTime() / 1000000L;
   }

   public abstract void execute();

   public TaskTiming getTiming() {
      return this.timing;
   }

   public abstract void tick();

   public final boolean isDue() {
      return System.nanoTime() / 1000000L - this.createdAt >= this.delay;
   }
}
