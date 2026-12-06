package wtf.novoline.utils;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import wtf.novoline.event.EventBus;

public final class TaskScheduler {
   private final List<ScheduledTask> tasks = new CopyOnWriteArrayList();

   public void schedule(ScheduledTask scheduledTask) {
      this.tasks.add(scheduledTask);
      EventBus.register(this);
   }

   public List<ScheduledTask> getTasks() {
      return this.tasks;
   }
}
