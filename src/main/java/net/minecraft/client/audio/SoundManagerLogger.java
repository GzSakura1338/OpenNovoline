package net.minecraft.client.audio;

import net.minecraft.client.audio.SoundManager;
import paulscode.sound.SoundSystemLogger;

public class SoundManagerLogger extends SoundSystemLogger {
   public final SoundManager soundManager;

   public SoundManagerLogger(SoundManager soundManager) {
      this.soundManager = soundManager;
   }

   @Override
   public void importantMessage(String string, int n) {
      if (!string.isEmpty()) {
         SoundManager.createLogger().warn(string);
      }
   }

   @Override
   public void errorMessage(String string, String string2, int n) {
      if (!string2.isEmpty()) {
         SoundManager.createLogger().error("Error in class '" + string + "'");
         SoundManager.createLogger().error(string2);
      }
   }

   @Override
   public void message(String string, int n) {
      if (!string.isEmpty()) {
         SoundManager.createLogger().info(string);
      }
   }
}
