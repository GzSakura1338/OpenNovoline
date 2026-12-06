package net.minecraft.world;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.BlockPos;

public interface IWorldAccess {
   void broadcastSound(int n, BlockPos blockPos, int n2);

   void markBlockForUpdate(BlockPos blockPos);

   void onEntityAdded(Entity entity);

   void notifyLightSet(BlockPos blockPos);

   void playSoundToNearExcept(EntityPlayer entityPlayer, String string, double d, double d2, double d3, float f, float f2);

   void playRecord(String string, BlockPos blockPos);

   void playSound(String string, double d, double d2, double d3, float f, float f2);

   void spawnParticle(int n, boolean flag, double d, double d2, double d3, double d4, double d5, double d6, int... nArray);

   void playAuxSFX(EntityPlayer entityPlayer, int n, BlockPos blockPos, int n2);

   void markBlockRangeForRenderUpdate(int n, int n2, int n3, int n4, int n5, int n6);

   void onEntityRemoved(Entity entity);

   void sendBlockBreakProgress(int n, BlockPos blockPos, int n2);
}
