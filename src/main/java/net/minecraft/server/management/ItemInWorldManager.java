package net.minecraft.server.management;

import net.minecraft.block.Block;
import net.minecraft.block.BlockChest;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.ILockableContainer;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldSettings;

public class ItemInWorldManager {
   private BlockPos destroyingBlockPos;
   public World theWorld;
   private boolean receivedFinishDiggingPacket;
   private int initialBlockDamage;
   public EntityPlayerMP thisPlayerMP;
   private boolean isDestroyingBlock;
   private BlockPos delayedDestroyBlockPos;
   private WorldSettings.GameType gameType = WorldSettings.GameType.NOT_SET;
   private int curblockDamage;
   private int durabilityRemainingOnBlock;
   private int initialDamage;

   public WorldSettings.GameType getGameType() {
      return this.gameType;
   }

   public boolean tryHarvestBlock(BlockPos blockPos) {
      if (this.gameType.isCreative() && this.thisPlayerMP.getHeldItem() != null && this.thisPlayerMP.getHeldItem().getItem() instanceof ItemSword) {
         return false;
      } else {
         IBlockState iBlockState = this.theWorld.getBlockState(blockPos);
         TileEntity tileEntity = this.theWorld.getTileEntity(blockPos);
         if (this.gameType.isAdventure()) {
            if (this.gameType == WorldSettings.GameType.SPECTATOR) {
               return false;
            }

            if (!this.thisPlayerMP.isAllowEdit()) {
               ItemStack itemStack = this.thisPlayerMP.getCurrentEquippedItem();
               if (itemStack == null) {
                  return false;
               }

               if (!itemStack.canDestroy(iBlockState.getBlock())) {
                  return false;
               }
            }
         }

         this.theWorld.playAuxSFXAtEntity(this.thisPlayerMP, 2001, blockPos, Block.getStateId(iBlockState));
         boolean flag = this.removeBlock(blockPos);
         if (this.isCreative()) {
            this.thisPlayerMP.playerNetServerHandler.sendPacket(new S23PacketBlockChange(this.theWorld, blockPos));
         } else {
            ItemStack currentEquippedItem = this.thisPlayerMP.getCurrentEquippedItem();
            boolean flag2 = this.thisPlayerMP.canHarvestBlock(iBlockState.getBlock());
            if (currentEquippedItem != null) {
               currentEquippedItem.onBlockDestroyed(this.theWorld, iBlockState.getBlock(), blockPos, this.thisPlayerMP);
               if (currentEquippedItem.stackSize == 0) {
                  this.thisPlayerMP.destroyCurrentEquippedItem();
               }
            }

            if (flag && flag2) {
               iBlockState.getBlock().harvestBlock(this.theWorld, this.thisPlayerMP, blockPos, iBlockState, tileEntity);
            }
         }

         return flag;
      }
   }

