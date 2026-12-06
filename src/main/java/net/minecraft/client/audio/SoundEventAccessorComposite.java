package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.util.ResourceLocation;

public class SoundEventAccessorComposite implements ISoundEventAccessor<SoundPoolEntry> {
   private double eventPitch;
   private final ResourceLocation soundLocation;
   private final List<ISoundEventAccessor<SoundPoolEntry>> soundPool = Lists.<ISoundEventAccessor<SoundPoolEntry>>newArrayList();
   private final SoundCategory category;
   private final Random rnd = new Random();
   private double eventVolume;

   @Override
   public int getWeight() {
      int n = 0;

      for (ISoundEventAccessor iSoundEventAccessor : this.soundPool) {
         n += iSoundEventAccessor.getWeight();
      }

      return n;
   }

   public void addSoundToEventPool(ISoundEventAccessor<SoundPoolEntry> iSoundEventAccessor) {
      this.soundPool.add(iSoundEventAccessor);
   }

   public ResourceLocation getSoundEventLocation() {
      return this.soundLocation;
   }

   public SoundEventAccessorComposite(ResourceLocation soundLocation, double eventPitch, double eventVolume, SoundCategory category) {
      this.soundLocation = soundLocation;
      this.eventVolume = eventVolume;
      this.eventPitch = eventPitch;
      this.category = category;
   }

   public SoundPoolEntry cloneEntry() {
      int weight = this.getWeight();
      if (!this.soundPool.isEmpty() && weight != 0) {
         int n = this.rnd.nextInt(weight);

         for (ISoundEventAccessor iSoundEventAccessor : this.soundPool) {
            n -= iSoundEventAccessor.getWeight();
            if (n < 0) {
               SoundPoolEntry soundPoolEntry = (SoundPoolEntry)iSoundEventAccessor.cloneEntry();
               soundPoolEntry.setPitch(soundPoolEntry.getPitch() * this.eventPitch);
               soundPoolEntry.setVolume(soundPoolEntry.getVolume() * this.eventVolume);
               return soundPoolEntry;
            }
         }
      }

      return SoundHandler.missing_sound;
   }

   public SoundCategory getSoundCategory() {
      return this.category;
   }
}
