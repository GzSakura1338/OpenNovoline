package wtf.novoline.utils.task;

import wtf.novoline.module.visuals.HUD;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class HudModuleListInitTask extends ScheduledTask {
   public final HUD hUD;

   @Override
   public void tick() {
      this.hUD.refreshArrayList();
   }

   public HudModuleListInitTask(HUD hUD, int delay, TaskTiming timing) {
      super(delay, timing);
      this.hUD = hUD;
   }

   @Override
   public void execute() {
   }
}
