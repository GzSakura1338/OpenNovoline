package wtf.novoline.utils.task;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.util.ResourceLocation;
import wtf.novoline.command.FbCommand;
import wtf.novoline.utils.ScheduledTask;
import wtf.novoline.utils.TaskTiming;

public class OrbSoundTask extends ScheduledTask {
   public final FbCommand fbCommand;

   @Override
   public void tick() {
   }

   @Override
   public void execute() {
      Minecraft.getMinecraft()
         .getSoundHandler()
         .playSound(PositionedSoundRecord.create(new ResourceLocation("random.orb"), (float)ThreadLocalRandom.current().nextDouble(0.95, 1.0)));
   }

   public OrbSoundTask(FbCommand fbCommand, int delay, TaskTiming timing) {
      super(delay, timing);
      this.fbCommand = fbCommand;
   }
}
