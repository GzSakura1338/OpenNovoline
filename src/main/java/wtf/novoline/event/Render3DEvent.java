package wtf.novoline.event;

public class Render3DEvent implements Event {
   private final float partialTicks;

   public Render3DEvent(float f) {
      ScriptRender3DEvent scriptRender3DEvent = new ScriptRender3DEvent(f);
      EventBus.post(scriptRender3DEvent);
      this.partialTicks = scriptRender3DEvent.getPartialTicks();
   }

   public float getPartialTicks() {
      return this.partialTicks;
   }
}
