package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public abstract class PositionedSound implements ISound {
   public boolean repeat;
   public final ResourceLocation positionedSoundLocation;
   public ISound.AttenuationType attenuationType;
   public int repeatDelay;
   public float pitch;
   public float xPosF;
   public float zPosF;
   public float yPosF;
   public float volume = 1.0F;

   @Override
   public ISound.AttenuationType getAttenuationType() {
      return this.attenuationType;
   }

   @Override
   public float getYPosF() {
      return this.yPosF;
   }

   @Override
   public float getPitch() {
      return this.pitch;
   }

   @Override
   public int getRepeatDelay() {
      return this.repeatDelay;
   }

   @Override
   public float getZPosF() {
      return this.zPosF;
   }

   @Override
   public float getVolume() {
      return this.volume;
   }

   public PositionedSound(ResourceLocation positionedSoundLocation) {
      this.pitch = 1.0F;
      this.repeat = false;
      this.repeatDelay = 0;
      this.attenuationType = ISound.AttenuationType.LINEAR;
      this.positionedSoundLocation = positionedSoundLocation;
   }

   @Override
   public ResourceLocation getSoundLocation() {
      return this.positionedSoundLocation;
   }

   @Override
   public boolean canRepeat() {
      return this.repeat;
   }

   @Override
   public float getXPosF() {
      return this.xPosF;
   }
}
