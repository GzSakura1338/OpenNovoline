package net.minecraft.client.multiplayer;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.utils.hypixel.HypixelGame;
import wtf.novoline.utils.Vec3d;
import wtf.novoline.event.WindowClickEvent;
import wtf.novoline.event.WindowClickStage;
import wtf.novoline.module.Modules;
import wtf.novoline.utils.hypixel.ServerUtils;
import wtf.novoline.event.EventBus;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.potion.Potion;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import org.lwjgl.input.Mouse;
import wtf.novoline.module.combat.Reach;
import wtf.novoline.module.misc.AutoTool;
import wtf.novoline.module.misc.MiddleClick;
import wtf.novoline.module.player.SpeedMine;

public class PlayerControllerMP {
   private ItemStack currentItemHittingBlock;
   public boolean isHittingBlock;
   public float floatValue;
   public float curBlockDamageMP;
   private BlockPos currentBlock = new BlockPos(-1, -1, -1);
   private int currentPlayerItem;
   private final NetHandlerPlayClient netClientHandler;
   public int blockHitDelay;
   private WorldSettings.GameType currentGameType = WorldSettings.GameType.SURVIVAL;
   private final Minecraft mc;
   private float stepSoundTickCounter;

   public boolean isRidingHorse() {
      return this.mc.thePlayer.isRiding() && this.mc.thePlayer.ridingEntity instanceof EntityHorse;
   }

   public boolean shouldDrawHUD() {
      return this.currentGameType.isSurvivalOrAdventure();
   }

   public boolean isSpectator() {
      return this.currentGameType == WorldSettings.GameType.SPECTATOR;
   }

