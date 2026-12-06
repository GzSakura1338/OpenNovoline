package net.minecraft.network;

import cc.novoline.misc.PacketImpl;
import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import com.google.common.primitives.Floats;
import com.google.common.util.concurrent.Futures;
import io.netty.buffer.Unpooled;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Set;
import net.minecraft.block.material.Material;
import net.minecraft.command.server.CommandBlockLogic;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityMinecartCommandBlock;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerBeacon;
import net.minecraft.inventory.ContainerMerchant;
import net.minecraft.inventory.ContainerRepair;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemEditableBook;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemWritableBook;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C01PacketChatMessage;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0BPacketEntityAction;
import net.minecraft.network.play.client.C0CPacketInput;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C10PacketCreativeInventoryAction;
import net.minecraft.network.play.client.C11PacketEnchantItem;
import net.minecraft.network.play.client.C12PacketUpdateSign;
import net.minecraft.network.play.client.C13PacketPlayerAbilities;
import net.minecraft.network.play.client.C14PacketTabComplete;
import net.minecraft.network.play.client.C15PacketClientSettings;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C18PacketSpectate;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.management.UserListBansEntry;
import net.minecraft.stats.AchievementList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatAllowedCharacters;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ITickable;
import net.minecraft.util.IntHashMap;
import net.minecraft.util.ReportedException;
import net.minecraft.world.WorldServer;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class NetHandlerPlayServer implements INetHandlerPlayServer, ITickable {
   private static final Logger logger = LogManager.getLogger();
   private final MinecraftServer serverController;
   private final IntHashMap<Short> pendingTransactions = new IntHashMap<>();
   public EntityPlayerMP playerEntity;
   private double lastPosY;
   private int keepAliveKey;
   private int itemDropThreshold;
   private int lastPositionUpdate;
   private boolean hasMoved = true;
   private int chatSpamThresholdCount;
   private double lastPosZ;
   private boolean processedMovePacket;
   private int floatingTickCount;
   private long lastSentPingPacket;
   private long lastPingTime;
   public final NetworkManager netManager;
   private double lastPosX;
   private int networkTickCount;

   @Override
   public void processPlayerDigging(C07PacketPlayerDigging c07PacketPlayerDigging) {
      PacketThreadUtil.handlePacket(c07PacketPlayerDigging, this, this.playerEntity.getServerForPlayer());
      WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      BlockPos position = c07PacketPlayerDigging.getPosition();
      this.playerEntity.markPlayerActive();
      switch (c07PacketPlayerDigging.getStatus()) {
         case DROP_ITEM:
            if (!this.playerEntity.isSpectator()) {
               this.playerEntity.setFakePlayer(false);
            }

            return;
         case DROP_ALL_ITEMS:
            if (!this.playerEntity.isSpectator()) {
               this.playerEntity.setFakePlayer(true);
            }

            return;
         case RELEASE_USE_ITEM:
            this.playerEntity.stopUsingItem();
            return;
         case START_DESTROY_BLOCK:
         case ABORT_DESTROY_BLOCK:
         case STOP_DESTROY_BLOCK:
            double d = this.playerEntity.posX - (position.getX() + 0.5);
            double d2 = this.playerEntity.posY - (position.getY() + 0.5) + 1.5;
            double d3 = this.playerEntity.posZ - (position.getZ() + 0.5);
            double d4 = d * d + d2 * d2 + d3 * d3;
            if (d4 > 36.0) {
               return;
            } else if (position.getY() >= this.serverController.getBuildLimit()) {
               return;
            } else {
               if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.START_DESTROY_BLOCK) {
                  if (!this.serverController.isBlockProtected(worldServer, position, this.playerEntity) && worldServer.getWorldBorder().contains(position)) {
                     this.playerEntity.theItemInWorldManager.onBlockClicked(position, c07PacketPlayerDigging.getFacing());
                  } else {
                     this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, position));
                  }
               } else {
                  if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.STOP_DESTROY_BLOCK) {
                     this.playerEntity.theItemInWorldManager.blockRemoving(position);
                  } else if (c07PacketPlayerDigging.getStatus() == C07PacketPlayerDigging.Action.ABORT_DESTROY_BLOCK) {
                     this.playerEntity.theItemInWorldManager.cancelDestroyingBlock();
                  }

                  if (worldServer.getBlockState(position).getBlock().getMaterial() != Material.air) {
                     this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, position));
                  }
               }

               return;
            }
         default:
            throw new IllegalArgumentException("Invalid player action");
      }
   }

   public void kickPlayerFromServer(String string) {
      final ChatComponentText chatComponentText = new ChatComponentText(string);
      this.netManager.sendPacket(new S40PacketDisconnect(chatComponentText), new GenericFutureListener<Future<? super Void>>() {
         @Override
         public void operationComplete(Future<? super Void> future) throws Exception {
            NetHandlerPlayServer.this.netManager.closeChannel(chatComponentText);
         }
      });
      this.netManager.disableAutoRead();
      Futures.getUnchecked(this.serverController.addScheduledTask(new Runnable() {
         public void run() {
            NetHandlerPlayServer.this.netManager.checkDisconnected();
         }
      }));
   }

   @Override
   public void processEnchantItem(C11PacketEnchantItem c11PacketEnchantItem) {
      PacketThreadUtil.handlePacket(c11PacketEnchantItem, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      if (this.playerEntity.openContainer.windowId == c11PacketEnchantItem.getWindowId()
         && this.playerEntity.openContainer.getCanCraft(this.playerEntity)
         && !this.playerEntity.isSpectator()) {
         this.playerEntity.openContainer.enchantItem(this.playerEntity, c11PacketEnchantItem.getButton());
         this.playerEntity.openContainer.detectAndSendChanges();
      }
   }

   public NetworkManager getNetworkManager() {
      return this.netManager;
   }

   @Override
   public void processPlayerBlockPlacement(C08PacketPlayerBlockPlacement c08PacketPlayerBlockPlacement) {
      PacketThreadUtil.handlePacket(c08PacketPlayerBlockPlacement, this, this.playerEntity.getServerForPlayer());
      WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      ItemStack currentItem = this.playerEntity.inventory.getCurrentItem();
      boolean flag = false;
      BlockPos position = c08PacketPlayerBlockPlacement.getPosition();
      EnumFacing enumFacing = EnumFacing.getFront(c08PacketPlayerBlockPlacement.getPlacedBlockDirection());
      this.playerEntity.markPlayerActive();
      if (c08PacketPlayerBlockPlacement.getPlacedBlockDirection() == 255) {
         if (currentItem == null) {
            return;
         }

         this.playerEntity.theItemInWorldManager.tryUseItem(this.playerEntity, worldServer, currentItem);
      } else if (position.getY() < this.serverController.getBuildLimit() - 1 || enumFacing != EnumFacing.UP && position.getY() < this.serverController.getBuildLimit()) {
         if (this.hasMoved
            && this.playerEntity.getDistanceSq(position.getX() + 0.5, position.getY() + 0.5, position.getZ() + 0.5) < 64.0
            && !this.serverController.isBlockProtected(worldServer, position, this.playerEntity)
            && worldServer.getWorldBorder().contains(position)) {
            this.playerEntity
               .theItemInWorldManager
               .activateBlockOrUseItem(
                  this.playerEntity, worldServer, currentItem, position, enumFacing, c08PacketPlayerBlockPlacement.getPlacedBlockOffsetX(), c08PacketPlayerBlockPlacement.getPlacedBlockOffsetY(), c08PacketPlayerBlockPlacement.getPlacedBlockOffsetZ()
               );
         }

         flag = true;
      } else {
         ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("build.tooHigh", this.serverController.getBuildLimit());
         chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
         this.playerEntity.playerNetServerHandler.sendPacket(new S02PacketChat(chatComponentTranslation));
         flag = true;
      }

      if (flag) {
         this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, position));
         this.playerEntity.playerNetServerHandler.sendPacket(new S23PacketBlockChange(worldServer, position.offset(enumFacing)));
      }

      currentItem = this.playerEntity.inventory.getCurrentItem();
      if (currentItem != null && currentItem.stackSize == 0) {
         this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = null;
         currentItem = null;
      }

      if (currentItem == null || currentItem.getMaxItemUseDuration() == 0) {
         this.playerEntity.isChangingQuantityOnly = true;
         this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem] = ItemStack.copyItemStack(
            this.playerEntity.inventory.mainInventory[this.playerEntity.inventory.currentItem]
         );
         Slot slot = this.playerEntity.openContainer.getSlotFromInventory(this.playerEntity.inventory, this.playerEntity.inventory.currentItem);
         this.playerEntity.openContainer.detectAndSendChanges();
         this.playerEntity.isChangingQuantityOnly = false;
         if (!ItemStack.areItemStacksEqual(this.playerEntity.inventory.getCurrentItem(), c08PacketPlayerBlockPlacement.getStack())) {
            this.sendPacket(new S2FPacketSetSlot(this.playerEntity.openContainer.windowId, slot.slotNumber, this.playerEntity.inventory.getCurrentItem()));
         }
      }
   }

   private void handleSlashCommand(String string) {
      this.serverController.getCommandManager().executeCommand(this.playerEntity, string);
   }

   @Override
   public void processUseEntity(C02PacketUseEntity c02PacketUseEntity) {
      PacketThreadUtil.handlePacket(c02PacketUseEntity, this, this.playerEntity.getServerForPlayer());
      WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      Entity entity = c02PacketUseEntity.getEntityFromWorld(worldServer);
      this.playerEntity.markPlayerActive();
      if (entity != null) {
         boolean flag = this.playerEntity.canEntityBeSeen(entity);
         double d = 36.0;
         if (!flag) {
            d = 9.0;
         }

         if (this.playerEntity.getDistanceSqToEntity(entity) < d) {
            if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.INTERACT) {
               this.playerEntity.interactWith(entity);
            } else if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.INTERACT_AT) {
               entity.interactAt(this.playerEntity, c02PacketUseEntity.getHitVec());
            } else if (c02PacketUseEntity.getAction() == C02PacketUseEntity.Action.ATTACK) {
               if (entity instanceof EntityItem || entity instanceof EntityXPOrb || entity instanceof EntityArrow || entity == this.playerEntity) {
                  this.kickPlayerFromServer("Attempting to attack an invalid entity");
                  this.serverController.logWarning("Player " + this.playerEntity.getName() + " tried to attack an invalid entity");
                  return;
               }

               this.playerEntity.attackTargetEntityWithCurrentItem(entity);
            }
         }
      }
   }

   @Override
   public void processCloseWindow(C0DPacketCloseWindow c0DPacketCloseWindow) {
      PacketThreadUtil.handlePacket(c0DPacketCloseWindow, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.closeContainer();
   }

   @Override
   public void processConfirmTransaction(C0FPacketConfirmTransaction c0FPacketConfirmTransaction) {
      PacketThreadUtil.handlePacket(c0FPacketConfirmTransaction, this, this.playerEntity.getServerForPlayer());
      Short shortValue = this.pendingTransactions.lookup(this.playerEntity.openContainer.windowId);
      if (shortValue != null
         && c0FPacketConfirmTransaction.getUid() == shortValue
         && this.playerEntity.openContainer.windowId == c0FPacketConfirmTransaction.getWindowId()
         && !this.playerEntity.openContainer.getCanCraft(this.playerEntity)
         && !this.playerEntity.isSpectator()) {
         this.playerEntity.openContainer.setCanCraft(this.playerEntity, true);
      }
   }

   @Override
   public void update() {
      this.processedMovePacket = false;
      this.networkTickCount++;
      this.serverController.theProfiler.startSection("keepAlive");
      if (this.networkTickCount - this.lastSentPingPacket > 40L) {
         this.lastSentPingPacket = this.networkTickCount;
         this.lastPingTime = this.currentTimeMillis();
         this.keepAliveKey = (int)this.lastPingTime;
         this.sendPacket(new S00PacketKeepAlive(this.keepAliveKey));
      }

      this.serverController.theProfiler.endSection();
      if (this.chatSpamThresholdCount > 0) {
         this.chatSpamThresholdCount--;
      }

      if (this.itemDropThreshold > 0) {
         this.itemDropThreshold--;
      }

      if (this.playerEntity.getLastActiveTime() > 0L
         && this.serverController.getMaxPlayerIdleMinutes() > 0
         && System.currentTimeMillis() - this.playerEntity.getLastActiveTime() > this.serverController.getMaxPlayerIdleMinutes() * 1000L * 60L) {
         this.kickPlayerFromServer("You have been idle for too long!");
      }
   }

   @Override
   public void processHeldItemChange(C09PacketHeldItemChange c09PacketHeldItemChange) {
      PacketThreadUtil.handlePacket(c09PacketHeldItemChange, this, this.playerEntity.getServerForPlayer());
      if (c09PacketHeldItemChange.getSlotId() >= 0 && c09PacketHeldItemChange.getSlotId() < 9) {
         this.playerEntity.inventory.currentItem = c09PacketHeldItemChange.getSlotId();
         this.playerEntity.markPlayerActive();
      } else {
         logger.warn(this.playerEntity.getName() + " tried to set an invalid carried item");
      }
   }

   @Override
   public void processClientStatus(C16PacketClientStatus c16PacketClientStatus) {
      PacketThreadUtil.handlePacket(c16PacketClientStatus, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      C16PacketClientStatus.EnumState status = c16PacketClientStatus.getStatus();
      switch (status) {
         case PERFORM_RESPAWN:
            if (this.playerEntity.playerConqueredTheEnd) {
               this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, true);
            } else if (this.playerEntity.getServerForPlayer().getWorldInfo().isHardcoreModeEnabled()) {
               if (this.serverController.isSinglePlayer() && this.playerEntity.getName().equals(this.serverController.getServerOwner())) {
                  this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
                  this.serverController.deleteWorldAndStopServer();
               } else {
                  UserListBansEntry userListBansEntry = new UserListBansEntry(
                     this.playerEntity.getGameProfile(), null, "(You just lost the game)", null, "Death in Hardcore"
                  );
                  this.serverController.getConfigurationManager().getBannedPlayers().addEntry(userListBansEntry);
                  this.playerEntity.playerNetServerHandler.kickPlayerFromServer("You have died. Game over, man, it's game over!");
               }
            } else {
               if (this.playerEntity.getHealth() > 0.0F) {
                  return;
               }

               this.playerEntity = this.serverController.getConfigurationManager().recreatePlayerEntity(this.playerEntity, 0, false);
            }
            break;
         case REQUEST_STATS:
            this.playerEntity.getStatFile().sendStats(this.playerEntity);
            break;
         case OPEN_INVENTORY_ACHIEVEMENT:
            this.playerEntity.triggerAchievement(AchievementList.openInventory);
      }
   }

   @Override
   public void processClickWindow(C0EPacketClickWindow c0EPacketClickWindow) {
      PacketThreadUtil.handlePacket(c0EPacketClickWindow, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      if (this.playerEntity.openContainer.windowId == c0EPacketClickWindow.getWindowId() && this.playerEntity.openContainer.getCanCraft(this.playerEntity)) {
         if (this.playerEntity.isSpectator()) {
            ArrayList arrayList = Lists.newArrayList();

            for (int i = 0; i < this.playerEntity.openContainer.inventorySlots.size(); i++) {
               arrayList.add(((Slot)this.playerEntity.openContainer.inventorySlots.get(i)).getStack());
            }

            this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, arrayList);
         } else {
            ItemStack itemStack = this.playerEntity.openContainer.slotClick(c0EPacketClickWindow.getSlotId(), c0EPacketClickWindow.getUsedButton(), c0EPacketClickWindow.getMode(), this.playerEntity);
            if (ItemStack.areItemStacksEqual(c0EPacketClickWindow.getClickedItem(), itemStack)) {
               this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(c0EPacketClickWindow.getWindowId(), c0EPacketClickWindow.getActionNumber(), true));
               this.playerEntity.isChangingQuantityOnly = true;
               this.playerEntity.openContainer.detectAndSendChanges();
               this.playerEntity.updateHeldItem();
               this.playerEntity.isChangingQuantityOnly = false;
            } else {
               this.pendingTransactions.addKey(this.playerEntity.openContainer.windowId, c0EPacketClickWindow.getActionNumber());
               this.playerEntity.playerNetServerHandler.sendPacket(new S32PacketConfirmTransaction(c0EPacketClickWindow.getWindowId(), c0EPacketClickWindow.getActionNumber(), false));
               this.playerEntity.openContainer.setCanCraft(this.playerEntity, false);
               ArrayList arrayList2 = Lists.newArrayList();

               for (int j = 0; j < this.playerEntity.openContainer.inventorySlots.size(); j++) {
                  arrayList2.add(((Slot)this.playerEntity.openContainer.inventorySlots.get(j)).getStack());
               }

               this.playerEntity.updateCraftingInventory(this.playerEntity.openContainer, arrayList2);
            }
         }
      }
   }

   @Override
   public void processKeepAlive(C00PacketKeepAlive c00PacketKeepAlive) {
      if (c00PacketKeepAlive.getKey() == this.keepAliveKey) {
         int n = (int)(this.currentTimeMillis() - this.lastPingTime);
         this.playerEntity.ping = (this.playerEntity.ping * 3 + n) / 4;
      }
   }

   private long currentTimeMillis() {
      return System.nanoTime() / 1000000L;
   }

   @Override
   public void processUpdateSign(C12PacketUpdateSign c12PacketUpdateSign) {
      PacketThreadUtil.handlePacket(c12PacketUpdateSign, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
      BlockPos position = c12PacketUpdateSign.getPosition();
      if (worldServer.isBlockLoaded(position)) {
         TileEntity tileEntity = worldServer.getTileEntity(position);
         if (!(tileEntity instanceof TileEntitySign)) {
            return;
         }

         TileEntitySign tileEntitySign = (TileEntitySign)tileEntity;
         if (!tileEntitySign.getIsEditable() || tileEntitySign.getPlayer() != this.playerEntity) {
            this.serverController.logWarning("Player " + this.playerEntity.getName() + " just tried to change non-editable sign");
            return;
         }

         IChatComponent[] lines = c12PacketUpdateSign.getLines();

         for (int i = 0; i < lines.length; i++) {
            tileEntitySign.signText[i] = new ChatComponentText(EnumChatFormatting.getTextWithoutFormattingCodes(lines[i].getUnformattedText()));
         }

         tileEntitySign.markDirty();
         worldServer.markBlockForUpdate(position);
      }
   }

   public void setPlayerLocation(double d, double d2, double d3, float f, float f2, Set<S08PacketPlayerPosLook.EnumFlags> set) {
      this.hasMoved = false;
      this.lastPosX = d;
      this.lastPosY = d2;
      this.lastPosZ = d3;
      if (set.contains(S08PacketPlayerPosLook.EnumFlags.X)) {
         this.lastPosX = this.lastPosX + this.playerEntity.posX;
      }

      if (set.contains(S08PacketPlayerPosLook.EnumFlags.Y)) {
         this.lastPosY = this.lastPosY + this.playerEntity.posY;
      }

      if (set.contains(S08PacketPlayerPosLook.EnumFlags.Z)) {
         this.lastPosZ = this.lastPosZ + this.playerEntity.posZ;
      }

      float f3 = f;
      float f4 = f2;
      if (set.contains(S08PacketPlayerPosLook.EnumFlags.Y_ROT)) {
         f3 = f + this.playerEntity.rotationYaw;
      }

      if (set.contains(S08PacketPlayerPosLook.EnumFlags.X_ROT)) {
         f4 = f2 + this.playerEntity.rotationPitch;
      }

      this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, f3, f4);
      this.playerEntity.playerNetServerHandler.sendPacket(new S08PacketPlayerPosLook(d, d2, d3, f, f2, set));
   }

   @Override
   public void handleAnimation(C0APacketAnimation c0APacketAnimation) {
      PacketThreadUtil.handlePacket(c0APacketAnimation, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      this.playerEntity.swingItem();
   }

   @Override
   public void processCreativeInventoryAction(C10PacketCreativeInventoryAction c10PacketCreativeInventoryAction) {
      PacketThreadUtil.handlePacket(c10PacketCreativeInventoryAction, this, this.playerEntity.getServerForPlayer());
      if (this.playerEntity.theItemInWorldManager.isCreative()) {
         boolean flag = c10PacketCreativeInventoryAction.getSlotId() < 0;
         ItemStack stack = c10PacketCreativeInventoryAction.getStack();
         if (stack != null && stack.hasTagCompound() && stack.getTagCompound().hasKey("BlockEntityTag", 10)) {
            NBTTagCompound nbtTagCompound = stack.getTagCompound().getCompoundTag("BlockEntityTag");
            if (nbtTagCompound.hasKey("x") && nbtTagCompound.hasKey("y") && nbtTagCompound.hasKey("z")) {
               BlockPos blockPos = new BlockPos(nbtTagCompound.getInteger("x"), nbtTagCompound.getInteger("y"), nbtTagCompound.getInteger("z"));
               TileEntity tileEntity = this.playerEntity.worldObj.getTileEntity(blockPos);
               if (tileEntity != null) {
                  NBTTagCompound nbtTagCompound2 = new NBTTagCompound();
                  tileEntity.writeToNBT(nbtTagCompound2);
                  nbtTagCompound2.removeTag("x");
                  nbtTagCompound2.removeTag("y");
                  nbtTagCompound2.removeTag("z");
                  stack.setTagInfo("BlockEntityTag", nbtTagCompound2);
               }
            }
         }

         boolean flag2 = c10PacketCreativeInventoryAction.getSlotId() >= 1 && c10PacketCreativeInventoryAction.getSlotId() < 36 + 9;
         boolean flag3 = stack == null || stack.getItem() != null;
         boolean flag4 = stack == null || stack.getMetadata() >= 0 && stack.stackSize <= 64 && stack.stackSize > 0;
         if (flag2 && flag3 && flag4) {
            this.playerEntity.inventoryContainer.putStackInSlot(c10PacketCreativeInventoryAction.getSlotId(), stack);
            this.playerEntity.inventoryContainer.setCanCraft(this.playerEntity, true);
         } else if (flag && flag3 && flag4 && this.itemDropThreshold < 200) {
            this.itemDropThreshold += 20;
            EntityItem entityItem = this.playerEntity.dropPlayerItemWithRandomChoice(stack, true);
            if (entityItem != null) {
               entityItem.setAgeToCreativeDespawnTime();
            }
         }
      }
   }

   public NetHandlerPlayServer(MinecraftServer serverController, NetworkManager networkManager, EntityPlayerMP entityPlayerMP) {
      this.serverController = serverController;
      this.netManager = networkManager;
      networkManager.setNetHandler(this);
      this.playerEntity = entityPlayerMP;
      entityPlayerMP.playerNetServerHandler = this;
   }

   @Override
   public void handleResourcePackStatus(C19PacketResourcePackStatus c19PacketResourcePackStatus) {
   }

   @Override
   public void processClientSettings(C15PacketClientSettings c15PacketClientSettings) {
      PacketThreadUtil.handlePacket(c15PacketClientSettings, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.handleClientSettings(c15PacketClientSettings);
   }

   @Override
   public void onDisconnect(IChatComponent iChatComponent) {
      logger.info(this.playerEntity.getName() + " lost connection: " + iChatComponent);
      this.serverController.refreshStatusNextTick();
      ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("multiplayer.player.left", this.playerEntity.getDisplayName());
      chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.YELLOW);
      this.serverController.getConfigurationManager().sendChatMsg(chatComponentTranslation);
      this.playerEntity.mountEntityAndWakeUp();
      this.serverController.getConfigurationManager().playerLoggedOut(this.playerEntity);
      if (this.serverController.isSinglePlayer() && this.playerEntity.getName().equals(this.serverController.getServerOwner())) {
         logger.info("Stopping singleplayer server as player logged out");
         this.serverController.initiateShutdown();
      }
   }

   @Override
   public void handleAnimation(PacketImpl packetImpl) {
   }

   @Override
   public void handleSpectate(C18PacketSpectate c18PacketSpectate) {
      PacketThreadUtil.handlePacket(c18PacketSpectate, this, this.playerEntity.getServerForPlayer());
      if (this.playerEntity.isSpectator()) {
         Entity entity = null;

         for (WorldServer worldServer : this.serverController.worldServers) {
            if (worldServer != null) {
               entity = c18PacketSpectate.getEntity(worldServer);
               if (entity != null) {
                  break;
               }
            }
         }

         if (entity != null) {
            this.playerEntity.setSpectatingEntity(this.playerEntity);
            this.playerEntity.mountEntity(null);
            if (entity.worldObj != this.playerEntity.worldObj) {
               WorldServer serverForPlayer = this.playerEntity.getServerForPlayer();
               WorldServer worldServer3 = (WorldServer)entity.worldObj;
               this.playerEntity.dimension = entity.dimension;
               this.sendPacket(
                  new S07PacketRespawn(
                     this.playerEntity.dimension,
                     serverForPlayer.getDifficulty(),
                     serverForPlayer.getWorldInfo().getTerrainType(),
                     this.playerEntity.theItemInWorldManager.getGameType()
                  )
               );
               serverForPlayer.removePlayerEntityDangerously(this.playerEntity);
               this.playerEntity.isDead = false;
               this.playerEntity.setLocationAndAngles(entity.posX, entity.posY, entity.posZ, entity.rotationYaw, entity.rotationPitch);
               if (this.playerEntity.isEntityAlive()) {
                  serverForPlayer.updateEntityWithOptionalForce(this.playerEntity, false);
                  worldServer3.spawnEntityInWorld(this.playerEntity);
                  worldServer3.updateEntityWithOptionalForce(this.playerEntity, false);
               }

               this.playerEntity.setWorld(worldServer3);
               this.serverController.getConfigurationManager().preparePlayer(this.playerEntity, serverForPlayer);
               this.playerEntity.setPositionAndUpdate(entity.posX, entity.posY, entity.posZ);
               this.playerEntity.theItemInWorldManager.setWorld(worldServer3);
               this.serverController.getConfigurationManager().updateTimeAndWeatherForPlayer(this.playerEntity, worldServer3);
               this.serverController.getConfigurationManager().syncPlayerInventory(this.playerEntity);
            } else {
               this.playerEntity.setPositionAndUpdate(entity.posX, entity.posY, entity.posZ);
            }
         }
      }
   }

   @Override
   public void processEntityAction(C0BPacketEntityAction c0BPacketEntityAction) {
      PacketThreadUtil.handlePacket(c0BPacketEntityAction, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.markPlayerActive();
      switch (c0BPacketEntityAction.getAction()) {
         case START_SNEAKING:
            this.playerEntity.setSneaking(true);
            break;
         case STOP_SNEAKING:
            this.playerEntity.setSneaking(false);
            break;
         case START_SPRINTING:
            this.playerEntity.setSprinting(true);
            break;
         case STOP_SPRINTING:
            this.playerEntity.setSprinting(false);
            break;
         case STOP_SLEEPING:
            this.playerEntity.wakeUpPlayer(false, true, true);
            this.hasMoved = false;
            break;
         case RIDING_JUMP:
            if (this.playerEntity.ridingEntity instanceof EntityHorse) {
               ((EntityHorse)this.playerEntity.ridingEntity).setJumpPower(c0BPacketEntityAction.getAuxData());
            }
            break;
         case OPEN_INVENTORY:
            if (this.playerEntity.ridingEntity instanceof EntityHorse) {
               ((EntityHorse)this.playerEntity.ridingEntity).openGUI(this.playerEntity);
            }
            break;
         default:
            throw new IllegalArgumentException("Invalid client command!");
      }
   }

   public void setPlayerLocation(double d, double d2, double d3, float f, float f2) {
      this.setPlayerLocation(d, d2, d3, f, f2, Collections.emptySet());
   }

   @Override
   public void processPlayerAbilities(C13PacketPlayerAbilities c13PacketPlayerAbilities) {
      PacketThreadUtil.handlePacket(c13PacketPlayerAbilities, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.capabilities.setIsFlying(c13PacketPlayerAbilities.isFlying() && this.playerEntity.capabilities.isAllowFlying());
   }

   @Override
   public void processChatMessage(C01PacketChatMessage c01PacketChatMessage) {
      PacketThreadUtil.handlePacket(c01PacketChatMessage, this, this.playerEntity.getServerForPlayer());
      if (this.playerEntity.getChatVisibility() == EntityPlayer.EnumChatVisibility.HIDDEN) {
         ChatComponentTranslation chatComponentTranslation = new ChatComponentTranslation("chat.cannotSend");
         chatComponentTranslation.getChatStyle().setColor(EnumChatFormatting.RED);
         this.sendPacket(new S02PacketChat(chatComponentTranslation));
      } else {
         this.playerEntity.markPlayerActive();
         String message = c01PacketChatMessage.getMessage();
         message = StringUtils.normalizeSpace(message);

         for (int i = 0; i < message.length(); i++) {
            if (!ChatAllowedCharacters.isAllowedCharacter(message.charAt(i))) {
               this.kickPlayerFromServer("Illegal characters in chat");
               return;
            }
         }

         if (message.startsWith("/")) {
            this.handleSlashCommand(message);
         } else {
            ChatComponentTranslation chatComponentTranslation2 = new ChatComponentTranslation("chat.type.text", this.playerEntity.getDisplayName(), message);
            this.serverController.getConfigurationManager().sendChatMsgImpl(chatComponentTranslation2, false);
         }

         this.chatSpamThresholdCount += 20;
         if (this.chatSpamThresholdCount > 200 && !this.serverController.getConfigurationManager().canSendCommands(this.playerEntity.getGameProfile())) {
            this.kickPlayerFromServer("disconnect.spam");
         }
      }
   }

   private boolean isMovePacketInvalid(C03PacketPlayer c03PacketPlayer) {
      return !Doubles.isFinite(c03PacketPlayer.getPositionX())
         || !Doubles.isFinite(c03PacketPlayer.getPositionY())
         || !Doubles.isFinite(c03PacketPlayer.getPositionZ())
         || !Floats.isFinite(c03PacketPlayer.getPitch())
         || !Floats.isFinite(c03PacketPlayer.getYaw());
   }

   @Override
   public void processTabComplete(C14PacketTabComplete c14PacketTabComplete) {
      PacketThreadUtil.handlePacket(c14PacketTabComplete, this, this.playerEntity.getServerForPlayer());
      ArrayList arrayList = Lists.newArrayList();
      arrayList.addAll(this.serverController.getTabCompletions(this.playerEntity, c14PacketTabComplete.getMessage(), c14PacketTabComplete.getTargetBlock()));
      this.playerEntity.playerNetServerHandler.sendPacket(new S3APacketTabComplete((String[])arrayList.toArray(new String[0])));
   }

   @Override
   public void processVanilla250Packet(C17PacketCustomPayload c17PacketCustomPayload) {
      PacketThreadUtil.handlePacket(c17PacketCustomPayload, this, this.playerEntity.getServerForPlayer());
      if ("MC|BEdit".equals(c17PacketCustomPayload.getChannelName())) {
         PacketBuffer packetBuffer = new PacketBuffer(Unpooled.wrappedBuffer(c17PacketCustomPayload.getBufferData()));

         try {
            ItemStack itemStack = packetBuffer.readItemStackFromBuffer();
            if (itemStack == null) {
               return;
            }

            if (!ItemWritableBook.isNBTValid(itemStack.getTagCompound())) {
               throw new IOException("Invalid book tag!");
            }

            ItemStack itemStack2 = this.playerEntity.inventory.getCurrentItem();
            if (itemStack2 == null) {
               return;
            }

            if (itemStack.getItem() == Items.writable_book && itemStack.getItem() == itemStack2.getItem()) {
               itemStack2.setTagInfo("pages", itemStack.getTagCompound().getTagList("pages", 8));
            }
         } catch (Exception exception) {
            logger.error("Couldn't handle book info", exception);
            return;
         } finally {
            packetBuffer.release();
         }
      } else if ("MC|BSign".equals(c17PacketCustomPayload.getChannelName())) {
         PacketBuffer packetBuffer2 = new PacketBuffer(Unpooled.wrappedBuffer(c17PacketCustomPayload.getBufferData()));

         try {
            ItemStack itemStack3 = packetBuffer2.readItemStackFromBuffer();
            if (itemStack3 == null) {
               return;
            }

            if (!ItemEditableBook.validBookTagContents(itemStack3.getTagCompound())) {
               throw new IOException("Invalid book tag!");
            }

            ItemStack currentItem = this.playerEntity.inventory.getCurrentItem();
            if (currentItem == null) {
               return;
            }

            if (itemStack3.getItem() == Items.written_book && currentItem.getItem() == Items.writable_book) {
               currentItem.setTagInfo("author", new NBTTagString(this.playerEntity.getName()));
               currentItem.setTagInfo("title", new NBTTagString(itemStack3.getTagCompound().getString("title")));
               currentItem.setTagInfo("pages", itemStack3.getTagCompound().getTagList("pages", 8));
               currentItem.setItem(Items.written_book);
            }
         } catch (Exception exception2) {
            logger.error("Couldn't sign book", exception2);
            return;
         } finally {
            packetBuffer2.release();
         }
      } else {
         if ("MC|TrSel".equals(c17PacketCustomPayload.getChannelName())) {
            try {
               int n = c17PacketCustomPayload.getBufferData().readInt();
               Container container = this.playerEntity.openContainer;
               if (container instanceof ContainerMerchant) {
                  ((ContainerMerchant)container).setCurrentRecipeIndex(n);
               }
            } catch (Exception exception3) {
               logger.error("Couldn't select trade", exception3);
            }
         } else if ("MC|AdvCdm".equals(c17PacketCustomPayload.getChannelName())) {
            if (!this.serverController.isCommandBlockEnabled()) {
               this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notEnabled"));
            } else if (this.playerEntity.canCommandSenderUseCommand(2, "") && this.playerEntity.capabilities.isCreativeMode()) {
               PacketBuffer packetBuffer3 = c17PacketCustomPayload.getBufferData();

               try {
                  byte b = packetBuffer3.readByte();
                  CommandBlockLogic commandBlockLogic = null;
                  if (b == 0) {
                     TileEntity tileEntity = this.playerEntity.worldObj.getTileEntity(new BlockPos(packetBuffer3.readInt(), packetBuffer3.readInt(), packetBuffer3.readInt()));
                     if (tileEntity instanceof TileEntityCommandBlock) {
                        commandBlockLogic = ((TileEntityCommandBlock)tileEntity).getCommandBlockLogic();
                     }
                  } else if (b == 1) {
                     Entity entity = this.playerEntity.worldObj.getEntityByID(packetBuffer3.readInt());
                     if (entity instanceof EntityMinecartCommandBlock) {
                        commandBlockLogic = ((EntityMinecartCommandBlock)entity).getCommandBlockLogic();
                     }
                  }

                  String string = packetBuffer3.readStringFromBuffer(packetBuffer3.readableBytes());
                  boolean flag = packetBuffer3.readBoolean();
                  if (commandBlockLogic != null) {
                     commandBlockLogic.setCommand(string);
                     commandBlockLogic.setTrackOutput(flag);
                     if (!flag) {
                        commandBlockLogic.setLastOutput(null);
                     }

                     commandBlockLogic.updateCommand();
                     this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.setCommand.success", string));
                  }
               } catch (Exception exception4) {
                  logger.error("Couldn't set command block", exception4);
               } finally {
                  packetBuffer3.release();
               }
            } else {
               this.playerEntity.addChatMessage(new ChatComponentTranslation("advMode.notAllowed"));
            }
         } else if ("MC|Beacon".equals(c17PacketCustomPayload.getChannelName())) {
            if (this.playerEntity.openContainer instanceof ContainerBeacon) {
               try {
                  PacketBuffer bufferData = c17PacketCustomPayload.getBufferData();
                  int n2 = bufferData.readInt();
                  int n3 = bufferData.readInt();
                  ContainerBeacon containerBeacon = (ContainerBeacon)this.playerEntity.openContainer;
                  Slot slot = containerBeacon.getSlot(0);
                  if (slot.getHasStack()) {
                     slot.decrStackSize(1);
                     IInventory beaconInventory = containerBeacon.getBeaconInventory();
                     beaconInventory.setField(1, n2);
                     beaconInventory.setField(2, n3);
                     beaconInventory.markDirty();
                  }
               } catch (Exception exception5) {
                  logger.error("Couldn't set beacon", exception5);
               }
            }
         } else if ("MC|ItemName".equals(c17PacketCustomPayload.getChannelName()) && this.playerEntity.openContainer instanceof ContainerRepair) {
            ContainerRepair containerRepair = (ContainerRepair)this.playerEntity.openContainer;
            if (c17PacketCustomPayload.getBufferData() != null && c17PacketCustomPayload.getBufferData().readableBytes() >= 1) {
               String string2 = ChatAllowedCharacters.filterAllowedCharacters(c17PacketCustomPayload.getBufferData().readStringFromBuffer(32767));
               if (string2.length() <= 30) {
                  containerRepair.updateItemName(string2);
               }
            } else {
               containerRepair.updateItemName("");
            }
         }
      }
   }

   @Override
   public void processPlayer(C03PacketPlayer c03PacketPlayer) {
      PacketThreadUtil.handlePacket(c03PacketPlayer, this, this.playerEntity.getServerForPlayer());
      if (this.isMovePacketInvalid(c03PacketPlayer)) {
         this.kickPlayerFromServer("Invalid move packet received");
      } else {
         WorldServer worldServer = this.serverController.worldServerForDimension(this.playerEntity.dimension);
         this.processedMovePacket = true;
         if (!this.playerEntity.playerConqueredTheEnd) {
            double d = this.playerEntity.posX;
            double d2 = this.playerEntity.posY;
            double d3 = this.playerEntity.posZ;
            double d4 = 0.0;
            double d5 = c03PacketPlayer.getPositionX() - this.lastPosX;
            double d6 = c03PacketPlayer.getPositionY() - this.lastPosY;
            double d7 = c03PacketPlayer.getPositionZ() - this.lastPosZ;
            if (c03PacketPlayer.isMoving()) {
               d4 = d5 * d5 + d6 * d6 + d7 * d7;
               if (!this.hasMoved && d4 < 0.25) {
                  this.hasMoved = true;
               }
            }

            if (this.hasMoved) {
               this.lastPositionUpdate = this.networkTickCount;
               if (this.playerEntity.ridingEntity != null) {
                  float f = this.playerEntity.rotationYaw;
                  float f2 = this.playerEntity.rotationPitch;
                  this.playerEntity.ridingEntity.updateRiderPosition();
                  double d8 = this.playerEntity.posX;
                  double d9 = this.playerEntity.posY;
                  double d10 = this.playerEntity.posZ;
                  if (c03PacketPlayer.getRotating()) {
                     f = c03PacketPlayer.getYaw();
                     f2 = c03PacketPlayer.getPitch();
                  }

                  this.playerEntity.onGround = c03PacketPlayer.isOnGround();
                  this.playerEntity.onUpdateEntity();
                  this.playerEntity.setPositionAndRotation(d8, d9, d10, f, f2);
                  if (this.playerEntity.ridingEntity != null) {
                     this.playerEntity.ridingEntity.updateRiderPosition();
                  }

                  this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
                  if (this.playerEntity.ridingEntity != null) {
                     if (d4 > 4.0) {
                        Entity entity = this.playerEntity.ridingEntity;
                        this.playerEntity.playerNetServerHandler.sendPacket(new S18PacketEntityTeleport(entity));
                        this.setPlayerLocation(
                           this.playerEntity.posX,
                           this.playerEntity.posY,
                           this.playerEntity.posZ,
                           this.playerEntity.rotationYaw,
                           this.playerEntity.rotationPitch
                        );
                     }

                     this.playerEntity.ridingEntity.isAirBorne = true;
                  }

                  if (this.hasMoved) {
                     this.lastPosX = this.playerEntity.posX;
                     this.lastPosY = this.playerEntity.posY;
                     this.lastPosZ = this.playerEntity.posZ;
                  }

                  worldServer.updateEntity(this.playerEntity);
                  return;
               }

               if (this.playerEntity.isPlayerSleeping()) {
                  this.playerEntity.onUpdateEntity();
                  this.playerEntity
                     .setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                  worldServer.updateEntity(this.playerEntity);
                  return;
               }

               double d11 = this.playerEntity.posY;
               this.lastPosX = this.playerEntity.posX;
               this.lastPosY = this.playerEntity.posY;
               this.lastPosZ = this.playerEntity.posZ;
               double d12 = this.playerEntity.posX;
               double d13 = this.playerEntity.posY;
               double d14 = this.playerEntity.posZ;
               float f3 = this.playerEntity.rotationYaw;
               float f4 = this.playerEntity.rotationPitch;
               if (c03PacketPlayer.isMoving() && c03PacketPlayer.getPositionY() == -999.0) {
                  c03PacketPlayer.setMoving(false);
               }

               if (c03PacketPlayer.isMoving()) {
                  d12 = c03PacketPlayer.getPositionX();
                  d13 = c03PacketPlayer.getPositionY();
                  d14 = c03PacketPlayer.getPositionZ();
                  if (Math.abs(c03PacketPlayer.getPositionX()) > 3.0E7 || Math.abs(c03PacketPlayer.getPositionZ()) > 3.0E7) {
                     this.kickPlayerFromServer("Illegal position");
                     return;
                  }
               }

               if (c03PacketPlayer.getRotating()) {
                  f3 = c03PacketPlayer.getYaw();
                  f4 = c03PacketPlayer.getPitch();
               }

               this.playerEntity.onUpdateEntity();
               this.playerEntity.setPositionAndRotation(this.lastPosX, this.lastPosY, this.lastPosZ, f3, f4);
               if (!this.hasMoved) {
                  return;
               }

               double d15 = d12 - this.playerEntity.posX;
               double d16 = d13 - this.playerEntity.posY;
               double d17 = d14 - this.playerEntity.posZ;
               double d18 = this.playerEntity.motionX * this.playerEntity.motionX
                  + this.playerEntity.motionY * this.playerEntity.motionY
                  + this.playerEntity.motionZ * this.playerEntity.motionZ;
               double d19 = d15 * d15 + d16 * d16 + d17 * d17;
               if (d19 - d18 > 100.0
                  && (!this.serverController.isSinglePlayer() || !this.serverController.getServerOwner().equals(this.playerEntity.getName()))) {
                  logger.warn(
                     this.playerEntity.getName()
                        + " moved too quickly! "
                        + d15
                        + ","
                        + d16
                        + ","
                        + d17
                        + " ("
                        + d15
                        + ", "
                        + d16
                        + ", "
                        + d17
                        + ")"
                  );
                  this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
                  return;
               }

               boolean flag = worldServer.getCollidingBoundingBoxes(this.playerEntity, this.playerEntity.getEntityBoundingBox().contract(0.0625, 0.0625, 0.0625))
                  .isEmpty();
               if (this.playerEntity.onGround && !c03PacketPlayer.isOnGround() && d16 > 0.0) {
                  this.playerEntity.jump();
               }

               this.playerEntity.moveEntity(d15, d16, d17);
               this.playerEntity.onGround = c03PacketPlayer.isOnGround();
               d15 = d12 - this.playerEntity.posX;
               d16 = d13 - this.playerEntity.posY;
               if (d16 > -0.5 || d16 < 0.5) {
                  d16 = 0.0;
               }

               d17 = d14 - this.playerEntity.posZ;
               d19 = d15 * d15 + d16 * d16 + d17 * d17;
               boolean flag2 = false;
               if (d19 > 0.0625 && !this.playerEntity.isPlayerSleeping() && !this.playerEntity.theItemInWorldManager.isCreative()) {
                  flag2 = true;
                  logger.warn(this.playerEntity.getName() + " moved wrongly!");
               }

               this.playerEntity.setPositionAndRotation(d12, d13, d14, f3, f4);
               this.playerEntity.addMovementStat(this.playerEntity.posX - d, this.playerEntity.posY - d2, this.playerEntity.posZ - d3);
               if (!this.playerEntity.noClip) {
                  boolean empty = worldServer.getCollidingBoundingBoxes(this.playerEntity, this.playerEntity.getEntityBoundingBox().contract(0.0625, 0.0625, 0.0625))
                     .isEmpty();
                  if (flag && (flag2 || !empty) && !this.playerEntity.isPlayerSleeping()) {
                     this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, f3, f4);
                     return;
                  }
               }

               AxisAlignedBB axisAlignedBB = this.playerEntity.getEntityBoundingBox().expand(0.0625, 0.0625, 0.0625).addCoord(0.0, -0.55, 0.0);
               if (this.serverController.isFlightAllowed() || this.playerEntity.capabilities.isAllowFlying() || worldServer.checkBlockCollision(axisAlignedBB)) {
                  this.floatingTickCount = 0;
               } else if (d16 >= -0.03125) {
                  this.floatingTickCount++;
                  if (this.floatingTickCount > 80) {
                     logger.warn(this.playerEntity.getName() + " was kicked for floating too long!");
                     this.kickPlayerFromServer("Flying is not enabled on this server");
                     return;
                  }
               }

               this.playerEntity.onGround = c03PacketPlayer.isOnGround();
               this.serverController.getConfigurationManager().serverUpdateMountedMovingPlayer(this.playerEntity);
               this.playerEntity.handleFalling(this.playerEntity.posY - d11, c03PacketPlayer.isOnGround());
            } else if (this.networkTickCount - this.lastPositionUpdate > 20) {
               this.setPlayerLocation(this.lastPosX, this.lastPosY, this.lastPosZ, this.playerEntity.rotationYaw, this.playerEntity.rotationPitch);
            }
         }
      }
   }

   public void sendPacket(Packet packet) {
      if (packet instanceof S02PacketChat) {
         S02PacketChat s02PacketChat = (S02PacketChat)packet;
         EntityPlayer.EnumChatVisibility chatVisibility = this.playerEntity.getChatVisibility();
         if (chatVisibility == EntityPlayer.EnumChatVisibility.HIDDEN) {
            return;
         }

         if (chatVisibility == EntityPlayer.EnumChatVisibility.SYSTEM && !s02PacketChat.isChat()) {
            return;
         }
      }

      try {
         this.netManager.sendPacket(packet);
      } catch (Throwable throwable) {
         CrashReport crashReport = CrashReport.makeCrashReport(throwable, "Sending packet");
         CrashReportCategory crashReportCategory = crashReport.makeCategory("Packet being sent");
         crashReportCategory.addCrashSectionCallable("Packet class", () -> packet.getClass().getCanonicalName());
         throw new ReportedException(crashReport);
      }
   }

   @Override
   public void processInput(C0CPacketInput c0CPacketInput) {
      PacketThreadUtil.handlePacket(c0CPacketInput, this, this.playerEntity.getServerForPlayer());
      this.playerEntity.setEntityActionState(c0CPacketInput.getStrafeSpeed(), c0CPacketInput.getForwardSpeed(), c0CPacketInput.isJumping(), c0CPacketInput.isSneaking());
   }
}
