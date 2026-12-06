package wtf.novoline.script.api;

import net.minecraft.client.Minecraft;
import wtf.novoline.event.ScriptApi;

public class GameApi {
   @ScriptApi
   public void setTimer(float f) {
      Minecraft.getMinecraft().timer.timerSpeed = f;
   }
}
