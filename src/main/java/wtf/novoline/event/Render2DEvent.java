package wtf.novoline.event;

import net.minecraft.client.gui.ScaledResolution;

public class Render2DEvent implements Event {
   private final ScaledResolution scaledResolution;
   private final float partialTicks;

   public Render2DEvent(ScaledResolution scaledResolution, float f) {
      ScriptRender2DEvent scriptRender2DEvent = new ScriptRender2DEvent(scaledResolution, f);
      EventBus.post(scriptRender2DEvent);
      this.scaledResolution = scriptRender2DEvent.getResolution();
      this.partialTicks = scriptRender2DEvent.getPartialTicks();
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }

   public ScaledResolution getScaledResolution() {
      return this.scaledResolution;
   }
}
