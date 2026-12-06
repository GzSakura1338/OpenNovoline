package wtf.novoline.utils;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.module.player.ScaffoldPlacer;

public final class RotationUtils {
   private static Minecraft minecraft = Minecraft.getMinecraft();

   public static float getInterpolatedYawTo(double d, double d2) {
      Minecraft minecraft2 = minecraft;
      double d3 = d - (minecraft2.thePlayer.lastTickPosX + (minecraft2.thePlayer.posX - minecraft2.thePlayer.lastTickPosX) * minecraft2.timer.elapsedPartialTicks);
      double d4 = d2 - (minecraft2.thePlayer.lastTickPosZ + (minecraft2.thePlayer.posZ - minecraft2.thePlayer.lastTickPosZ) * minecraft2.timer.elapsedPartialTicks);
      double d5 = (float)Math.sqrt(d3 * d3 + d4 * d4);
      return (float)(Math.atan2(d4, d3) * 180.0 / Math.PI) - 90.0F;
   }

   private RotationUtils() {
      throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
   }

   public static float applyGcd(float f) {
      int n = MathHelper.floor_float(minecraft.gameSettings.mouseSensitivity / 0.005F);
      float f2 = 0.005F * n;
      float f3 = f2 * f2 * f2 * 1.2F;
      return f - f % f3;
   }

   public static float getPitchChangeTo(Entity entity, double d) {
      double d2 = entity.posX - minecraft.thePlayer.posX;
      double d3 = entity.posZ - minecraft.thePlayer.posZ;
      double d4 = d - 2.2 + entity.getEyeHeight() - minecraft.thePlayer.posY;
      double d5 = (float)Math.sqrt(d2 * d2 + d3 * d3);
      double d6 = -Math.toDegrees(Math.atan(d4 / d5));
      return -MathHelper.wrapAngleTo180_float(minecraft.thePlayer.rotationPitch - (float)d6) - 2.5F;
   }

   public static float applyGcdDuplicate(float f) {
      int n = MathHelper.floor_float(minecraft.gameSettings.mouseSensitivity / 0.005F);
      float f2 = 0.005F * n;
      float f3 = f2 * f2 * f2 * 1.2F;
      return f - f % f3;
   }

