package net.optifine;

import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.src.Config;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.ISaveHandler;
import net.minecraft.world.storage.WorldInfo;
import net.optifine.ClearWater;

public class WorldServerOF extends WorldServer {
   private MinecraftServer minecraftServer;

   @Override
   public void updateWeather() {
      if (!Config.isWeatherEnabled()) {
         this.run();
      }

      super.updateWeather();
   }

   private void run() {
      if (this.worldInfo.isRaining() || this.worldInfo.isThundering()) {
         this.worldInfo.setRainTime(0);
         this.worldInfo.setRaining(false);
         this.setRainStrength(0.0F);
         this.worldInfo.setThunderTime(0);
         this.worldInfo.setThundering(false);
         this.setThunderStrength(0.0F);
         this.minecraftServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(2, 0.0F));
         this.minecraftServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(7, 0.0F));
         this.minecraftServer.getConfigurationManager().sendPacketToAllPlayers(new S2BPacketChangeGameState(8, 0.0F));
      }
   }

   private void run2() {
      if (this.worldInfo.getGameType().getID() == 1) {
         long worldTime = this.getWorldTime();
         long l = worldTime % 24000L;
         if (Config.isEnabled7()) {
            if (l <= 1000L) {
               this.setWorldTime(worldTime - l + 1001L);
            }

            if (l >= 11000L) {
               this.setWorldTime(worldTime - l + 24001L);
            }
         }

         if (Config.isEnabled12()) {
            if (l <= 14000L) {
               this.setWorldTime(worldTime - l + 14001L);
            }

            if (l >= 22000L) {
               this.setWorldTime(worldTime - l + 24000L + 14001L);
            }
         }
      }
   }

   public WorldServerOF(MinecraftServer minecraftServer, ISaveHandler saveHandler, WorldInfo worldInfo, int n, Profiler theProfiler) {
      super(minecraftServer, saveHandler, worldInfo, n, theProfiler);
      this.minecraftServer = minecraftServer;
   }

   @Override
   public void tick() {
      super.tick();
      if (!Config.isEnabled13()) {
         this.run2();
      }

      if (Config.waterOpacityChanged) {
         Config.waterOpacityChanged = false;
         ClearWater.updateWaterOpacity(Config.getGameSettings(), this);
      }
   }
}
