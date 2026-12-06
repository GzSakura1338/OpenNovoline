package wtf.novoline.gui.alt.preview;

import net.minecraft.util.BlockPos;
import net.minecraft.world.WorldProvider;

public class FakeWorldProvider extends WorldProvider {
   @Override
   public BlockPos getSpawnCoordinate() {
      return new BlockPos(0, 64, 0);
   }

   @Override
   public boolean isSurfaceWorld() {
      return true;
   }

   @Override
   public boolean doesXZShowFog(int n, int n2) {
      return false;
   }

   @Override
   public String getInternalNameSuffix() {
      return null;
   }

   @Override
   public boolean canCoordinateBeSpawn(int n, int n2) {
      return true;
   }

   @Override
   public int getAverageGroundLevel() {
      return 63;
   }

   @Override
   public void generateLightBrightnessTable() {
   }

   @Override
   public boolean canRespawnHere() {
      return true;
   }

   @Override
   public String getDimensionName() {
      return "";
   }

   @Override
   public boolean isSkyColored() {
      return true;
   }
}
