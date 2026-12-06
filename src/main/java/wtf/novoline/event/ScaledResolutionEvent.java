package wtf.novoline.event;

import net.minecraft.client.gui.ScaledResolution;

public class ScaledResolutionEvent implements Event {
   private final ScaledResolution scaledResolution;
   private final float partialTicks;

   public ScaledResolution getScaledResolution() {
      return this.scaledResolution;
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public ScaledResolutionEvent(ScaledResolution scaledResolution, float partialTicks) {
      this.scaledResolution = scaledResolution;
      this.partialTicks = partialTicks;
   }
}
