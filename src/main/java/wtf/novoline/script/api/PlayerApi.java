package wtf.novoline.script.api;

import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import wtf.novoline.event.ScriptApi;

public class PlayerApi {
   public Minecraft minecraft = Minecraft.getMinecraft();

   @ScriptApi
   public boolean isRiding() {
      return this.minecraft.thePlayer.isRiding();
   }

   @ScriptApi
   public Number getFoodLevel() {
      return this.minecraft.thePlayer.getFoodStats().getFoodLevel();
   }

   @ScriptApi
   public double[] getLookVector() {
      return this.minecraft.objectMouseOver != null
         ? new double[]{
            this.minecraft.objectMouseOver.hitVec.getAmount3(),
            this.minecraft.objectMouseOver.hitVec.getAmount2(),
            this.minecraft.objectMouseOver.hitVec.getAmount()
         }
         : null;
   }

   @ScriptApi
   public Number setMotionY(double d) {
      this.minecraft.thePlayer.motionY = d;
      return d;
   }

   @ScriptApi
   public Number setMotionX(double d) {
      this.minecraft.thePlayer.motionX = d;
      return this.minecraft.thePlayer.motionY = d;
   }

   @ScriptApi
   public Number ticksExisted() {
      return this.minecraft.thePlayer.ticksExisted;
   }

   @ScriptApi
   public Number getFallDistance() {
      return this.minecraft.thePlayer.fallDistance;
   }

   @ScriptApi
   public Number getZ() {
      return this.minecraft.thePlayer.posZ;
   }

   @ScriptApi
   public Number getCursorY() {
      return this.minecraft.objectMouseOver != null ? this.minecraft.objectMouseOver.hitVec.getAmount2() : null;
   }

   @ScriptApi
   public Entity getEntity() {
      return this.minecraft.thePlayer;
   }

   @ScriptApi
   public String getName() {
      return this.minecraft.thePlayer.getName();
   }

   @ScriptApi
   public void swingItem() {
      this.minecraft.thePlayer.swingItem();
   }

   @ScriptApi
   public void setSneaking(boolean flag) {
      this.minecraft.thePlayer.setSneaking(flag);
   }

   @ScriptApi
   public void setYaw(float f) {
      this.minecraft.thePlayer.rotationYaw = f;
   }

   @ScriptApi
   public Number getX() {
      return this.minecraft.thePlayer.posX;
   }

   @ScriptApi
   public ItemStack getHeldItem() {
      return this.minecraft.thePlayer.getHeldItem();
   }

   @ScriptApi
   public Number getHealth() {
      return this.minecraft.thePlayer.getHealth();
   }

   @ScriptApi
   public String getHeldItemName() {
      return this.minecraft.thePlayer.getHeldItem().getItem().getUnlocalizedName();
   }

   @ScriptApi
   public void setSlot(int n) {
      this.minecraft.thePlayer.inventory.currentItem = n;
   }

   @ScriptApi
   public Number getPrevPosZ() {
      return this.minecraft.thePlayer.prevPosZ;
   }

   @ScriptApi
   public boolean isBurning() {
      return this.minecraft.thePlayer.isBurning();
   }

   @ScriptApi
   public Number getHurtTime() {
      return this.minecraft.thePlayer.hurtTime;
   }

   @ScriptApi
   public void attackEntity(Entity entity) {
      this.minecraft.playerController.attackEntity(this.minecraft.thePlayer, entity);
   }

   @ScriptApi
   public void leftClick() {
      this.minecraft.clickMouse();
   }

   @ScriptApi
   public boolean isInLava() {
      return this.minecraft.thePlayer.isInLava();
   }

   @ScriptApi
   public boolean isCollidedHorizontally() {
      return this.minecraft.thePlayer.isCollidedHorizontally;
   }

   @ScriptApi
   public Number getY() {
      return this.minecraft.thePlayer.posY;
   }

   @ScriptApi
   public void setSpeed(double d) {
      this.minecraft.thePlayer.setMotionAlongMoveYaw(d);
   }

   @ScriptApi
   public String getDisplayName() {
      return this.minecraft.thePlayer.getDisplayName().getFormattedText();
   }

   @ScriptApi
   public boolean isUsingItem() {
      return this.minecraft.thePlayer.isUsingItem();
   }

   @ScriptApi
   public boolean isDead() {
      return this.minecraft.thePlayer.isDead;
   }

   @ScriptApi
   public boolean isCollidedVertically() {
      return this.minecraft.thePlayer.isCollidedVertically;
   }

   @ScriptApi
   public Number getPrevPosX() {
      return this.minecraft.thePlayer.prevPosX;
   }

   @ScriptApi
   public Number getSpeed() {
      return this.minecraft.thePlayer.getHorizontalSpeed();
   }

   @ScriptApi
   public Number getCursorZ() {
      return this.minecraft.objectMouseOver != null ? this.minecraft.objectMouseOver.hitVec.getAmount() : null;
   }

