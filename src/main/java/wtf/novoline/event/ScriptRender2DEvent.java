package wtf.novoline.event;

import net.minecraft.client.gui.ScaledResolution;

public class ScriptRender2DEvent implements Event {
   private final ScaledResolution scaledResolution;
   private final float partialTicks;

   @ScriptApi
   public float getPartialTicks() {
      return this.partialTicks;
   }

   public ScriptRender2DEvent(ScaledResolution scaledResolution, float partialTicks) {
      this.scaledResolution = scaledResolution;
      this.partialTicks = partialTicks;
   }

   @ScriptApi
   public ScaledResolution getResolution() {
      return this.scaledResolution;
   }
}
