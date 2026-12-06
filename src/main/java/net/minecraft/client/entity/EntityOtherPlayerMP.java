package net.minecraft.client.entity;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class EntityOtherPlayerMP extends AbstractClientPlayer {
   private double otherPlayerMPYaw;
   private double otherPlayerMPY;
   private int otherPlayerMPPosRotationIncrements;
   private double otherPlayerMPPitch;
   private double otherPlayerMPZ;
   private double otherPlayerMPX;
   private boolean isItemInUse;

   @Override
   public void setPositionAndRotation2(double d, double d2, double d3, float f, float f2, int n, boolean flag) {
      this.otherPlayerMPX = d;
      this.otherPlayerMPY = d2;
      this.otherPlayerMPZ = d3;
      this.otherPlayerMPYaw = f;
      this.otherPlayerMPPitch = f2;
      this.otherPlayerMPPosRotationIncrements = n;
   }

   @Override
   public BlockPos getPosition() {
      return new BlockPos(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5);
   }

   public EntityOtherPlayerMP(World world, GameProfile gameProfile) {
      super(world, gameProfile);
      this.stepHeight = 0.0F;
      this.noClip = true;
      this.renderOffsetY = 0.25F;
      this.renderDistanceWeight = 10.0;
   }

   @Override
   public void setCurrentItemOrArmor(int n, ItemStack itemStack) {
      if (n == 0) {
         this.inventory.mainInventory[this.inventory.currentItem] = itemStack;
      } else {
         this.inventory.armorInventory[n - 1] = itemStack;
      }
   }

   @Override
   public void onLivingUpdate() {
      if (this.otherPlayerMPPosRotationIncrements > 0) {
         double d = this.posX + (this.otherPlayerMPX - this.posX) / this.otherPlayerMPPosRotationIncrements;
         double d2 = this.posY + (this.otherPlayerMPY - this.posY) / this.otherPlayerMPPosRotationIncrements;
         double d3 = this.posZ + (this.otherPlayerMPZ - this.posZ) / this.otherPlayerMPPosRotationIncrements;
         double d4 = this.otherPlayerMPYaw - this.rotationYaw;

         while (d4 < -180.0) {
            d4 += 360.0;
         }

         while (d4 >= 180.0) {
            d4 -= 360.0;
         }

         this.rotationYaw = (float)(this.rotationYaw + d4 / this.otherPlayerMPPosRotationIncrements);
         this.rotationPitch = (float)(this.rotationPitch + (this.otherPlayerMPPitch - this.rotationPitch) / this.otherPlayerMPPosRotationIncrements);
         this.otherPlayerMPPosRotationIncrements--;
         this.setPosition(d, d2, d3);
         this.setRotation(this.rotationYaw, this.rotationPitch);
      }

      this.prevCameraYaw = this.cameraYaw;
      this.updateArmSwingProgress();
      float f = (float)Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
      float f2 = (float)Math.atan(-this.motionY * 0.2F) * 15.0F;
      if (f > 0.1F) {
         f = 0.1F;
      }

      if (!this.onGround || this.getHealth() <= 0.0F) {
         f = 0.0F;
      }

      if (this.onGround || this.getHealth() <= 0.0F) {
         f2 = 0.0F;
      }

      this.cameraYaw = this.cameraYaw + (f - this.cameraYaw) * 0.4F;
      this.cameraPitch = this.cameraPitch + (f2 - this.cameraPitch) * 0.8F;
   }

   @Override
   public boolean canCommandSenderUseCommand(int n, String string) {
      return false;
   }

   @Override
   public void onUpdate() {
      this.renderOffsetY = 0.0F;
      super.onUpdate();
      this.prevLimbSwingAmount = this.limbSwingAmount;
      double d = this.posX - this.prevPosX;
      double d2 = this.posZ - this.prevPosZ;
      float f = (float)Math.sqrt(d * d + d2 * d2) * 4.0F;
      if (f > 1.0F) {
         f = 1.0F;
      }

      this.limbSwingAmount = this.limbSwingAmount + (f - this.limbSwingAmount) * 0.4F;
      this.limbSwing = this.limbSwing + this.limbSwingAmount;
      if (!this.isItemInUse && this.isEating() && this.inventory.mainInventory[this.inventory.currentItem] != null) {
         ItemStack itemStack = this.inventory.mainInventory[this.inventory.currentItem];
         this.setItemInUse(this.inventory.mainInventory[this.inventory.currentItem], itemStack.getItem().getMaxItemUseDuration(itemStack));
         this.isItemInUse = true;
      } else if (this.isItemInUse && !this.isEating()) {
         this.clearItemInUse();
         this.isItemInUse = false;
      }
   }

   @Override
   public boolean attackEntityFrom(DamageSource damageSource, float f) {
      return true;
   }

   @Override
   public void addChatMessage(IChatComponent iChatComponent) {
      Minecraft.getMinecraft().ingameGUI.getChatGUI().printChatMessage(iChatComponent);
   }
}
