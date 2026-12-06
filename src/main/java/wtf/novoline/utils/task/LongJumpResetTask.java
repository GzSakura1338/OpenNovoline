package wtf.novoline.utils.task;

import wtf.novoline.module.movement.LongJump;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class LongJumpResetTask extends ScheduledTask {
   public final LongJump longJump;

   public LongJumpResetTask(LongJump longJump, int delay, TaskTiming timing) {
      super(delay, timing);
      this.longJump = longJump;
   }

   @Override
   public void tick() {
   }

   @Override
   public void execute() {
      LongJump.minecraftOf(this.longJump).thePlayer.multiplyMotion(0.0);
   }
}
