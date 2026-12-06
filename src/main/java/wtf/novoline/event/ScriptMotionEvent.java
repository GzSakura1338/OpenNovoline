package wtf.novoline.event;

public class ScriptMotionEvent implements Event {
   private double doubleValue;
   private boolean flag;
   private float floatValue;
   private float floatValue2;
   private double doubleValue2;
   private EventState eventState;
   private double doubleValue3;

   @ScriptApi
   public void setOnGround(boolean flag) {
      this.flag = flag;
   }

   @ScriptApi
   public boolean isOnGround() {
      return this.flag;
   }

   @ScriptApi
   public void setX(double d) {
      this.doubleValue2 = d;
   }

   @ScriptApi
   public double getX() {
      return this.doubleValue2;
   }

   @ScriptApi
   public void setPitch(float f) {
      this.floatValue = f;
   }

   @ScriptApi
   public void setState(EventState eventState) {
      this.eventState = eventState;
   }

   @ScriptApi
   public void setYaw(float f) {
      this.floatValue2 = f;
   }

   @ScriptApi
   public double getZ() {
      return this.doubleValue3;
   }

   public ScriptMotionEvent(EventState eventState) {
      this.eventState = eventState;
   }

   @ScriptApi
   public double getY() {
      return this.doubleValue;
   }

   @ScriptApi
   public void setZ(double d) {
      this.doubleValue3 = d;
   }

   @ScriptApi
   public EventState getState() {
      return this.eventState;
   }

   public ScriptMotionEvent(double doubleValue2, double doubleValue, double doubleValue3, float floatValue2, float floatValue, boolean flag, EventState eventState) {
      this.doubleValue2 = doubleValue2;
      this.doubleValue = doubleValue;
      this.doubleValue3 = doubleValue3;
      this.floatValue2 = floatValue2;
      this.floatValue = floatValue;
      this.flag = flag;
      this.eventState = eventState;
   }

   @ScriptApi
   public float getPitch() {
      return this.floatValue;
   }

   @ScriptApi
   public void setY(double d) {
      this.doubleValue = d;
   }

   @ScriptApi
   public float getYaw() {
      return this.floatValue2;
   }
}
