package net.minecraft.world;

import net.minecraft.profiler.Profiler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.village.VillageCollection;
import net.minecraft.world.border.IBorderListener;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.storage.DerivedWorldInfo;
import net.minecraft.world.storage.ISaveHandler;

public class WorldServerMulti extends WorldServer {
   private WorldServer delegate;

   public WorldServerMulti(MinecraftServer minecraftServer, ISaveHandler saveHandler, int n, WorldServer worldServer, Profiler theProfiler) {
      super(minecraftServer, saveHandler, new DerivedWorldInfo(worldServer.getWorldInfo()), n, theProfiler);
      this.delegate = worldServer;
      worldServer.getWorldBorder().addListener(new IBorderListener() {
         @Override
         public void onSizeChanged(WorldBorder worldBorder, double d) {
            WorldServerMulti.this.getWorldBorder().setTransition(d);
         }

         @Override
         public void onWarningDistanceChanged(WorldBorder worldBorder2, int n2) {
            WorldServerMulti.this.getWorldBorder().setWarningDistance(n2);
         }

         @Override
         public void onDamageAmountChanged(WorldBorder worldBorder3, double d2) {
            WorldServerMulti.this.getWorldBorder().setDamageAmount(d2);
         }

         @Override
         public void onDamageBufferChanged(WorldBorder worldBorder4, double d3) {
            WorldServerMulti.this.getWorldBorder().setDamageBuffer(d3);
         }

         @Override
         public void onCenterChanged(WorldBorder worldBorder5, double d4, double d5) {
            WorldServerMulti.this.getWorldBorder().setCenter(d4, d5);
         }

         @Override
         public void onTransitionStarted(WorldBorder worldBorder6, double d6, double d7, long l) {
            WorldServerMulti.this.getWorldBorder().setTransition(d6, d7, l);
         }

         @Override
         public void onWarningTimeChanged(WorldBorder worldBorder7, int n3) {
            WorldServerMulti.this.getWorldBorder().setWarningTime(n3);
         }
      });
   }

   @Override
   public World init() {
      this.mapStorage = this.delegate.getMapStorage();
      this.worldScoreboard = this.delegate.getScoreboard();
      String string = VillageCollection.fileNameForProvider(this.provider);
      VillageCollection villageCollection = (VillageCollection)this.mapStorage.loadData(VillageCollection.class, string);
      if (villageCollection == null) {
         this.villageCollectionObj = new VillageCollection(this);
         this.mapStorage.setData(string, this.villageCollectionObj);
      } else {
         this.villageCollectionObj = villageCollection;
         this.villageCollectionObj.setWorldsForAll(this);
      }

      return this;
   }

   @Override
   public void saveLevel() throws MinecraftException {
   }
}