   public void updateBlockRemoving() {
      this.curblockDamage++;
      if (this.receivedFinishDiggingPacket) {
         int n = this.curblockDamage - this.initialBlockDamage;
         Block block = this.theWorld.getBlockState(this.delayedDestroyBlockPos).getBlock();
         if (block.getMaterial() == Material.air) {
            this.receivedFinishDiggingPacket = false;
         } else {
            float f = block.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.delayedDestroyBlockPos) * (n + 1);
            int n2 = (int)(f * 10.0F);
            if (n2 != this.durabilityRemainingOnBlock) {
               this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.delayedDestroyBlockPos, n2);
               this.durabilityRemainingOnBlock = n2;
            }

            if (f >= 1.0F) {
               this.receivedFinishDiggingPacket = false;
               this.tryHarvestBlock(this.delayedDestroyBlockPos);
            }
         }
      } else if (this.isDestroyingBlock) {
         Block block2 = this.theWorld.getBlockState(this.destroyingBlockPos).getBlock();
         if (block2.getMaterial() == Material.air) {
            this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.destroyingBlockPos, -1);
            this.durabilityRemainingOnBlock = -1;
            this.isDestroyingBlock = false;
         } else {
            int n3 = this.curblockDamage - this.initialDamage;
            float f2 = block2.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, this.delayedDestroyBlockPos) * (n3 + 1);
            int n4 = (int)(f2 * 10.0F);
            if (n4 != this.durabilityRemainingOnBlock) {
               this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.destroyingBlockPos, n4);
               this.durabilityRemainingOnBlock = n4;
            }
         }
      }
   }

   public boolean tryUseItem(EntityPlayer entityPlayer, World world, ItemStack itemStack) {
      if (this.gameType == WorldSettings.GameType.SPECTATOR) {
         return false;
      } else {
         int n = itemStack.stackSize;
         int metadata = itemStack.getMetadata();
         ItemStack itemStack2 = itemStack.useItemRightClick(world, entityPlayer);
         if (itemStack2 != itemStack || itemStack2 != null && (itemStack2.stackSize != n || itemStack2.getMaxItemUseDuration() > 0 || itemStack2.getMetadata() != metadata)) {
            entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = itemStack2;
            if (this.isCreative()) {
               itemStack2.stackSize = n;
               if (itemStack2.isItemStackDamageable()) {
                  itemStack2.setItemDamage(metadata);
               }
            }

            if (itemStack2.stackSize == 0) {
               entityPlayer.inventory.mainInventory[entityPlayer.inventory.currentItem] = null;
            }

            if (!entityPlayer.isUsingItem()) {
               ((EntityPlayerMP)entityPlayer).sendContainerToPlayer(entityPlayer.inventoryContainer);
            }

            return true;
         } else {
            return false;
         }
      }
   }

   private boolean removeBlock(BlockPos blockPos) {
      IBlockState iBlockState = this.theWorld.getBlockState(blockPos);
      iBlockState.getBlock().onBlockHarvested(this.theWorld, blockPos, iBlockState, this.thisPlayerMP);
      boolean flag = this.theWorld.setBlockToAir(blockPos);
      if (flag) {
         iBlockState.getBlock().onBlockDestroyedByPlayer(this.theWorld, blockPos, iBlockState);
      }

      return flag;
   }

   public boolean activateBlockOrUseItem(EntityPlayer entityPlayer, World world, ItemStack itemStack, BlockPos blockPos, EnumFacing enumFacing, float f, float f2, float f3) {
      if (this.gameType == WorldSettings.GameType.SPECTATOR) {
         TileEntity tileEntity = world.getTileEntity(blockPos);
         if (tileEntity instanceof ILockableContainer) {
            Block block = world.getBlockState(blockPos).getBlock();
            ILockableContainer iLockableContainer = (ILockableContainer)tileEntity;
            if (iLockableContainer instanceof TileEntityChest && block instanceof BlockChest) {
               iLockableContainer = ((BlockChest)block).getLockableContainer(world, blockPos);
            }

            if (iLockableContainer != null) {
               entityPlayer.displayGUIChest(iLockableContainer);
               return true;
            }
         } else if (tileEntity instanceof IInventory) {
            entityPlayer.displayGUIChest((IInventory)tileEntity);
            return true;
         }

         return false;
      } else {
         if (!entityPlayer.isSneaking() || entityPlayer.getHeldItem() == null) {
            IBlockState iBlockState = world.getBlockState(blockPos);
            if (iBlockState.getBlock().onBlockActivated(world, blockPos, iBlockState, entityPlayer, enumFacing, f, f2, f3)) {
               return true;
            }
         }

         if (itemStack == null) {
            return false;
         } else if (this.isCreative()) {
            int metadata = itemStack.getMetadata();
            int n = itemStack.stackSize;
            boolean flag = itemStack.onItemUse(entityPlayer, world, blockPos, enumFacing, f, f2, f3);
            itemStack.setItemDamage(metadata);
            itemStack.stackSize = n;
            return flag;
         } else {
            return itemStack.onItemUse(entityPlayer, world, blockPos, enumFacing, f, f2, f3);
         }
      }
   }

   public void setWorld(WorldServer worldServer) {
      this.theWorld = worldServer;
   }

   public void onBlockClicked(BlockPos blockPos, EnumFacing enumFacing) {
      if (this.isCreative()) {
         if (!this.theWorld.extinguishFire(null, blockPos, enumFacing)) {
            this.tryHarvestBlock(blockPos);
         }
      } else {
         Block block = this.theWorld.getBlockState(blockPos).getBlock();
         if (this.gameType.isAdventure()) {
            if (this.gameType == WorldSettings.GameType.SPECTATOR) {
               return;
            }

            if (!this.thisPlayerMP.isAllowEdit()) {
               ItemStack currentEquippedItem = this.thisPlayerMP.getCurrentEquippedItem();
               if (currentEquippedItem == null) {
                  return;
               }

               if (!currentEquippedItem.canDestroy(block)) {
                  return;
               }
            }
         }

         this.theWorld.extinguishFire(null, blockPos, enumFacing);
         this.initialDamage = this.curblockDamage;
         float f = 1.0F;
         if (block.getMaterial() != Material.air) {
            block.onBlockClicked(this.theWorld, blockPos, this.thisPlayerMP);
            f = block.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, blockPos);
         }

         if (block.getMaterial() != Material.air && f >= 1.0F) {
            this.tryHarvestBlock(blockPos);
         } else {
            this.isDestroyingBlock = true;
            this.destroyingBlockPos = blockPos;
            int n = (int)(f * 10.0F);
            this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), blockPos, n);
            this.durabilityRemainingOnBlock = n;
         }
      }
   }

   public void initializeGameType(WorldSettings.GameType gameType) {
      if (this.gameType == WorldSettings.GameType.NOT_SET) {
         this.gameType = gameType;
      }

      this.setGameType(this.gameType);
   }

   public void cancelDestroyingBlock() {
      this.isDestroyingBlock = false;
      this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), this.destroyingBlockPos, -1);
   }

   public boolean isCreative() {
      return this.gameType.isCreative();
   }

   public void setGameType(WorldSettings.GameType gameType) {
      this.gameType = gameType;
      gameType.configurePlayerCapabilities(this.thisPlayerMP.capabilities);
      this.thisPlayerMP.sendPlayerAbilities();
      this.thisPlayerMP
         .mcServer
         .getConfigurationManager()
         .sendPacketToAllPlayers(new S38PacketPlayerListItem(S38PacketPlayerListItem.Action.UPDATE_GAME_MODE, this.thisPlayerMP));
   }

   public ItemInWorldManager(World theWorld) {
      this.destroyingBlockPos = BlockPos.ORIGIN;
      this.delayedDestroyBlockPos = BlockPos.ORIGIN;
      this.durabilityRemainingOnBlock = -1;
      this.theWorld = theWorld;
   }

   public boolean survivalOrAdventure() {
      return this.gameType.isSurvivalOrAdventure();
   }

   public void blockRemoving(BlockPos blockPos) {
      if (blockPos.equals(this.destroyingBlockPos)) {
         int n = this.curblockDamage - this.initialDamage;
         Block block = this.theWorld.getBlockState(blockPos).getBlock();
         if (block.getMaterial() != Material.air) {
            float f = block.getPlayerRelativeBlockHardness(this.thisPlayerMP, this.thisPlayerMP.worldObj, blockPos) * (n + 1);
            if (f >= 0.7F) {
               this.isDestroyingBlock = false;
               this.theWorld.sendBlockBreakProgress(this.thisPlayerMP.getEntityId(), blockPos, -1);
               this.tryHarvestBlock(blockPos);
            } else if (!this.receivedFinishDiggingPacket) {
               this.isDestroyingBlock = false;
               this.receivedFinishDiggingPacket = true;
               this.delayedDestroyBlockPos = blockPos;
               this.initialBlockDamage = this.initialDamage;
            }
         }
      }
   }
}
