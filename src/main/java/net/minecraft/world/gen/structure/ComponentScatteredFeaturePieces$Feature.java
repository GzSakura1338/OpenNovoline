package net.minecraft.world.gen.structure;

import java.util.Random;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class ComponentScatteredFeaturePieces$Feature extends StructureComponent {
   public int averageGroundLevel = -1;
   public int scatteredFeatureSizeZ;
   public int scatteredFeatureSizeX;
   public int scatteredFeatureSizeY;

   @Override
   public void writeStructureToNBT(NBTTagCompound nbtTagCompound) {
      nbtTagCompound.setInteger("Width", this.scatteredFeatureSizeX);
      nbtTagCompound.setInteger("Height", this.scatteredFeatureSizeY);
      nbtTagCompound.setInteger("Depth", this.scatteredFeatureSizeZ);
      nbtTagCompound.setInteger("HPos", this.averageGroundLevel);
   }

   public ComponentScatteredFeaturePieces$Feature() {
   }

   public boolean updateAverageGroundLevel(World world, StructureBoundingBox structureBoundingBox, int n) {
      if (this.averageGroundLevel >= 0) {
         return true;
      } else {
         int n2 = 0;
         int n3 = 0;
         BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();

         for (int i = this.boundingBox.minZ; i <= this.boundingBox.maxZ; i++) {
            for (int j = this.boundingBox.minX; j <= this.boundingBox.maxX; j++) {
               mutableBlockPos.set(j, 64, i);
               if (structureBoundingBox.isVecInside(mutableBlockPos)) {
                  n2 += Math.max(world.getTopSolidOrLiquidBlock(mutableBlockPos).getY(), world.provider.getAverageGroundLevel());
                  n3++;
               }
            }
         }

         if (n3 == 0) {
            return false;
         } else {
            this.averageGroundLevel = n2 / n3;
            this.boundingBox.offset(0, this.averageGroundLevel - this.boundingBox.minY + n, 0);
            return true;
         }
      }
   }

   public ComponentScatteredFeaturePieces$Feature(Random random, int n, int n2, int n3, int n4, int n5, int n6) {
      super(0);
      this.scatteredFeatureSizeX = n4;
      this.scatteredFeatureSizeY = n5;
      this.scatteredFeatureSizeZ = n6;
      this.coordBaseMode = EnumFacing.Plane.HORIZONTAL.random(random);
      switch (this.coordBaseMode) {
         case NORTH:
         case SOUTH:
            this.boundingBox = new StructureBoundingBox(n, n2, n3, n + n4 - 1, n2 + n5 - 1, n3 + n6 - 1);
            break;
         default:
            this.boundingBox = new StructureBoundingBox(n, n2, n3, n + n6 - 1, n2 + n5 - 1, n3 + n4 - 1);
      }
   }

   @Override
   public void readStructureFromNBT(NBTTagCompound nbtTagCompound) {
      this.scatteredFeatureSizeX = nbtTagCompound.getInteger("Width");
      this.scatteredFeatureSizeY = nbtTagCompound.getInteger("Height");
      this.scatteredFeatureSizeZ = nbtTagCompound.getInteger("Depth");
      this.averageGroundLevel = nbtTagCompound.getInteger("HPos");
   }
}
