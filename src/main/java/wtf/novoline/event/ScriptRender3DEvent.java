package wtf.novoline.event;

public class ScriptRender3DEvent implements Event {
   private final float floatValue;

   public ScriptRender3DEvent(float floatValue) {
      this.floatValue = floatValue;
   }

   @ScriptApi
   public float getPartialTicks() {
      return this.floatValue;
   }
}
