package wtf.novoline.utils.task;

import wtf.novoline.module.exploits.ClickTeleport;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class ClickTeleportResetTask extends ScheduledTask {
   public final ClickTeleport clickTeleport;

   public ClickTeleportResetTask(ClickTeleport clickTeleport, int delay, TaskTiming timing) {
      super(delay, timing);
      this.clickTeleport = clickTeleport;
   }

   @Override
   public void tick() {
   }

   @Override
   public void execute() {
      ClickTeleport.createList(this.clickTeleport).clear();
      ClickTeleport.timerOf(this.clickTeleport).reset();
      ClickTeleport.handleClickTeleport(this.clickTeleport);
   }
}
