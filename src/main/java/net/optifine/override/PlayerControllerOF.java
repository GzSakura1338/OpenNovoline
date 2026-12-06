package net.optifine.override;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.Vec3d;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class PlayerControllerOF extends PlayerControllerMP {
   private boolean acting = false;

   @Override
   public boolean onPlayerRightClick(EntityPlayerSP entityPlayerSP, WorldClient worldClient, ItemStack itemStack, BlockPos blockPos, EnumFacing enumFacing, Vec3d vec3d) {
      this.acting = true;
      boolean flag = super.onPlayerRightClick(entityPlayerSP, worldClient, itemStack, blockPos, enumFacing, vec3d);
      this.acting = false;
      return flag;
   }

   @Override
   public boolean sendUseItem(EntityPlayer entityPlayer, World world, ItemStack itemStack) {
      this.acting = true;
      boolean flag = super.sendUseItem(entityPlayer, world, itemStack);
      this.acting = false;
      return flag;
   }

   @Override
   public boolean clickBlock(BlockPos blockPos, EnumFacing enumFacing) {
      this.acting = true;
      boolean flag = super.clickBlock(blockPos, enumFacing);
      this.acting = false;
      return flag;
   }

   public boolean isActing() {
      return this.acting;
   }

   public PlayerControllerOF(Minecraft mc, NetHandlerPlayClient netClientHandler) {
      super(mc, netClientHandler);
   }

   @Override
   public boolean onPlayerDamageBlock(BlockPos blockPos, EnumFacing enumFacing) {
      this.acting = true;
      boolean flag = super.onPlayerDamageBlock(blockPos, enumFacing);
      this.acting = false;
      return flag;
   }
}
