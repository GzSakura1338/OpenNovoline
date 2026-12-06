package net.minecraft.util;

import wtf.novoline.event.SneakInputEvent;
import wtf.novoline.event.EventBus;

public class MovementInput {
   private float floatValue;
   private float floatValue2;
   private boolean flag;
   private boolean flag2;

   public boolean isEnabled2() {
      return this.flag;
   }

   public void updatePlayerMoveState() {
   }

   public float getAmount() {
      return this.floatValue;
   }

   public float getAmount2() {
      return this.floatValue2;
   }

   public void setState(boolean flag) {
      SneakInputEvent sneakInputEvent = new SneakInputEvent(flag);
      EventBus.post(sneakInputEvent);
      this.flag = sneakInputEvent.isSneaking();
   }

   public void setAmount2(float f) {
      this.floatValue = f;
   }

   public boolean isEnabled() {
      return this.flag2;
   }

   public void setState2(boolean flag) {
      this.flag2 = flag;
   }

   public void setAmount(float f) {
      this.floatValue2 = f;
   }
}
