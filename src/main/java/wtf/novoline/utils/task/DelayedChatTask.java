package wtf.novoline.utils.task;

import net.minecraft.network.play.client.C01PacketChatMessage;
import wtf.novoline.module.misc.AutoHypixel;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class DelayedChatTask extends ScheduledTask {
   public final AutoHypixel autoHypixel;
   public final String text;

   @Override
   public void tick() {
   }

   public DelayedChatTask(AutoHypixel autoHypixel, int delay, TaskTiming timing, String text) {
      super(delay, timing);
      this.autoHypixel = autoHypixel;
      this.text = text;
   }

   @Override
   public void execute() {
      AutoHypixel.handleAutoHypixel(this.autoHypixel, new C01PacketChatMessage(this.text));
   }
}