   public static float[] getRotationsToBlock(BlockPos blockPos) {
      double d = blockPos.getX() - minecraft.thePlayer.posX;
      double d2 = blockPos.getY() - (minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight());
      double d3 = blockPos.getZ() - minecraft.thePlayer.posZ;
      double d4 = (float)Math.sqrt(d * d + d3 * d3);
      float f = (float)(Math.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d2, d4) * 180.0 / Math.PI));
      return new float[]{f, f2};
   }

   public static float[] getRotationsToFace(BlockPos blockPos, EnumFacing enumFacing) {
      double d = blockPos.getX() + 0.5 - minecraft.thePlayer.posX + enumFacing.getFrontOffsetX() / 2.0;
      double d2 = blockPos.getZ() + 0.5 - minecraft.thePlayer.posZ + enumFacing.getFrontOffsetZ() / 2.0;
      boolean flag = false;
      double d3 = minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight() - blockPos.getY();
      double d4 = (float)Math.sqrt(d * d + d2 * d2);
      float f = (float)(Math.atan2(d2, d) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(Math.atan2(d3, d4) * 180.0 / Math.PI);
      if (f < 0.0F) {
         f += 360.0F;
      }

      return new float[]{f, f2};
   }

   public static Vec3d getVectorForRotation(float f, float f2) {
      float f3 = MathHelper.calculateAmount2(Math.toRadians(-f2) - (float) Math.PI);
      float f4 = MathHelper.calculateAmount(Math.toRadians(-f2) - (float) Math.PI);
      float f5 = -MathHelper.calculateAmount2(Math.toRadians(-f));
      float f6 = MathHelper.calculateAmount(Math.toRadians(-f));
      return new Vec3d(f4 * f5, f6, f3 * f5);
   }

   public static float[] getRotationsToBlockFace(BlockPos blockPos) {
      EnumFacing enumFacing = Block.createEnumFacing(blockPos);
      double d = blockPos.getX() + 0.5 - minecraft.thePlayer.posX + enumFacing.getFrontOffsetX() / 2.0;
      double d2 = blockPos.getZ() + 0.5 - minecraft.thePlayer.posZ + enumFacing.getFrontOffsetZ() / 2.0;
      double d3 = minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight() - blockPos.getY();
      boolean flag = false;
      double d4 = (float)Math.sqrt(d * d + d2 * d2);
      float f = (float)(Math.atan2(d2, d) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(Math.atan2(d3, d4) * 180.0 / Math.PI);
      if (f < 0.0F) {
         f += 360.0F;
      }

      return new float[]{f, f2};
   }

   public static float getAngleDifference(float f, float f2) {
      float f3 = Math.abs(f - f2) % 360.0F;
      boolean flag = false;
      return f3 > 180.0F ? 360.0F - f3 : f3;
   }

   public static float[] getRotationsToPoint(double d, double d2, double d3) {
      EntityPlayerSP entityPlayerSP = minecraft.thePlayer;
      double d4 = d - entityPlayerSP.posX;
      double d5 = d2 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
      double d6 = d3 - entityPlayerSP.posZ;
      double d7 = (float)Math.sqrt(d4 * d4 + d6 * d6);
      float f = (float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI));
      return new float[]{f, f2};
   }

   public static float[] getRotationsToBlockCenter(int n, double d, int n2) {
      EntitySnowball entitySnowball = new EntitySnowball(minecraft.theWorld);
      entitySnowball.posX = n + 0.5;
      entitySnowball.posY = d + 0.5;
      entitySnowball.posZ = n2 + 0.5;
      return getRotationsToEntityCenter(entitySnowball);
   }

   public static float interpolateAngle(float f, float f2, float f3) {
      float f4 = f2 - f;
      boolean flag = false;

      while (f4 < -180.0F) {
         f4 += 360.0F;
      }

      while (f4 >= 180.0F) {
         f4 -= 360.0F;
      }

      return f + f3 * f4;
   }

   public static float[] getRotationsToXZY(double d, double d2, double d3) {
      double d4 = d - Minecraft.getMinecraft().thePlayer.posX;
      double d5 = d2 - Minecraft.getMinecraft().thePlayer.posZ;
      double d6 = d3 - Minecraft.getMinecraft().thePlayer.posY - 1.2;
      double d7 = (float)Math.sqrt(d4 * d4 + d5 * d5);
      float f = (float)(Math.atan2(d5, d4) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d6, d7) * 180.0 / Math.PI));
      return new float[]{f, f2};
   }

   public static float randomizePitch(float f) {
      return (float)(f > 87.0F ? f - ThreadLocalRandom.current().nextDouble(0.2, 0.5) : f + ThreadLocalRandom.current().nextDouble(0.5, 3.0));
   }

   public static float[] getRotationsToEntity(Entity entity) {
      if (entity == null) {
         return null;
      } else {
         EntityPlayerSP entityPlayerSP = minecraft.thePlayer;
         double d = entity.posX - entityPlayerSP.posX;
         double d2 = entity.posY + entity.getEyeHeight() * 0.9 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
         double d3 = entity.posZ - entityPlayerSP.posZ;
         double d4 = (float)Math.sqrt(d * d + d3 * d3);
         float f = (float)(Math.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
         float f2 = (float)(-(Math.atan2(d2, d4) * 180.0 / Math.PI));
         return new float[]{
            entityPlayerSP.rotationYaw + MathHelper.wrapAngleTo180_float(f - entityPlayerSP.rotationYaw),
            entityPlayerSP.rotationPitch + MathHelper.wrapAngleTo180_float(f2 - entityPlayerSP.rotationPitch)
         };
      }
   }

   public static float[] getRotationsToBody(EntityLivingBase entityLivingBase) {
      double d = entityLivingBase.posX;
      double d2 = entityLivingBase.posZ;
      double d3 = entityLivingBase.posY + entityLivingBase.getEyeHeight() / 2.0F;
      return getRotationsToXZY(d, d2, d3);
   }

   public static float wrapAngle(float f) {
      f %= 360.0F;
      boolean flag = false;
      if (f >= 180.0F) {
         f -= 360.0F;
      }

      if (f < -180.0F) {
         f += 360.0F;
      }

      return f;
   }

   public static float getYawChangeTo(double d, double d2) {
      EntityPlayerSP entityPlayerSP = minecraft.thePlayer;
      double d3 = d - entityPlayerSP.posX;
      double d4 = d2 - entityPlayerSP.posZ;
      int n = 80;
      double d5 = Math.toDegrees(Math.atan(d4 / d3));
      double d6;
      if (d4 < 0.0 && d3 < 0.0) {
         d6 = 90.0 + d5;
      } else if (d4 < 0.0 && d3 > 0.0) {
         d6 = -90.0 + d5;
      } else {
         d6 = Math.toDegrees(-Math.atan(d3 / d4));
      }

      return MathHelper.wrapAngleTo180_float(-(entityPlayerSP.rotationYaw - (float)d6));
   }

   public static float[] getHitVecOffset(BlockPos blockPos, EnumFacing enumFacing) {
      Vec3d vec3d = MathHelper.createVec3d(blockPos, enumFacing);
      float f = (float)(vec3d.doubleValue - blockPos.getX());
      float f2 = (float)(vec3d.doubleValue3 - blockPos.getY());
      float f3 = (float)(vec3d.doubleValue2 - blockPos.getZ());
      return new float[]{f, f2, f3};
   }

   public static Vec3d getEyePosition() {
      return new Vec3d(minecraft.thePlayer.posX, minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight(), minecraft.thePlayer.posZ);
   }

   public static float[] getRotationsToRelative(double d, double d2, double d3) {
      EntityPlayerSP entityPlayerSP = minecraft.thePlayer;
      double d4 = d - entityPlayerSP.posX;
      double d5 = d2 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
      double d6 = d3 - entityPlayerSP.posZ;
      double d7 = (float)Math.sqrt(d4 * d4 + d6 * d6);
      float f = (float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI));
      return new float[]{
         entityPlayerSP.rotationYaw + MathHelper.wrapAngleTo180_float(f - entityPlayerSP.rotationYaw),
         entityPlayerSP.rotationPitch + MathHelper.wrapAngleTo180_float(f2 - entityPlayerSP.rotationPitch)
      };
   }

   public static float[] applyGcd(float f, float f2) {
      int n = MathHelper.floor_float(minecraft.gameSettings.mouseSensitivity / 0.005F);
      float f3 = 0.005F * n;
      float f4 = f3 * f3 * f3 * 1.2F;
      return new float[]{f - f % f4, f2 - f2 % f4};
   }

   public static float[] getHitVecOffset(BlockPos blockPos) {
      EnumFacing enumFacing = Block.createEnumFacing(blockPos);
      Vec3d vec3d = MathHelper.createVec3d(blockPos, enumFacing);
      float f = (float)(vec3d.doubleValue - blockPos.getX());
      float f2 = (float)(vec3d.doubleValue3 - blockPos.getY());
      float f3 = (float)(vec3d.doubleValue2 - blockPos.getZ());
      return new float[]{f, f2, f3};
   }

   public static float[] getRotationsToBlockCenter(ScaffoldPlacer scaffoldPlacer) {
      EntitySnowball entitySnowball = new EntitySnowball(minecraft.theWorld);
      entitySnowball.posX = scaffoldPlacer.getBlockPos().getX() + 0.5;
      entitySnowball.posY = scaffoldPlacer.getBlockPos().getY() + 0.5;
      entitySnowball.posZ = scaffoldPlacer.getBlockPos().getZ() + 0.5;
      return getRotationsToEntityCenter(entitySnowball);
   }

   public static float[] getRotationsToEntityCenter(Entity entity) {
      if (entity == null) {
         return null;
      } else {
         double d = entity.posX - minecraft.thePlayer.posX;
         double d2 = entity.posY + entity.getEyeHeight() / 2.0F - (minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight());
         double d3 = entity.posZ - minecraft.thePlayer.posZ;
         double d4 = (float)Math.sqrt(d * d + d3 * d3);
         float f = (float)(Math.atan2(d3, d) * 180.0 / Math.PI) - 90.0F;
         float f2 = (float)(-(Math.atan2(d2, d4) * 180.0 / Math.PI));
         return new float[]{
            (minecraft.thePlayer.rotationYaw + MathHelper.wrapAngleTo180_float(f - minecraft.thePlayer.rotationYaw)) % 360.0F,
            (minecraft.thePlayer.rotationPitch + MathHelper.wrapAngleTo180_float(f2 - minecraft.thePlayer.rotationPitch)) % 360.0F
         };
      }
   }

   public static float[] applyGcd(float[] fArray) {
      int n = MathHelper.floor_float(minecraft.gameSettings.mouseSensitivity / 0.005F);
      float f = fArray[0];
      float f2 = fArray[1];
      float f3 = 0.005F * n;
      float f4 = f3 * f3 * f3 * 1.2F;
      return new float[]{f - f % f4, f2 - f2 % f4};
   }

   public static float[] getRotationsToFace(ScaffoldPlacer scaffoldPlacer) {
      double d = scaffoldPlacer.getBlockPos().getX() + 0.5 - minecraft.thePlayer.posX + scaffoldPlacer.getEnumFacing().getFrontOffsetX() / 2.0;
      double d2 = scaffoldPlacer.getBlockPos().getZ() + 0.5 - minecraft.thePlayer.posZ + scaffoldPlacer.getEnumFacing().getFrontOffsetZ() / 2.0;
      int n = 80;
      double d3 = minecraft.thePlayer.posY + minecraft.thePlayer.getEyeHeight() - scaffoldPlacer.getBlockPos().getY();
      double d4 = (float)Math.sqrt(d * d + d2 * d2);
      float f = (float)(Math.atan2(d2, d) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(Math.atan2(d3, d4) * 180.0 / Math.PI);
      if (f < 0.0F) {
         f += 360.0F;
      }

      return new float[]{f, f2};
   }

   public static double[] getRotationsForDelta(double d, double d2, double d3) {
      double d4 = (float)Math.sqrt(d * d + d2 * d2);
      double d5 = Math.atan2(d2, d) * 180.0 / Math.PI - 90.0;
      double d6 = -(Math.atan2(d3, d4) * 180.0 / Math.PI);
      return new double[]{
         minecraft.thePlayer.rotationYaw + MathHelper.wrapAngleTo180_float((float)(d5 - minecraft.thePlayer.rotationYaw)),
         minecraft.thePlayer.rotationPitch + MathHelper.wrapAngleTo180_float((float)(d6 - minecraft.thePlayer.rotationPitch))
      };
   }

   public static float[] getRotationsFromFeet(double d, double d2, double d3) {
      double d4 = d - minecraft.thePlayer.posX;
      double d5 = d2 - minecraft.thePlayer.posY;
      double d6 = d3 - minecraft.thePlayer.posZ;
      double d7 = (float)Math.sqrt(d4 * d4 + d6 * d6);
      return new float[]{(float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F, (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI))};
   }

   public static float[] getRandomizedRotationsTo(EntityLivingBase entityLivingBase) {
      return minecraft.thePlayer.isMoving()
         ? getRotationsToPoint(
            entityLivingBase.posX + ThreadLocalRandom.current().nextDouble(0.03, -0.03),
            entityLivingBase.posY + entityLivingBase.getEyeHeight() - 0.4 + ThreadLocalRandom.current().nextDouble(0.07, -0.07),
            entityLivingBase.posZ + ThreadLocalRandom.current().nextDouble(0.03, -0.03)
         )
         : getRotationsToPoint(entityLivingBase.posX, entityLivingBase.posY + entityLivingBase.getEyeHeight() - 0.4, entityLivingBase.posZ);
   }

   public static MovingObjectPosition rayTraceBlocks(float f, float f2) {
      float collisionBorderSize = minecraft.thePlayer.getCollisionBorderSize();
      Vec3d eyePosition = getEyePosition();
      Vec3d vec3d2 = getVectorForRotation(f2, f);
      Vec3d vec3d = eyePosition.computeVec3d2(vec3d2.doubleValue * 3.0, vec3d2.doubleValue3 * 3.0, vec3d2.doubleValue2 * 3.0);
      return minecraft.theWorld.rayTraceBlocks(eyePosition, vec3d, false, false, false);
   }

   public static float[] getRotationsToVec(Vec3d vec3d) {
      double d = vec3d.getAmount3();
      double d2 = vec3d.getAmount2();
      double d3 = vec3d.getAmount();
      EntityPlayerSP entityPlayerSP = minecraft.thePlayer;
      double d4 = d - entityPlayerSP.posX;
      double d5 = d2 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
      double d6 = d3 - entityPlayerSP.posZ;
      double d7 = (float)Math.sqrt(d4 * d4 + d6 * d6);
      float f = (float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI));
      return new float[]{
         MathHelper.wrapAngleTo180_float(entityPlayerSP.rotationYaw + f - entityPlayerSP.rotationYaw),
         entityPlayerSP.rotationPitch + MathHelper.wrapAngleTo180_float(f2 - entityPlayerSP.rotationPitch)
      };
   }

   public static float[] getPredictedRotationsTo(EntityLivingBase entityLivingBase) {
      double d = entityLivingBase.posX + (entityLivingBase.posX - entityLivingBase.lastTickPosX);
      double d2 = entityLivingBase.posZ + (entityLivingBase.posZ - entityLivingBase.lastTickPosZ);
      double d3 = entityLivingBase.posY + entityLivingBase.getEyeHeight() / 2.0F;
      return getRotationsToXZY(d, d2, d3);
   }

   public static float[] createAmountArray4(BlockPos blockPos) {
      double d = blockPos.getX();
      double d2 = blockPos.getY();
      double d3 = blockPos.getZ();
      EntityPlayerSP entityPlayerSP = minecraft.thePlayer;
      double d4 = d - entityPlayerSP.posX;
      double d5 = d2 - (entityPlayerSP.posY + entityPlayerSP.getEyeHeight());
      double d6 = d3 - entityPlayerSP.posZ;
      double d7 = (float)Math.sqrt(d4 * d4 + d6 * d6);
      float f = (float)(Math.atan2(d6, d4) * 180.0 / Math.PI) - 90.0F;
      float f2 = (float)(-(Math.atan2(d5, d7) * 180.0 / Math.PI));
      return new float[]{
         entityPlayerSP.rotationYaw + MathHelper.wrapAngleTo180_float(f - entityPlayerSP.rotationYaw),
         entityPlayerSP.rotationPitch + MathHelper.wrapAngleTo180_float(f2 - entityPlayerSP.rotationPitch)
      };
   }
}
