package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import java.util.List;

public class SoundList {
   private final List<SoundList.SoundEntry> soundList = Lists.<SoundList.SoundEntry>newArrayList();
   private SoundCategory category;
   private boolean replaceExisting;

   public void setReplaceExisting(boolean flag) {
      this.replaceExisting = flag;
   }

   public List<SoundList.SoundEntry> getSoundList() {
      return this.soundList;
   }

   public void setSoundCategory(SoundCategory soundCategory) {
      this.category = soundCategory;
   }

   public boolean canReplaceExisting() {
      return this.replaceExisting;
   }

   public SoundCategory getSoundCategory() {
      return this.category;
   }

   public static class SoundEntry {
      private String name;
      private boolean streaming;
      private SoundList.SoundEntry.Type type;
      private float volume = 1.0F;
      private int weight;
      private float pitch = 1.0F;

      public String getSoundEntryName() {
         return this.name;
      }

      public boolean isStreaming() {
         return this.streaming;
      }

      public void setStreaming(boolean flag) {
         this.streaming = flag;
      }

      public void setSoundEntryVolume(float f) {
         this.volume = f;
      }

      public float getSoundEntryVolume() {
         return this.volume;
      }

      public void setSoundEntryName(String string) {
         this.name = string;
      }

      public void setSoundEntryPitch(float f) {
         this.pitch = f;
      }

      public float getSoundEntryPitch() {
         return this.pitch;
      }

      public SoundEntry() {
         this.weight = 1;
         this.type = SoundList.SoundEntry.Type.FILE;
         this.streaming = false;
      }

      public void setSoundEntryType(SoundList.SoundEntry.Type type) {
         this.type = type;
      }

      public int getSoundEntryWeight() {
         return this.weight;
      }

      public SoundList.SoundEntry.Type getSoundEntryType() {
         return this.type;
      }

      public void setSoundEntryWeight(int n) {
         this.weight = n;
      }

      public static enum Type {
         FILE("file"),
         SOUND_EVENT("event");

         private final String name2;

         public static SoundList.SoundEntry.Type getType(String string) {
            for (SoundList.SoundEntry.Type type : values()) {
               if (type.name2.equals(string)) {
                  return type;
               }
            }

            return null;
         }

         private Type(String name2) {
            this.name2 = name2;
         }
      }
   }
}