   @ScriptApi
   public void setPitch(float f) {
      this.minecraft.thePlayer.rotationPitch = f;
   }

   @ScriptApi
   public Number hurtResistantTime() {
      return this.minecraft.thePlayer.hurtResistantTime;
   }

   @ScriptApi
   public Number getMotionZ() {
      return this.minecraft.thePlayer.motionZ;
   }

   @ScriptApi
   public Number getLastTickDistance() {
      return Math.hypot(this.minecraft.thePlayer.posX - this.minecraft.thePlayer.prevPosX, this.minecraft.thePlayer.posZ - this.minecraft.thePlayer.prevPosZ);
   }

   @ScriptApi
   public Number getCursorX() {
      return this.minecraft.objectMouseOver != null ? this.minecraft.objectMouseOver.hitVec.getAmount3() : null;
   }

   @ScriptApi
   public Number getPrevPosY() {
      return this.minecraft.thePlayer.prevPosZ;
   }

   @ScriptApi
   public String getTagCompound() {
      return this.minecraft.thePlayer.getHeldItem().getTagCompound().toString();
   }

   @ScriptApi
   public Block getBlock() {
      if (this.minecraft.objectMouseOver != null) {
         return this.minecraft.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
            ? this.minecraft.theWorld.getBlockState(this.minecraft.objectMouseOver.getBlockPos()).getBlock()
            : null;
      } else {
         return null;
      }
   }

   @ScriptApi
   public Number getPitch() {
      return this.minecraft.thePlayer.rotationPitch;
   }

   @ScriptApi
   public void sendMessage(String string) {
      this.minecraft.thePlayer.handleChatInput(string);
   }

   @ScriptApi
   public UUID getUUID() {
      return this.minecraft.thePlayer.getUUID();
   }

   @ScriptApi
   public void jump() {
      this.minecraft.thePlayer.jump();
   }

   @ScriptApi
   public Number getDistanceToEntity2D(Entity entity) {
      return this.minecraft.thePlayer.horizontalDistanceTo(entity);
   }

   @ScriptApi
   public boolean isSprinting() {
      return this.minecraft.thePlayer.isSneaking();
   }

   @ScriptApi
   public boolean isInWater() {
      return this.minecraft.thePlayer.isInWater();
   }

   @ScriptApi
   public void setPosition(double d, double d2, double d3) {
      this.minecraft.thePlayer.setPosition(d, d2, d3);
   }

   @ScriptApi
   public Number setX(double d) {
      this.minecraft.thePlayer.posX = d;
      return d;
   }

   @ScriptApi
   public Number setMotionZ(double d) {
      this.minecraft.thePlayer.motionZ = d;
      return this.minecraft.thePlayer.motionY = d;
   }

   @ScriptApi
   public Number getMotionX() {
      return this.minecraft.thePlayer.motionX;
   }

   @ScriptApi
   public boolean isOnGround() {
      return this.minecraft.thePlayer.onGround;
   }

   @ScriptApi
   public boolean isSneaking() {
      return this.minecraft.thePlayer.isSneaking();
   }

   @ScriptApi
   public EnumFacing getFace() {
      if (this.minecraft.objectMouseOver != null) {
         return this.minecraft.objectMouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK ? this.minecraft.objectMouseOver.sideHit : null;
      } else {
         return null;
      }
   }

   @ScriptApi
   public Number setZ(double d) {
      this.minecraft.thePlayer.posZ = d;
      return d;
   }

   @ScriptApi
   public String getHeldItemDisplayName() {
      return this.minecraft.thePlayer.getHeldItem().getDisplayName();
   }

   @ScriptApi
   public boolean isMoving() {
      return this.minecraft.thePlayer.isMoving();
   }

   @ScriptApi
   public Number getYaw() {
      return this.minecraft.thePlayer.rotationYaw;
   }

   @ScriptApi
   public Number setY(double d) {
      this.minecraft.thePlayer.posY = d;
      return d;
   }

   @ScriptApi
   public Number getSlot() {
      return this.minecraft.thePlayer.inventory.currentItem;
   }

   @ScriptApi
   public void rightClick() {
      this.minecraft.rightClickMouseLegacy();
   }

   @ScriptApi
   public void setSprinting(boolean flag) {
      this.minecraft.thePlayer.setSprinting(flag);
   }

   @ScriptApi
   public Number getDistanceToEntity(Entity entity) {
      return this.minecraft.thePlayer.getDistanceToEntity(entity);
   }

   @ScriptApi
   public Number getBaseMoveSpeed() {
      return this.minecraft.thePlayer.getPotionAdjustedBaseSpeed();
   }

   @ScriptApi
   public Number getMotionY() {
      return this.minecraft.thePlayer.motionY;
   }

   @ScriptApi
   public void setRenderViewEntity(Entity entity) {
      this.minecraft.setRenderViewEntity(entity);
   }
}
