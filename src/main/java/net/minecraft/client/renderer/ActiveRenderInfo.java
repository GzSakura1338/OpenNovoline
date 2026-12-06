package net.minecraft.client.renderer;

import wtf.novoline.utils.Vec3d;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.glu.GLU;

public class ActiveRenderInfo {
   public static final IntBuffer VIEWPORT = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asIntBuffer();
   public static final FloatBuffer MODELVIEW = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
   public static final FloatBuffer PROJECTION = ByteBuffer.allocateDirect(16 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
   public static final FloatBuffer OBJECTCOORDS = ByteBuffer.allocateDirect(3 << 2).order(ByteOrder.nativeOrder()).asFloatBuffer();
   private static Vec3d position = new Vec3d(0.0, 0.0, 0.0);
   private static float rotationYZ;
   private static float rotationZ;
   private static float rotationX;
   private static float rotationXZ;
   private static float rotationXY;

   public static float getRotationXY() {
      return rotationXY;
   }

   public static float getRotationXZ() {
      return rotationXZ;
   }

   public static float getRotationYZ() {
      return rotationYZ;
   }

   public static float getRotationX() {
      return rotationX;
   }

   public static Vec3d projectViewFromEntity(Entity entity, double d) {
      double d2 = entity.prevPosX + (entity.posX - entity.prevPosX) * d;
      double d3 = entity.prevPosY + (entity.posY - entity.prevPosY) * d;
      double d4 = entity.prevPosZ + (entity.posZ - entity.prevPosZ) * d;
      double d5 = d2 + position.doubleValue;
      double d6 = d3 + position.doubleValue3;
      double d7 = d4 + position.doubleValue2;
      return new Vec3d(d5, d6, d7);
   }

   public static float getRotationZ() {
      return rotationZ;
   }

   public static Block getBlockAtEntityViewpoint(World world, Entity entity, float f) {
      Vec3d vec3d = projectViewFromEntity(entity, f);
      BlockPos blockPos = new BlockPos(vec3d);
      IBlockState iBlockState = world.getBlockState(blockPos);
      Block block = iBlockState.getBlock();
      if (block.getMaterial().isLiquid()) {
         float f2 = 0.0F;
         if (iBlockState.getBlock() instanceof BlockLiquid) {
            f2 = BlockLiquid.getLiquidHeightPercent((Integer)iBlockState.getValue(BlockLiquid.LEVEL)) - 0.11111111F;
         }

         float f3 = blockPos.getY() + 1 - f2;
         if (vec3d.doubleValue3 >= f3) {
            block = world.getBlockState(blockPos.up()).getBlock();
         }
      }

      return block;
   }

   public static Vec3d getPosition() {
      return position;
   }

   public static void updateRenderInfo(EntityPlayer entityPlayer, boolean flag) {
      GL11.glGetFloat(2982, MODELVIEW);
      GL11.glGetFloat(2983, PROJECTION);
      GL11.glGetInteger(2978, VIEWPORT);
      float f = (VIEWPORT.get(0) + VIEWPORT.get(2)) / 2;
      float f2 = (VIEWPORT.get(1) + VIEWPORT.get(3)) / 2;
      GLU.gluUnProject(f, f2, 0.0F, MODELVIEW, PROJECTION, VIEWPORT, OBJECTCOORDS);
      position = new Vec3d(OBJECTCOORDS.get(0), OBJECTCOORDS.get(1), OBJECTCOORDS.get(2));
      int n = flag ? 1 : 0;
      float f3 = entityPlayer.rotationPitch;
      float f4 = entityPlayer.rotationYaw;
      rotationX = MathHelper.cos(f4 * (float) Math.PI / 180.0F) * (1 - n * 2);
      rotationZ = MathHelper.sin(f4 * (float) Math.PI / 180.0F) * (1 - n * 2);
      rotationYZ = -rotationZ * MathHelper.sin(f3 * (float) Math.PI / 180.0F) * (1 - n * 2);
      rotationXY = rotationX * MathHelper.sin(f3 * (float) Math.PI / 180.0F) * (1 - n * 2);
      rotationXZ = MathHelper.cos(f3 * (float) Math.PI / 180.0F);
   }
}