   public void onStoppedUsingItem(EntityPlayer entityPlayer) {
      this.syncCurrentPlayItem();
      this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.RELEASE_USE_ITEM, BlockPos.ORIGIN, EnumFacing.DOWN));
      entityPlayer.stopUsingItem();
   }

   public static void clickBlockCreative(Minecraft minecraft, PlayerControllerMP playerControllerMP, BlockPos blockPos, EnumFacing enumFacing) {
      if (!minecraft.theWorld.extinguishFire(minecraft.thePlayer, blockPos, enumFacing)) {
         playerControllerMP.handleBlockPos(blockPos, enumFacing);
      }
   }

   public void resetBlockRemoving() {
      if (this.isHittingBlock) {
         this.netClientHandler
            .addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK, this.currentBlock, EnumFacing.DOWN));
         this.isHittingBlock = false;
         this.curBlockDamageMP = 0.0F;
         this.mc.theWorld.sendBlockBreakProgress(this.mc.thePlayer.getEntityId(), this.currentBlock, -1);
      }
   }

   public float calculateAmount(Block block, ItemStack itemStack, boolean flag, boolean flag2, boolean flag3) {
      float f = this.mc.thePlayer.inventory.calculateAmount(block, itemStack);
      if (f > 1.0F) {
         int n = EnchantmentHelper.calculateNumber(itemStack);
         if (n > 0 && itemStack != null) {
            f += n * n + 1;
         }
      }

      if (this.mc.thePlayer.isPotionActive(Potion.digSpeed)) {
         f *= 1.0F + (this.mc.thePlayer.getActivePotionEffect(Potion.digSpeed).getAmplifier() + 1) * 0.2F;
      }

      if (this.mc.thePlayer.isPotionActive(Potion.digSlowdown) && !flag3) {
         float f2;
         switch (this.mc.thePlayer.getActivePotionEffect(Potion.digSlowdown).getAmplifier()) {
            case 0:
               f2 = 0.3F;
               break;
            case 1:
               f2 = 0.09F;
               break;
            case 2:
               f2 = 0.0027F;
               break;
            case 3:
            default:
               f2 = 8.1E-4F;
         }

         f *= f2;
      }

      if (this.mc.thePlayer.isInsideOfMaterial(Material.water) && !EnchantmentHelper.getAquaAffinityModifier(this.mc.thePlayer) && !flag2) {
         f /= 5.0F;
      }

      if (!this.mc.thePlayer.onGround && !flag) {
         f /= 5.0F;
      }

      return f;
   }

   public void updateController() {
      this.syncCurrentPlayItem();
      if (this.netClientHandler.getNetworkManager().isChannelOpen()) {
         this.netClientHandler.getNetworkManager().processReceivedPackets();
      } else {
         this.netClientHandler.getNetworkManager().checkDisconnected();
      }
   }

   public boolean performRightClick(EntityPlayerSP entityPlayerSP, WorldClient worldClient, ItemStack itemStack, BlockPos blockPos, EnumFacing enumFacing, Vec3d vec3d) {
      this.syncCurrentPlayItem();
      float f = (float)(vec3d.doubleValue - blockPos.getX());
      float f2 = (float)(vec3d.doubleValue3 - blockPos.getY());
      float f3 = (float)(vec3d.doubleValue2 - blockPos.getZ());
      boolean flag = false;
      if (!this.mc.theWorld.getWorldBorder().contains(blockPos)) {
         return false;
      } else {
         if (this.currentGameType != WorldSettings.GameType.SPECTATOR) {
            IBlockState iBlockState = worldClient.getBlockState(blockPos);
            if ((!entityPlayerSP.isSneaking() || entityPlayerSP.getHeldItem() == null) && iBlockState.getBlock().onBlockActivated(worldClient, blockPos, iBlockState, entityPlayerSP, enumFacing, f, f2, f3)) {
               flag = true;
            }

            if (!flag && itemStack != null && itemStack.getItem() instanceof ItemBlock) {
               ItemBlock itemBlock = (ItemBlock)itemStack.getItem();
               if (!itemBlock.canPlaceBlockOnSide(worldClient, blockPos, enumFacing, entityPlayerSP, itemStack)) {
                  return false;
               }
            }
         }

         this.netClientHandler.addToSendQueueUnregistered(new C08PacketPlayerBlockPlacement(blockPos, enumFacing.getIndex(), itemStack, f, f2, f3));
         if (flag || this.currentGameType == WorldSettings.GameType.SPECTATOR) {
            return true;
         } else if (itemStack == null) {
            return false;
         } else if (this.currentGameType.isCreative()) {
            int metadata = itemStack.getMetadata();
            int n = itemStack.stackSize;
            boolean flag2 = itemStack.onItemUse(entityPlayerSP, worldClient, blockPos, enumFacing, f, f2, f3);
            itemStack.setItemDamage(metadata);
            itemStack.stackSize = n;
            return flag2;
         } else {
            return itemStack.onItemUse(entityPlayerSP, worldClient, blockPos, enumFacing, f, f2, f3);
         }
      }
   }

   public void handleBlockPos(BlockPos blockPos, EnumFacing enumFacing, int n) {
      ItemStack itemStack = this.mc.thePlayer.inventory.getStackInSlot(n);
      if (this.currentGameType.isAdventure()) {
         if (this.currentGameType == WorldSettings.GameType.SPECTATOR) {
            return;
         }

         if (!this.mc.thePlayer.isAllowEdit()) {
            Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
            if (itemStack == null) {
               return;
            }

            if (!itemStack.canDestroy(block)) {
               return;
            }
         }
      }

      if (!this.currentGameType.isCreative() || itemStack == null || !(itemStack.getItem() instanceof ItemSword)) {
         WorldClient worldClient = this.mc.theWorld;
         IBlockState iBlockState = worldClient.getBlockState(blockPos);
         Block block2 = iBlockState.getBlock();
         if (block2.getMaterial() != Material.air) {
            worldClient.playAuxSFX(2001, blockPos, Block.getStateId(iBlockState));
            boolean flag = worldClient.setBlockToAir(blockPos);
            if (flag) {
               block2.onBlockDestroyedByPlayer(worldClient, blockPos, iBlockState);
            }

            this.currentBlock = new BlockPos(this.currentBlock.getX(), -1, this.currentBlock.getZ());
            if (!this.currentGameType.isCreative() && itemStack != null) {
               itemStack.onBlockDestroyed(worldClient, block2, blockPos, this.mc.thePlayer);
               if (itemStack.stackSize == 0) {
                  this.mc.thePlayer.setNumber5(n);
               }
            }
         }
      }
   }

   public void sendEnchantPacket(int n, int n2) {
      this.netClientHandler.addToSendQueue(new C11PacketEnchantItem(n, n2));
   }

   public PlayerControllerMP(Minecraft mc, NetHandlerPlayClient netClientHandler) {
      this.mc = mc;
      this.netClientHandler = netClientHandler;
   }

   public void handleBlockPos(BlockPos blockPos, EnumFacing enumFacing) {
      if (this.currentGameType.isAdventure()) {
         if (this.currentGameType == WorldSettings.GameType.SPECTATOR) {
            return;
         }

         if (!this.mc.thePlayer.isAllowEdit()) {
            Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
            ItemStack itemStack = this.mc.thePlayer.getCurrentEquippedItem();
            if (itemStack == null) {
               return;
            }

            if (!itemStack.canDestroy(block)) {
               return;
            }
         }
      }

      if (!this.currentGameType.isCreative() || this.mc.thePlayer.getHeldItem() == null || !(this.mc.thePlayer.getHeldItem().getItem() instanceof ItemSword)) {
         WorldClient worldClient = this.mc.theWorld;
         IBlockState iBlockState = worldClient.getBlockState(blockPos);
         Block block2 = iBlockState.getBlock();
         if (block2.getMaterial() != Material.air) {
            worldClient.playAuxSFX(2001, blockPos, Block.getStateId(iBlockState));
            boolean flag = worldClient.setBlockToAir(blockPos);
            if (flag) {
               block2.onBlockDestroyedByPlayer(worldClient, blockPos, iBlockState);
            }

            this.currentBlock = new BlockPos(this.currentBlock.getX(), -1, this.currentBlock.getZ());
            if (!this.currentGameType.isCreative()) {
               ItemStack currentEquippedItem = this.mc.thePlayer.getCurrentEquippedItem();
               if (currentEquippedItem != null) {
                  currentEquippedItem.onBlockDestroyed(worldClient, block2, blockPos, this.mc.thePlayer);
                  if (currentEquippedItem.stackSize == 0) {
                     this.mc.thePlayer.destroyCurrentEquippedItem();
                  }
               }
            }
         }
      }
   }

   public void sendPacketDropItem(ItemStack itemStack) {
      if (this.currentGameType.isCreative() && itemStack != null) {
         this.netClientHandler.addToSendQueue(new C10PacketCreativeInventoryAction(-1, itemStack));
      }
   }

   public void flipPlayer(EntityPlayer entityPlayer) {
      entityPlayer.rotationYaw = -180.0F;
   }

   private boolean checkNumber2(int n, int n2) {
      return (n == 1 || n == 0) && n2 == 4;
   }

   public boolean isBreakingBlock() {
      return this.mc.gameSettings.keyBindAttack.isKeyDown() && this.mc.objectMouseOver.typeOfHit.equals(MovingObjectPosition.MovingObjectType.BLOCK);
   }

   public boolean gameIsSurvivalOrAdventure() {
      return this.currentGameType.isSurvivalOrAdventure();
   }

   private boolean checkNumber(int n, int n2) {
      return n == 2 && n2 == 3;
   }

   public boolean sendUseItem(EntityPlayer entityPlayer, World world, ItemStack itemStack) {
      if (this.currentGameType == WorldSettings.GameType.SPECTATOR) {
         return false;
      } else {
         this.syncCurrentPlayItem();
         this.netClientHandler.addToSendQueue(new C08PacketPlayerBlockPlacement(entityPlayer.inventory.getCurrentItem()));
         int n = itemStack.stackSize;
         ItemStack itemStack2 = itemStack.useItemRightClick(world, entityPlayer);
         if (itemStack2 != itemStack || itemStack2 != null && itemStack2.stackSize != n) {
            entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = itemStack2;
            if (itemStack2.stackSize == 0) {
               entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = null;
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public EntityPlayerSP createPlayer(World world, StatFileWriter statFileWriter) {
      return new EntityPlayerSP(this.mc, world, this.netClientHandler, statFileWriter);
   }

   public boolean isSpectatorMode() {
      return this.currentGameType == WorldSettings.GameType.SPECTATOR;
   }

   public void attackEntity(EntityPlayer entityPlayer, Entity entity) {
      this.syncCurrentPlayItem();
      this.netClientHandler.addToSendQueue(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.ATTACK));
      if (this.currentGameType != WorldSettings.GameType.SPECTATOR) {
         entityPlayer.attackTargetEntityWithCurrentItem(entity);
      }
   }

   public boolean onPlayerDamageBlock(BlockPos blockPos, EnumFacing enumFacing) {
      this.syncCurrentPlayItem();
      if (this.blockHitDelay > 0) {
         this.blockHitDelay--;
         return true;
      } else if (this.currentGameType.isCreative() && this.mc.theWorld.getWorldBorder().contains(blockPos)) {
         this.blockHitDelay = 5;
         this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.START_DESTROY_BLOCK, blockPos, enumFacing));
         clickBlockCreative(this.mc, this, blockPos, enumFacing);
         return true;
      } else if (this.isHittingPosition(blockPos)) {
         Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
         if (block.getMaterial() == Material.air) {
            this.isHittingBlock = false;
            return false;
         } else {
            SpeedMine module = Modules.SPEEDMINE.getModule();
            this.curBlockDamageMP = this.curBlockDamageMP + this.calculateAmount(blockPos, this.mc.thePlayer.getHeldItem());
            if (this.stepSoundTickCounter % 4.0F == 0.0F) {
               this.mc
                  .getSoundHandler()
                  .playSound(
                     new PositionedSoundRecord(
                        new ResourceLocation(block.stepSound.getStepSound()),
                        (block.stepSound.getVolume() + 1.0F) / 8.0F,
                        block.stepSound.getFrequency() * 0.5F,
                        blockPos.getX() + 0.5F,
                        blockPos.getY() + 0.5F,
                        blockPos.getZ() + 0.5F
                     )
                  );
            }

            this.stepSoundTickCounter++;
            if (this.curBlockDamageMP >= 1.0F) {
               this.isHittingBlock = false;
               this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK, blockPos, enumFacing));
               this.handleBlockPos(blockPos, enumFacing);
               this.curBlockDamageMP = 0.0F;
               this.stepSoundTickCounter = 0.0F;
               this.blockHitDelay = module.isNoHitDelay() ? 0 : 5;
            }

            this.mc.theWorld.sendBlockBreakProgress(this.mc.thePlayer.getEntityId(), this.currentBlock, (int)(this.curBlockDamageMP * 10.0F) - 1);
            return true;
         }
      } else {
         return this.clickBlock(blockPos, enumFacing);
      }
   }

   public void setGameType(WorldSettings.GameType gameType) {
      this.currentGameType = gameType;
      this.currentGameType.configurePlayerCapabilities(this.mc.thePlayer.capabilities);
   }

   public float getBlockReachDistance() {
      Reach module = Modules.REACH.getModule();
      if (module.isEnabled()) {
         return module.getAmount() + 1.0F;
      } else {
         return this.currentGameType.isCreative() ? 5.0F : 4.0F;
      }
   }

   public WorldSettings.GameType getCurrentGameType() {
      return this.currentGameType;
   }

   public float calculateAmount(BlockPos blockPos, ItemStack itemStack) {
      SpeedMine speedMine = Modules.SPEEDMINE.getModule();
      AutoTool module = Modules.AUTOTOOL.getModule();
      Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
      if (module.isEnabled() && module.getMode().checkText2("Silent")) {
         int n = module.calculateNumber(block);
         if (n != this.mc.thePlayer.inventory.currentItem) {
            itemStack = this.mc.thePlayer.inventory.getStackInSlot(n);
         }
      }

      float f = block.getBlockHardness(this.mc.theWorld, blockPos);
      float f2 = this.calculateAmount(block, itemStack, speedMine.ignoresAirFatigue(), speedMine.ignoresWaterFatigue(), speedMine.ignoresEffectFatigue());
      float f3 = f < 0.0F ? 0.0F : (this.mc.thePlayer.checkBlock(block, itemStack) ? f2 / f / 30.0F : f2 / f / 100.0F);
      return this.floatValue = f3 * speedMine.getMultiplier();
   }

   public void syncCurrentPlayItem() {
      int n = this.mc.thePlayer.inventory.currentItem;
      if (n != this.currentPlayerItem) {
         this.currentPlayerItem = n;
         this.netClientHandler.addToSendQueue(new C09PacketHeldItemChange(this.currentPlayerItem));
      }
   }

   private boolean isHittingPosition(BlockPos blockPos) {
      ItemStack heldItem = this.mc.thePlayer.getHeldItem();
      boolean flag = this.currentItemHittingBlock == null && heldItem == null;
      if (this.currentItemHittingBlock != null && heldItem != null) {
         flag = heldItem.getItem() == this.currentItemHittingBlock.getItem()
            && ItemStack.areItemStackTagsEqual(heldItem, this.currentItemHittingBlock)
            && (heldItem.isItemStackDamageable() || heldItem.getMetadata() == this.currentItemHittingBlock.getMetadata());
      }

      return blockPos.equals(this.currentBlock) && flag;
   }

   public boolean isPlayerRightClickingOnEntity(EntityPlayer entityPlayer, Entity entity, MovingObjectPosition movingObjectPosition) {
      this.syncCurrentPlayItem();
      Vec3d vec3d = new Vec3d(movingObjectPosition.hitVec.doubleValue - entity.posX, movingObjectPosition.hitVec.doubleValue3 - entity.posY, movingObjectPosition.hitVec.doubleValue2 - entity.posZ);
      this.netClientHandler.addToSendQueue(new C02PacketUseEntity(entity, vec3d));
      return this.currentGameType != WorldSettings.GameType.SPECTATOR && entity.interactAt(entityPlayer, vec3d);
   }

   private boolean checkNumber(int n) {
      return n == 2;
   }

   public void setPlayerCapabilities(EntityPlayer entityPlayer) {
      this.currentGameType.configurePlayerCapabilities(entityPlayer.capabilities);
   }

   public boolean onPlayerRightClick(EntityPlayerSP entityPlayerSP, WorldClient worldClient, ItemStack itemStack, BlockPos blockPos, EnumFacing enumFacing, Vec3d vec3d) {
      float f = (float)(vec3d.doubleValue - blockPos.getX());
      float f2 = (float)(vec3d.doubleValue3 - blockPos.getY());
      float f3 = (float)(vec3d.doubleValue2 - blockPos.getZ());
      this.syncCurrentPlayItem();
      boolean flag = false;
      MiddleClick module = Modules.MIDDLECLICK.getModule();
      if (module.isEnabled2() && Mouse.isButtonDown(2)) {
         enumFacing = EnumFacing.DOWN;
      }

      if (!this.mc.theWorld.getWorldBorder().contains(blockPos)) {
         return false;
      } else {
         if (this.currentGameType != WorldSettings.GameType.SPECTATOR) {
            IBlockState iBlockState = worldClient.getBlockState(blockPos);
            if ((!entityPlayerSP.isSneaking() || entityPlayerSP.getHeldItem() == null) && iBlockState.getBlock().onBlockActivated(worldClient, blockPos, iBlockState, entityPlayerSP, enumFacing, f, f2, f3)) {
               flag = true;
            }

            if (!flag && itemStack != null && itemStack.getItem() instanceof ItemBlock) {
               ItemBlock itemBlock = (ItemBlock)itemStack.getItem();
               if (!itemBlock.canPlaceBlockOnSide(worldClient, blockPos, enumFacing, entityPlayerSP, itemStack)) {
                  return false;
               }
            }
         }

         this.netClientHandler.addToSendQueue(new C08PacketPlayerBlockPlacement(blockPos, enumFacing.getIndex(), itemStack, f, f2, f3));
         if (flag || this.currentGameType == WorldSettings.GameType.SPECTATOR) {
            return true;
         } else if (itemStack == null) {
            return false;
         } else if (this.currentGameType.isCreative()) {
            int metadata = itemStack.getMetadata();
            int n = itemStack.stackSize;
            boolean flag2 = itemStack.onItemUse(entityPlayerSP, worldClient, blockPos, enumFacing, f, f2, f3);
            itemStack.setItemDamage(metadata);
            itemStack.stackSize = n;
            return flag2;
         } else {
            return itemStack.onItemUse(entityPlayerSP, worldClient, blockPos, enumFacing, f, f2, f3);
         }
      }
   }

   public boolean isInCreativeMode() {
      return this.currentGameType.isCreative();
   }

   public boolean interactWithEntitySendPacket(EntityPlayer entityPlayer, Entity entity) {
      this.syncCurrentPlayItem();
      this.netClientHandler.addToSendQueue(new C02PacketUseEntity(entity, C02PacketUseEntity.Action.INTERACT));
      return this.currentGameType != WorldSettings.GameType.SPECTATOR && entityPlayer.interactWith(entity);
   }

   public boolean extendedReach() {
      return this.currentGameType.isCreative();
   }

   private boolean checkNumber3(int n, int n2) {
      return n == 0 && n2 == 1;
   }

   public boolean clickBlock(BlockPos blockPos, EnumFacing enumFacing) {
      if (this.currentGameType.isAdventure()) {
         if (this.currentGameType == WorldSettings.GameType.SPECTATOR) {
            return false;
         }

         if (!this.mc.thePlayer.isAllowEdit()) {
            Block block = this.mc.theWorld.getBlockState(blockPos).getBlock();
            ItemStack currentEquippedItem = this.mc.thePlayer.getCurrentEquippedItem();
            if (currentEquippedItem == null) {
               return false;
            }

            if (!currentEquippedItem.canDestroy(block)) {
               return false;
            }
         }
      }

      if (!this.mc.theWorld.getWorldBorder().contains(blockPos)) {
         return false;
      } else {
         if (this.currentGameType.isCreative()) {
            this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.START_DESTROY_BLOCK, blockPos, enumFacing));
            clickBlockCreative(this.mc, this, blockPos, enumFacing);
            this.blockHitDelay = 5;
         } else if (!this.isHittingBlock || !this.isHittingPosition(blockPos)) {
            SpeedMine module = Modules.SPEEDMINE.getModule();
            if (this.isHittingBlock && (!module.isEnabled2() || !this.currentBlock.equals(blockPos))) {
               this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK, this.currentBlock, enumFacing));
            }

            if (!module.isEnabled2() || !this.isHittingBlock || !this.currentBlock.equals(blockPos)) {
               this.netClientHandler.addToSendQueue(new C07PacketPlayerDigging(C07PacketPlayerDigging.Action.START_DESTROY_BLOCK, blockPos, enumFacing));
            }

            Block block2 = this.mc.theWorld.getBlockState(blockPos).getBlock();
            boolean flag = block2.getMaterial() != Material.air;
            if (flag && this.curBlockDamageMP == 0.0F) {
               block2.onBlockClicked(this.mc.theWorld, blockPos, this.mc.thePlayer);
            }

            if (flag && this.calculateAmount(blockPos, this.mc.thePlayer.getHeldItem()) >= 1.0F) {
               this.handleBlockPos(blockPos, enumFacing);
            } else {
               this.isHittingBlock = true;
               this.currentItemHittingBlock = this.mc.thePlayer.getHeldItem();
               if (!module.isEnabled2() || !this.currentBlock.equals(blockPos)) {
                  this.curBlockDamageMP = 0.0F;
                  this.stepSoundTickCounter = 0.0F;
                  this.mc.theWorld.sendBlockBreakProgress(this.mc.thePlayer.getEntityId(), this.currentBlock, (int)(this.curBlockDamageMP * 10.0F) - 1);
               }

               this.currentBlock = blockPos;
            }
         }

         return true;
      }
   }

   public void handleNumber2(int n, int n2, int n3, int n4, EntityPlayer entityPlayer) {
      if ((!ServerUtils.isOnHypixel() || !ServerUtils.isPlaying(HypixelGame.LOBBY)) && !this.mc.isSingleplayer()) {
         short s = entityPlayer.openContainer.getNumber();
         C0EPacketClickWindow c0EPacketClickWindow = new C0EPacketClickWindow(n, n2, n3, n4, null, s);
         WindowClickEvent windowClickEvent = new WindowClickEvent(c0EPacketClickWindow, WindowClickStage.PRE);
         EventBus.post(windowClickEvent);
         if (!windowClickEvent.isCancelled()) {
            ItemStack itemStack = entityPlayer.openContainer.slotClick(n2, n3, n4, entityPlayer);
            c0EPacketClickWindow.setClickedItem(itemStack);
            this.netClientHandler.addToSendQueue(windowClickEvent.getC0EPacketClickWindow());
            WindowClickEvent windowClickEvent2 = new WindowClickEvent(c0EPacketClickWindow, WindowClickStage.POST);
            EventBus.post(windowClickEvent2);
         }
      } else {
         this.handleNumber(n, n2, n3, n4, entityPlayer);
      }
   }

   public boolean isNotCreative() {
      return !this.currentGameType.isCreative();
   }

   public void sendSlotPacket(ItemStack itemStack, int n) {
      if (this.currentGameType.isCreative()) {
         this.netClientHandler.addToSendQueue(new C10PacketCreativeInventoryAction(n, itemStack));
      }
   }

   public void handleNumber(int n, int n2, int n3, int n4, EntityPlayer entityPlayer) {
      short s = entityPlayer.openContainer.getNumber();
      ItemStack itemStack = entityPlayer.openContainer.slotClick(n2, n3, n4, entityPlayer);
      this.netClientHandler.addToSendQueue(new C0EPacketClickWindow(n, n2, n3, n4, itemStack, s));
   }
}
