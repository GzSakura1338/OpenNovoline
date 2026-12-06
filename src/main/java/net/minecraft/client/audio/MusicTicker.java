package net.minecraft.client.audio;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ITickable;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

public class MusicTicker implements ITickable {
   private final Random rand = new Random();
   private int timeUntilNextMusic = 100;
   private final Minecraft mc;
   private ISound currentMusic;

   public MusicTicker(Minecraft mc) {
      this.mc = mc;
   }

   public void stopMusic() {
      if (this.currentMusic != null) {
         this.mc.getSoundHandler().stopSound(this.currentMusic);
         this.currentMusic = null;
         this.timeUntilNextMusic = 0;
      }
   }

   @Override
   public void update() {
      MusicTicker.MusicType ambientMusicType = this.mc.getAmbientMusicType();
      if (this.currentMusic != null) {
         if (!ambientMusicType.getMusicLocation().equals(this.currentMusic.getSoundLocation())) {
            this.mc.getSoundHandler().stopSound(this.currentMusic);
            this.timeUntilNextMusic = MathHelper.getRandomIntegerInRange(this.rand, 0, ambientMusicType.getMinDelay() / 2);
         }

         if (!this.mc.getSoundHandler().isSoundPlaying(this.currentMusic)) {
            this.currentMusic = null;
            this.timeUntilNextMusic = Math.min(MathHelper.getRandomIntegerInRange(this.rand, ambientMusicType.getMinDelay(), ambientMusicType.getMaxDelay()), this.timeUntilNextMusic);
         }
      }

      if (this.currentMusic == null && this.timeUntilNextMusic-- <= 0) {
         this.playMusic(ambientMusicType);
      }
   }

   public void playMusic(MusicTicker.MusicType musicType) {
      this.currentMusic = PositionedSoundRecord.create(musicType.getMusicLocation());
      this.mc.getSoundHandler().playSound(this.currentMusic);
      this.timeUntilNextMusic = Integer.MAX_VALUE;
   }

   public static enum MusicType {
      MENU(new ResourceLocation("minecraft:music.menu"), 20, 600),
      GAME(new ResourceLocation("minecraft:music.game"), 12000, 24000),
      CREATIVE(new ResourceLocation("minecraft:music.game.creative"), 1200, 3600),
      CREDITS(new ResourceLocation("minecraft:music.game.end.credits"), Integer.MAX_VALUE, Integer.MAX_VALUE),
      NETHER(new ResourceLocation("minecraft:music.game.nether"), 1200, 3600),
      END_BOSS(new ResourceLocation("minecraft:music.game.end.dragon"), 0, 0),
      END(new ResourceLocation("minecraft:music.game.end"), 6000, 24000);

      private final int maxDelay;
      private final ResourceLocation musicLocation;
      private final int minDelay;

      public int getMaxDelay() {
         return this.maxDelay;
      }

      public int getMinDelay() {
         return this.minDelay;
      }

      private MusicType(ResourceLocation musicLocation, int minDelay, int maxDelay) {
         this.musicLocation = musicLocation;
         this.minDelay = minDelay;
         this.maxDelay = maxDelay;
      }

      public ResourceLocation getMusicLocation() {
         return this.musicLocation;
      }
   }
}
