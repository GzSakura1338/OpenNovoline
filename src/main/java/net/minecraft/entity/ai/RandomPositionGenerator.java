package net.minecraft.entity.ai;

import wtf.novoline.utils.Vec3d;
import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;

public class RandomPositionGenerator {
   private static Vec3d staticVector = new Vec3d(0.0, 0.0, 0.0);

   private static Vec3d findRandomTargetBlock(EntityCreature entityCreature, int n, int n2, Vec3d vec3d) {
      Random rng = entityCreature.getRNG();
      boolean flag = false;
      int n3 = 0;
      int n4 = 0;
      int n5 = 0;
      float f = -99999.0F;
      boolean flag2;
      if (entityCreature.hasHome()) {
         double d = entityCreature.getHomePosition()
               .distanceSq(MathHelper.floor_double(entityCreature.posX), MathHelper.floor_double(entityCreature.posY), MathHelper.floor_double(entityCreature.posZ))
            + 4.0;
         double d2 = entityCreature.getMaximumHomeDistance() + n;
         flag2 = d < d2 * d2;
      } else {
         flag2 = false;
      }

      for (int i = 0; i < 10; i++) {
         int n6 = rng.nextInt(2 * n + 1) - n;
         int n7 = rng.nextInt(2 * n2 + 1) - n2;
         int n8 = rng.nextInt(2 * n + 1) - n;
         if (vec3d == null || n6 * vec3d.doubleValue + n8 * vec3d.doubleValue2 >= 0.0) {
            if (entityCreature.hasHome() && n > 1) {
               BlockPos homePosition = entityCreature.getHomePosition();
               if (entityCreature.posX > homePosition.getX()) {
                  n6 -= rng.nextInt(n / 2);
               } else {
                  n6 += rng.nextInt(n / 2);
               }

               if (entityCreature.posZ > homePosition.getZ()) {
                  n8 -= rng.nextInt(n / 2);
               } else {
                  n8 += rng.nextInt(n / 2);
               }
            }

            n6 += MathHelper.floor_double(entityCreature.posX);
            n7 += MathHelper.floor_double(entityCreature.posY);
            n8 += MathHelper.floor_double(entityCreature.posZ);
            BlockPos blockPos = new BlockPos(n6, n7, n8);
            if (!flag2 || entityCreature.isWithinHomeDistanceFromPosition(blockPos)) {
               float f2 = entityCreature.getBlockPathWeight(blockPos);
               if (f2 > f) {
                  f = f2;
                  n3 = n6;
                  n4 = n7;
                  n5 = n8;
                  flag = true;
               }
            }
         }
      }

      return flag ? new Vec3d(n3, n4, n5) : null;
   }

   public static Vec3d findRandomTargetBlockTowards(EntityCreature entityCreature, int n, int n2, Vec3d vec3d) {
      staticVector = vec3d.computeVec3d(entityCreature.posX, entityCreature.posY, entityCreature.posZ);
      return findRandomTargetBlock(entityCreature, n, n2, staticVector);
   }

   public static Vec3d findRandomTarget(EntityCreature entityCreature, int n, int n2) {
      return findRandomTargetBlock(entityCreature, n, n2, (Vec3d)null);
   }

   public static Vec3d findRandomTargetBlockAwayFrom(EntityCreature entityCreature, int n, int n2, Vec3d vec3d) {
      staticVector = new Vec3d(entityCreature.posX, entityCreature.posY, entityCreature.posZ).computeVec3d3(vec3d);
      return findRandomTargetBlock(entityCreature, n, n2, staticVector);
   }
}
