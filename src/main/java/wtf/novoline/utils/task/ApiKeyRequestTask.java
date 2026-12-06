package wtf.novoline.utils.task;

import net.minecraft.network.play.client.C01PacketChatMessage;
import wtf.novoline.module.visuals.ClickGUI;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class ApiKeyRequestTask extends ScheduledTask {
   public final ClickGUI clickGUI;

   @Override
   public void execute() {
      ClickGUI.handleClickGUI(this.clickGUI, new C01PacketChatMessage("/api new"));
   }

   @Override
   public void tick() {
   }

   public ApiKeyRequestTask(ClickGUI clickGUI, int delay, TaskTiming timing) {
      super(delay, timing);
      this.clickGUI = clickGUI;
   }
}
