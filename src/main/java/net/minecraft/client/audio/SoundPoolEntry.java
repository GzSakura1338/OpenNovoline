package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public class SoundPoolEntry {
   private double pitch;
   private final boolean streamingSound;
   private final ResourceLocation location;
   private double volume;

   public double getPitch() {
      return this.pitch;
   }

   public void setPitch(double d) {
      this.pitch = d;
   }

   public SoundPoolEntry(SoundPoolEntry soundPoolEntry) {
      this.location = soundPoolEntry.location;
      this.pitch = soundPoolEntry.pitch;
      this.volume = soundPoolEntry.volume;
      this.streamingSound = soundPoolEntry.streamingSound;
   }

   public void setVolume(double d) {
      this.volume = d;
   }

   public SoundPoolEntry(ResourceLocation location, double pitch, double volume, boolean streamingSound) {
      this.location = location;
      this.pitch = pitch;
      this.volume = volume;
      this.streamingSound = streamingSound;
   }

   public boolean isStreamingSound() {
      return this.streamingSound;
   }

   public ResourceLocation getSoundPoolEntryLocation() {
      return this.location;
   }

   public double getVolume() {
      return this.volume;
   }
}
