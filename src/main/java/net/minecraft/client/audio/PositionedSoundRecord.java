package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public class PositionedSoundRecord extends PositionedSound {
   public PositionedSoundRecord(ResourceLocation positionedSoundLocation, float volume, float pitch, float xPosF, float yPosF, float zPosF) {
      this(positionedSoundLocation, volume, pitch, false, 0, ISound.AttenuationType.LINEAR, xPosF, yPosF, zPosF);
   }

   public static PositionedSoundRecord create(ResourceLocation resourceLocation) {
      return new PositionedSoundRecord(resourceLocation, 1.0F, 1.0F, false, 0, ISound.AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
   }

   public static PositionedSoundRecord create(ResourceLocation resourceLocation, float f, float f2, float f3) {
      return new PositionedSoundRecord(resourceLocation, 4.0F, 1.0F, false, 0, ISound.AttenuationType.LINEAR, f, f2, f3);
   }

   public static PositionedSoundRecord create(ResourceLocation resourceLocation, float f) {
      return new PositionedSoundRecord(resourceLocation, 0.25F, f, false, 0, ISound.AttenuationType.NONE, 0.0F, 0.0F, 0.0F);
   }

   private PositionedSoundRecord(
      ResourceLocation positionedSoundLocation, float volume, float pitch, boolean repeat, int repeatDelay, ISound.AttenuationType attenuationType, float xPosF, float yPosF, float zPosF
   ) {
      super(positionedSoundLocation);
      this.volume = volume;
      this.pitch = pitch;
      this.xPosF = xPosF;
      this.yPosF = yPosF;
      this.zPosF = zPosF;
      this.repeat = repeat;
      this.repeatDelay = repeatDelay;
      this.attenuationType = attenuationType;
   }
}
