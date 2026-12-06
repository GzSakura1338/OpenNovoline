package net.optifine.shaders;

import wtf.novoline.utils.Vec3d;
import java.util.Iterator;
import net.minecraft.util.BlockPos;
import net.optifine.BlockPosM;

public class Iterator3d implements Iterator<BlockPos> {
   private int kZ;
   private int kY;
   private static final int AXIS_X = 0;
   private static final int AXIS_Y = 1;
   private BlockPosM blockPos = new BlockPosM(0, 0, 0);
   private int kX;
   private static final int AXIS_Z = 2;
   private IteratorAxis iteratorAxis;
   private int axis = 0;

   private BlockPos reverseCoord(BlockPos blockPos, boolean flag, boolean flag2, boolean flag3) {
      if (flag) {
         blockPos = new BlockPos(-blockPos.getX(), blockPos.getY(), blockPos.getZ());
      }

      if (flag2) {
         blockPos = new BlockPos(blockPos.getX(), -blockPos.getY(), blockPos.getZ());
      }

      if (flag3) {
         blockPos = new BlockPos(blockPos.getX(), blockPos.getY(), -blockPos.getZ());
      }

      return blockPos;
   }

   public void remove() {
      throw new RuntimeException("Not supported");
   }

   public boolean hasNext() {
      return this.iteratorAxis.hasNext();
   }

   public Iterator3d(BlockPos blockPos, BlockPos blockPos3, int n, int n2) {
      boolean flag = blockPos.getX() > blockPos3.getX();
      boolean flag2 = blockPos.getY() > blockPos3.getY();
      boolean flag3 = blockPos.getZ() > blockPos3.getZ();
      blockPos = this.reverseCoord(blockPos, flag, flag2, flag3);
      blockPos3 = this.reverseCoord(blockPos3, flag, flag2, flag3);
      this.kX = flag ? -1 : 1;
      this.kY = flag2 ? -1 : 1;
      this.kZ = flag3 ? -1 : 1;
      Vec3d vec3d = new Vec3d(blockPos3.getX() - blockPos.getX(), blockPos3.getY() - blockPos.getY(), blockPos3.getZ() - blockPos.getZ());
      Vec3d vec3d2 = vec3d.getVec3d();
      Vec3d vec3d3 = new Vec3d(1.0, 0.0, 0.0);
      double d = vec3d2.calculateAmount3(vec3d3);
      double d2 = Math.abs(d);
      Vec3d vec3d4 = new Vec3d(0.0, 1.0, 0.0);
      double d3 = vec3d2.calculateAmount3(vec3d4);
      double d4 = Math.abs(d3);
      Vec3d vec3d5 = new Vec3d(0.0, 0.0, 1.0);
      double d5 = vec3d2.calculateAmount3(vec3d5);
      double d6 = Math.abs(d5);
      if (d6 >= d4 && d6 >= d2) {
         this.axis = 2;
         BlockPos blockPos4 = new BlockPos(blockPos.getZ(), blockPos.getY() - n, blockPos.getX() - n2);
         BlockPos blockPos5 = new BlockPos(blockPos3.getZ(), blockPos.getY() + n + 1, blockPos.getX() + n2 + 1);
         int n3 = blockPos3.getZ() - blockPos.getZ();
         double d7 = (blockPos3.getY() - blockPos.getY()) / (1.0 * n3);
         double d8 = (blockPos3.getX() - blockPos.getX()) / (1.0 * n3);
         this.iteratorAxis = new IteratorAxis(blockPos4, blockPos5, d7, d8);
      } else if (d4 >= d2 && d4 >= d6) {
         this.axis = 1;
         BlockPos blockPos6 = new BlockPos(blockPos.getY(), blockPos.getX() - n, blockPos.getZ() - n2);
         BlockPos blockPos7 = new BlockPos(blockPos3.getY(), blockPos.getX() + n + 1, blockPos.getZ() + n2 + 1);
         int n4 = blockPos3.getY() - blockPos.getY();
         double d9 = (blockPos3.getX() - blockPos.getX()) / (1.0 * n4);
         double d10 = (blockPos3.getZ() - blockPos.getZ()) / (1.0 * n4);
         this.iteratorAxis = new IteratorAxis(blockPos6, blockPos7, d9, d10);
      } else {
         this.axis = 0;
         BlockPos blockPos8 = new BlockPos(blockPos.getX(), blockPos.getY() - n, blockPos.getZ() - n2);
         BlockPos blockPos9 = new BlockPos(blockPos3.getX(), blockPos.getY() + n + 1, blockPos.getZ() + n2 + 1);
         int n5 = blockPos3.getX() - blockPos.getX();
         double d11 = (blockPos3.getY() - blockPos.getY()) / (1.0 * n5);
         double d12 = (blockPos3.getZ() - blockPos.getZ()) / (1.0 * n5);
         this.iteratorAxis = new IteratorAxis(blockPos8, blockPos9, d11, d12);
      }
   }

   public BlockPos next() {
      BlockPos blockPos = this.iteratorAxis.next();
      boolean flag = false;
      switch (this.axis) {
         case 0:
            this.blockPos.setXyz(blockPos.getX() * this.kX, blockPos.getY() * this.kY, blockPos.getZ() * this.kZ);
            return this.blockPos;
         case 1:
            this.blockPos.setXyz(blockPos.getY() * this.kX, blockPos.getX() * this.kY, blockPos.getZ() * this.kZ);
            return this.blockPos;
         case 2:
            this.blockPos.setXyz(blockPos.getZ() * this.kX, blockPos.getY() * this.kY, blockPos.getX() * this.kZ);
            return this.blockPos;
         default:
            this.blockPos.setXyz(blockPos.getX() * this.kX, blockPos.getY() * this.kY, blockPos.getZ() * this.kZ);
            return this.blockPos;
      }
   }

   public static void main(String[] stringArray) {
      BlockPos blockPos2 = new BlockPos(10, 20, 30);
      BlockPos blockPos3 = new BlockPos(30, 40, 20);
      Iterator3d iterator3d = new Iterator3d(blockPos2, blockPos3, 1, 1);

      while (iterator3d.hasNext()) {
         BlockPos blockPos = iterator3d.next();
         System.out.println("" + blockPos);
      }
   }
}
