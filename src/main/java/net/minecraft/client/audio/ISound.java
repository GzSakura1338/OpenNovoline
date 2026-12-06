package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public interface ISound {
   float getVolume();

   float getZPosF();

   float getXPosF();

   float getYPosF();

   ResourceLocation getSoundLocation();

   float getPitch();

   boolean canRepeat();

   int getRepeatDelay();

   ISound.AttenuationType getAttenuationType();

   public static enum AttenuationType {
      NONE(0),
      LINEAR(2);

      private final int type;

      private AttenuationType(int type) {
         this.type = type;
      }

      public int getTypeInt() {
         return this.type;
      }
   }
}
