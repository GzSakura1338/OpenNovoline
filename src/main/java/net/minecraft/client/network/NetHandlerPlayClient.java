package net.minecraft.client.network;

import net.minecraft.client.entity.EntityPlayerSP;
import wtf.novoline.gui.NovolineMainMenu;
import cc.novoline.misc.PacketImpl;
import cc.novoline.misc.PacketImpl2;
import wtf.novoline.module.Modules;
import cc.novoline.synthetic.SpawnParticleCall;
import com.google.common.collect.Maps;
import com.google.common.util.concurrent.FutureCallback;
import com.google.common.util.concurrent.Futures;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.GuardianSound;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.GuiDisconnected;
import net.minecraft.client.gui.GuiDownloadTerrain;
import net.minecraft.client.gui.GuiMerchant;
import net.minecraft.client.gui.GuiMultiplayer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiScreenBook;
import net.minecraft.client.gui.GuiScreenDemo;
import net.minecraft.client.gui.GuiScreenRealmsProxy;
import net.minecraft.client.gui.GuiWinGame;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.IProgressMeter;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityPickupFX;
import net.minecraft.client.player.inventory.ContainerLocalMenu;
import net.minecraft.client.player.inventory.LocalBlockIntercommunication;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.client.stream.MetadataAchievement;
import net.minecraft.client.stream.MetadataCombat;
import net.minecraft.client.stream.MetadataPlayerDeath;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.NpcMerchant;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.init.Items;
import net.minecraft.inventory.AnimalChest;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.network.play.client.C00PacketKeepAlive;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C0FPacketConfirmTransaction;
import net.minecraft.network.play.client.C17PacketCustomPayload;
import net.minecraft.network.play.client.C19PacketResourcePackStatus;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S01PacketJoinGame;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S04PacketEntityEquipment;
import net.minecraft.network.play.server.S05PacketSpawnPosition;
import net.minecraft.network.play.server.S06PacketUpdateHealth;
import net.minecraft.network.play.server.S07PacketRespawn;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S09PacketHeldItemChange;
import net.minecraft.network.play.server.S0APacketUseBed;
import net.minecraft.network.play.server.S0BPacketAnimation;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.network.play.server.S0DPacketCollectItem;
import net.minecraft.network.play.server.S0EPacketSpawnObject;
import net.minecraft.network.play.server.S0FPacketSpawnMob;
import net.minecraft.network.play.server.S10PacketSpawnPainting;
import net.minecraft.network.play.server.S11PacketSpawnExperienceOrb;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.network.play.server.S13PacketDestroyEntities;
import net.minecraft.network.play.server.S14PacketEntity;
import net.minecraft.network.play.server.S18PacketEntityTeleport;
import net.minecraft.network.play.server.S19PacketEntityHeadLook;
import net.minecraft.network.play.server.S19PacketEntityStatus;
import net.minecraft.network.play.server.S1BPacketEntityAttach;
import net.minecraft.network.play.server.S1CPacketEntityMetadata;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.network.play.server.S1FPacketSetExperience;
import net.minecraft.network.play.server.S20PacketEntityProperties;
import net.minecraft.network.play.server.S21PacketChunkData;
import net.minecraft.network.play.server.S22PacketMultiBlockChange;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.network.play.server.S24PacketBlockAction;
import net.minecraft.network.play.server.S25PacketBlockBreakAnim;
import net.minecraft.network.play.server.S26PacketMapChunkBulk;
import net.minecraft.network.play.server.S27PacketExplosion;
import net.minecraft.network.play.server.S28PacketEffect;
import net.minecraft.network.play.server.S29PacketSoundEffect;
import net.minecraft.network.play.server.S2APacketParticles;
import net.minecraft.network.play.server.S2BPacketChangeGameState;
import net.minecraft.network.play.server.S2CPacketSpawnGlobalEntity;
import net.minecraft.network.play.server.S2DPacketOpenWindow;
import net.minecraft.network.play.server.S2EPacketCloseWindow;
import net.minecraft.network.play.server.S2FPacketSetSlot;
import net.minecraft.network.play.server.S30PacketWindowItems;
import net.minecraft.network.play.server.S31PacketWindowProperty;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.network.play.server.S33PacketUpdateSign;
import net.minecraft.network.play.server.S34PacketMaps;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.network.play.server.S36PacketSignEditorOpen;
import net.minecraft.network.play.server.S37PacketStatistics;
import net.minecraft.network.play.server.S38PacketPlayerListItem;
import net.minecraft.network.play.server.S39PacketPlayerAbilities;
import net.minecraft.network.play.server.S3APacketTabComplete;
import net.minecraft.network.play.server.S3BPacketScoreboardObjective;
import net.minecraft.network.play.server.S3CPacketUpdateScore;
import net.minecraft.network.play.server.S3DPacketDisplayScoreboard;
import net.minecraft.network.play.server.S3EPacketTeams;
import net.minecraft.network.play.server.S3FPacketCustomPayload;
import net.minecraft.network.play.server.S40PacketDisconnect;
import net.minecraft.network.play.server.S41PacketServerDifficulty;
import net.minecraft.network.play.server.S42PacketCombatEvent;
import net.minecraft.network.play.server.S43PacketCamera;
import net.minecraft.network.play.server.S44PacketWorldBorder;
import net.minecraft.network.play.server.S45PacketTitle;
import net.minecraft.network.play.server.S46PacketSetCompressionLevel;
import net.minecraft.network.play.server.S47PacketPlayerListHeaderFooter;
import net.minecraft.network.play.server.S48PacketResourcePackSend;
import net.minecraft.network.play.server.S49PacketUpdateEntityNBT;
import net.minecraft.potion.PotionEffect;
import net.minecraft.realms.DisconnectedRealmsScreen;
import net.minecraft.scoreboard.IScoreObjectiveCriteria;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.stats.Achievement;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBanner;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityCommandBlock;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.tileentity.TileEntityMobSpawner;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.tileentity.TileEntitySkull;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.Explosion;
import net.minecraft.world.WorldProviderSurface;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.storage.MapData;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import wtf.novoline.module.misc.NoRotate;

public class NetHandlerPlayClient implements INetHandlerPlayClient {
   private static final Logger logger = LogManager.getLogger();
   public static final Map<UUID, NetworkPlayerInfo> playerInfoMap = Maps.<UUID, NetworkPlayerInfo>newHashMap();
   private final GuiScreen guiScreenServer;
   private final GameProfile profile;
   public boolean doneLoadingTerrain;
   public int currentServerMaxPlayers;
   public WorldClient clientWorldController;
   private Minecraft gameController;
   private final Random avRandomizer = new Random();
   private boolean hasShownAchievementHint;
   private final NetworkManager netManager;

   @Override
   public void handleScoreboardObjective(S3BPacketScoreboardObjective s3BPacketScoreboardObjective) {
      PacketThreadUtil.handlePacket(s3BPacketScoreboardObjective, this, this.gameController);
      Scoreboard scoreboard = this.clientWorldController.getScoreboard();
      if (s3BPacketScoreboardObjective.getMode() == 0) {
         ScoreObjective scoreObjective = scoreboard.addScoreObjective(s3BPacketScoreboardObjective.getObjectiveName(), IScoreObjectiveCriteria.DUMMY);
         scoreObjective.setDisplayName(s3BPacketScoreboardObjective.getObjectiveValue());
         scoreObjective.setRenderType(s3BPacketScoreboardObjective.getType());
      } else {
         ScoreObjective scoreObjective2 = scoreboard.getObjective(s3BPacketScoreboardObjective.getObjectiveName());
         if (s3BPacketScoreboardObjective.getMode() == 1) {
            scoreboard.removeObjective(scoreObjective2);
         } else if (s3BPacketScoreboardObjective.getMode() == 2) {
            scoreObjective2.setDisplayName(s3BPacketScoreboardObjective.getObjectiveValue());
            scoreObjective2.setRenderType(s3BPacketScoreboardObjective.getType());
         }
      }
   }

   @Override
   public void handleOpenWindow(S2DPacketOpenWindow s2DPacketOpenWindow) {
      PacketThreadUtil.handlePacket(s2DPacketOpenWindow, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      entityPlayerSP.setNumber4(s2DPacketOpenWindow.getWindowId());
      if ("minecraft:container".equals(s2DPacketOpenWindow.getGuiId())) {
         entityPlayerSP.displayGUIChest(new InventoryBasic(s2DPacketOpenWindow.getWindowTitle(), s2DPacketOpenWindow.getSlotCount()));
         entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow.getWindowId();
      } else if ("minecraft:villager".equals(s2DPacketOpenWindow.getGuiId())) {
         entityPlayerSP.displayVillagerTradeGui(new NpcMerchant(entityPlayerSP, s2DPacketOpenWindow.getWindowTitle()));
         entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow.getWindowId();
      } else if ("EntityHorse".equals(s2DPacketOpenWindow.getGuiId())) {
         Entity entity = this.clientWorldController.getEntityByID(s2DPacketOpenWindow.getEntityId());
         if (entity instanceof EntityHorse) {
            entityPlayerSP.displayGUIHorse((EntityHorse)entity, new AnimalChest(s2DPacketOpenWindow.getWindowTitle(), s2DPacketOpenWindow.getSlotCount()));
            entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow.getWindowId();
         }
      } else if (!s2DPacketOpenWindow.hasSlots()) {
         entityPlayerSP.displayGui(new LocalBlockIntercommunication(s2DPacketOpenWindow.getGuiId(), s2DPacketOpenWindow.getWindowTitle()));
         entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow.getWindowId();
      } else {
         ContainerLocalMenu containerLocalMenu = new ContainerLocalMenu(s2DPacketOpenWindow.getGuiId(), s2DPacketOpenWindow.getWindowTitle(), s2DPacketOpenWindow.getSlotCount());
         entityPlayerSP.displayGUIChest(containerLocalMenu);
         entityPlayerSP.openContainer.windowId = s2DPacketOpenWindow.getWindowId();
      }
   }

   @Override
   public void handleTabComplete(S3APacketTabComplete s3APacketTabComplete) {
      PacketThreadUtil.handlePacket(s3APacketTabComplete, this, this.gameController);
      String[] matches = s3APacketTabComplete.getMatches();
      if (this.gameController.currentScreen instanceof GuiChat) {
         GuiChat guiChat = (GuiChat)this.gameController.currentScreen;
         guiChat.onAutocompleteResponse(matches);
      }
   }

   @Override
   public void handleEntityAttach(S1BPacketEntityAttach s1BPacketEntityAttach) {
      PacketThreadUtil.handlePacket(s1BPacketEntityAttach, this, this.gameController);
      Object object = this.clientWorldController.getEntityByID(s1BPacketEntityAttach.getEntityId());
      Entity entity = this.clientWorldController.getEntityByID(s1BPacketEntityAttach.getVehicleEntityId());
      if (s1BPacketEntityAttach.getLeash() == 0) {
         boolean flag = false;
         if (s1BPacketEntityAttach.getEntityId() == this.gameController.thePlayer.getEntityId()) {
            object = this.gameController.thePlayer;
            if (entity instanceof EntityBoat) {
               ((EntityBoat)entity).setIsBoatEmpty(false);
            }

            flag = ((Entity)object).ridingEntity == null && entity != null;
         } else if (entity instanceof EntityBoat) {
            ((EntityBoat)entity).setIsBoatEmpty(true);
         }

         if (object == null) {
            return;
         }

         ((Entity)object).mountEntity(entity);
         if (flag) {
            GameSettings gameSettings = this.gameController.gameSettings;
            this.gameController
               .ingameGUI
               .setRecordPlaying(I18n.format("mount.onboard", GameSettings.getKeyDisplayString(gameSettings.keyBindSneak.getKeyCode())), false);
         }
      } else if (s1BPacketEntityAttach.getLeash() == 1 && object instanceof EntityLiving) {
         if (entity != null) {
            ((EntityLiving)object).setLeashedToEntity(entity, false);
         } else {
            ((EntityLiving)object).clearLeashed(false, false);
         }
      }
   }

   @Override
   public void handleCollectItem(S0DPacketCollectItem s0DPacketCollectItem) {
      PacketThreadUtil.handlePacket(s0DPacketCollectItem, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s0DPacketCollectItem.getCollectedItemEntityID());
      Object object = (EntityLivingBase)this.clientWorldController.getEntityByID(s0DPacketCollectItem.getEntityID());
      if (object == null) {
         object = this.gameController.thePlayer;
      }

      if (entity != null) {
         if (entity instanceof EntityXPOrb) {
            this.clientWorldController
               .playSoundAtEntity(entity, "random.orb", 0.2F, ((this.avRandomizer.nextFloat() - this.avRandomizer.nextFloat()) * 0.7F + 1.0F) * 2.0F);
         } else {
            this.clientWorldController
               .playSoundAtEntity(entity, "random.pop", 0.2F, ((this.avRandomizer.nextFloat() - this.avRandomizer.nextFloat()) * 0.7F + 1.0F) * 2.0F);
         }

         this.gameController.effectRenderer.addEffect(new EntityPickupFX(this.clientWorldController, entity, (Entity)object, 0.5F));
         this.clientWorldController.setNumber(s0DPacketCollectItem.getCollectedItemEntityID());
      }
   }

   @Override
   public void handleExplosion(S27PacketExplosion s27PacketExplosion) {
      PacketThreadUtil.handlePacket(s27PacketExplosion, this, this.gameController);
      Explosion explosion = new Explosion(
         this.gameController.theWorld, null, s27PacketExplosion.getX(), s27PacketExplosion.getY(), s27PacketExplosion.getZ(), s27PacketExplosion.getStrength(), s27PacketExplosion.getAffectedBlockPositions()
      );
      explosion.doExplosionB(true);
      this.gameController.thePlayer.motionX = this.gameController.thePlayer.motionX + s27PacketExplosion.getMotionX();
      this.gameController.thePlayer.motionY = this.gameController.thePlayer.motionY + s27PacketExplosion.getMotionY();
      this.gameController.thePlayer.motionZ = this.gameController.thePlayer.motionZ + s27PacketExplosion.getMotionZ();
   }

   @Override
   public void handleRemoveEntityEffect(S1EPacketRemoveEntityEffect s1EPacketRemoveEntityEffect) {
      PacketThreadUtil.handlePacket(s1EPacketRemoveEntityEffect, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s1EPacketRemoveEntityEffect.getEntityId());
      if (entity instanceof EntityLivingBase) {
         ((EntityLivingBase)entity).removePotionEffectClient(s1EPacketRemoveEntityEffect.getEffectId());
      }
   }

   @Override
   public void handleCombatEvent(S42PacketCombatEvent s42PacketCombatEvent) {
      PacketThreadUtil.handlePacket(s42PacketCombatEvent, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s42PacketCombatEvent.killerId);
      EntityLivingBase entityLivingBase = entity instanceof EntityLivingBase ? (EntityLivingBase)entity : null;
      if (s42PacketCombatEvent.eventType == S42PacketCombatEvent.Event.END_COMBAT) {
         long l = 1000L * s42PacketCombatEvent.duration / 20L;
         MetadataCombat metadataCombat = new MetadataCombat(this.gameController.thePlayer, entityLivingBase);
         this.gameController.getIStream().handleMetadata(metadataCombat, -l, 0L);
      } else if (s42PacketCombatEvent.eventType == S42PacketCombatEvent.Event.ENTITY_DIED) {
         Entity entity2 = this.clientWorldController.getEntityByID(s42PacketCombatEvent.entityId);
         if (entity2 instanceof EntityPlayer) {
            MetadataPlayerDeath metadataPlayerDeath = new MetadataPlayerDeath((EntityPlayer)entity2, entityLivingBase);
            metadataPlayerDeath.setText2(s42PacketCombatEvent.deathMessage);
            this.gameController.getIStream().handleMetadata2(metadataPlayerDeath, 0L);
         }
      }
   }

   @Override
   public void handleJoinGame(S01PacketJoinGame s01PacketJoinGame) {
      PacketThreadUtil.handlePacket(s01PacketJoinGame, this, this.gameController);
      this.gameController.playerController = new PlayerControllerMP(this.gameController, this);
      this.clientWorldController = new WorldClient(
         this,
         new WorldSettings(0L, s01PacketJoinGame.getGameType(), false, s01PacketJoinGame.isHardcoreMode(), s01PacketJoinGame.getWorldType()),
         s01PacketJoinGame.getDimension(),
         s01PacketJoinGame.getDifficulty(),
         this.gameController.mcProfiler
      );
      this.gameController.gameSettings.difficulty = s01PacketJoinGame.getDifficulty();
      this.gameController.loadWorld(this.clientWorldController);
      this.gameController.thePlayer.dimension = s01PacketJoinGame.getDimension();
      this.gameController.displayGuiScreen(new GuiDownloadTerrain(this));
      this.gameController.thePlayer.setEntityId(s01PacketJoinGame.getEntityId());
      this.currentServerMaxPlayers = s01PacketJoinGame.getMaxPlayers();
      this.gameController.thePlayer.setReducedDebug(s01PacketJoinGame.isReducedDebugInfo());
      this.gameController.playerController.setGameType(s01PacketJoinGame.getGameType());
      this.gameController.gameSettings.sendSettingsToServer();
      this.netManager.sendPacket(new C17PacketCustomPayload("MC|Brand", new PacketBuffer(Unpooled.buffer()).writeString("vanilla")));
   }

   @Override
   public void handleDisplayScoreboard(S3DPacketDisplayScoreboard s3DPacketDisplayScoreboard) {
      PacketThreadUtil.handlePacket(s3DPacketDisplayScoreboard, this, this.gameController);
      Scoreboard scoreboard = this.clientWorldController.getScoreboard();
      if (s3DPacketDisplayScoreboard.getScoreName().isEmpty()) {
         scoreboard.setObjectiveInDisplaySlot(s3DPacketDisplayScoreboard.getPosition(), null);
      } else {
         ScoreObjective scoreObjective = scoreboard.getObjective(s3DPacketDisplayScoreboard.getScoreName());
         scoreboard.setObjectiveInDisplaySlot(s3DPacketDisplayScoreboard.getPosition(), scoreObjective);
      }
   }

   @Override
   public void handleSpawnGlobalEntity(S2CPacketSpawnGlobalEntity s2CPacketSpawnGlobalEntity) {
      PacketThreadUtil.handlePacket(s2CPacketSpawnGlobalEntity, this, this.gameController);
      double d = s2CPacketSpawnGlobalEntity.getX() / 32.0;
      double d2 = s2CPacketSpawnGlobalEntity.getY() / 32.0;
      double d3 = s2CPacketSpawnGlobalEntity.getZ() / 32.0;
      EntityLightningBolt entityLightningBolt = null;
      if (s2CPacketSpawnGlobalEntity.getType() == 1) {
         entityLightningBolt = new EntityLightningBolt(this.clientWorldController, d, d2, d3);
      }

      if (entityLightningBolt != null) {
         entityLightningBolt.serverPosX = s2CPacketSpawnGlobalEntity.getX();
         entityLightningBolt.serverPosY = s2CPacketSpawnGlobalEntity.getY();
         entityLightningBolt.serverPosZ = s2CPacketSpawnGlobalEntity.getZ();
         entityLightningBolt.rotationYaw = 0.0F;
         entityLightningBolt.rotationPitch = 0.0F;
         entityLightningBolt.setEntityId(s2CPacketSpawnGlobalEntity.getEntityId());
         this.clientWorldController.addWeatherEffect(entityLightningBolt);
      }
   }

   @Override
   public void handleChat(S02PacketChat s02PacketChat) {
      PacketThreadUtil.handlePacket(s02PacketChat, this, this.gameController);
      if (s02PacketChat.getType() == 2) {
         this.gameController.ingameGUI.setRecordPlaying(s02PacketChat.getChatComponent(), false);
      } else {
         this.gameController.ingameGUI.getChatGUI().printChatMessage(s02PacketChat.getChatComponent());
      }
   }

   @Override
   public void handleMultiBlockChange(S22PacketMultiBlockChange s22PacketMultiBlockChange) {
      PacketThreadUtil.handlePacket(s22PacketMultiBlockChange, this, this.gameController);

      for (S22PacketMultiBlockChange.BlockUpdateData blockUpdateData : s22PacketMultiBlockChange.getChangedBlocks()) {
         this.clientWorldController.handleBlockPos(blockUpdateData.getPos(), blockUpdateData.getBlockState());
      }
   }

   @Override
   public void handleCustomPayload(S3FPacketCustomPayload s3FPacketCustomPayload) {
      PacketThreadUtil.handlePacket(s3FPacketCustomPayload, this, this.gameController);
      if ("MC|TrList".equals(s3FPacketCustomPayload.getChannelName())) {
         PacketBuffer bufferData = s3FPacketCustomPayload.getBufferData();

         try {
            int n = bufferData.readInt();
            GuiScreen guiScreen = this.gameController.currentScreen;
            if (guiScreen instanceof GuiMerchant && n == this.gameController.thePlayer.openContainer.windowId) {
               IMerchant merchant = ((GuiMerchant)guiScreen).getMerchant();
               MerchantRecipeList merchantRecipeList = MerchantRecipeList.readFromBuf(bufferData);
               merchant.setRecipes(merchantRecipeList);
            }
         } catch (IOException ioException) {
            logger.error("Couldn't load trade info", ioException);
         } finally {
            bufferData.release();
         }
      } else if ("MC|Brand".equals(s3FPacketCustomPayload.getChannelName())) {
         this.gameController.thePlayer.setClientBrand(s3FPacketCustomPayload.getBufferData().readStringFromBuffer(32767));
      } else if ("MC|BOpen".equals(s3FPacketCustomPayload.getChannelName())) {
         ItemStack currentEquippedItem = this.gameController.thePlayer.getCurrentEquippedItem();
         if (currentEquippedItem != null && currentEquippedItem.getItem() == Items.written_book) {
            this.gameController.displayGuiScreen(new GuiScreenBook(this.gameController.thePlayer, currentEquippedItem, false));
         }
      }
   }

   @Override
   public void handlePlayerPosLook(S08PacketPlayerPosLook s08PacketPlayerPosLook) {
      PacketThreadUtil.handlePacket(s08PacketPlayerPosLook, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      double d = s08PacketPlayerPosLook.getX();
      double d2 = s08PacketPlayerPosLook.getY();
      double d3 = s08PacketPlayerPosLook.getZ();
      float yaw = s08PacketPlayerPosLook.getYaw();
      float pitch = s08PacketPlayerPosLook.getPitch();
      if (s08PacketPlayerPosLook.getFlags().contains(S08PacketPlayerPosLook.EnumFlags.X)) {
         d += entityPlayerSP.posX;
      } else {
         entityPlayerSP.motionX = 0.0;
      }

      if (s08PacketPlayerPosLook.getFlags().contains(S08PacketPlayerPosLook.EnumFlags.Y)) {
         d2 += entityPlayerSP.posY;
      } else {
         entityPlayerSP.motionY = 0.0;
      }

      if (s08PacketPlayerPosLook.getFlags().contains(S08PacketPlayerPosLook.EnumFlags.Z)) {
         d3 += entityPlayerSP.posZ;
      } else {
         entityPlayerSP.motionZ = 0.0;
      }

      if (s08PacketPlayerPosLook.getFlags().contains(S08PacketPlayerPosLook.EnumFlags.X_ROT)) {
         pitch += entityPlayerSP.rotationPitch;
      }

      if (s08PacketPlayerPosLook.getFlags().contains(S08PacketPlayerPosLook.EnumFlags.Y_ROT)) {
         yaw += entityPlayerSP.rotationYaw;
      }

      NoRotate module = Modules.NOROTATE.getModule();
      if (module.isEnabled()) {
         entityPlayerSP.setPosition(d, d2, d3);
      } else {
         entityPlayerSP.setPositionAndRotation(d, d2, d3, yaw, pitch);
      }

      this.netManager.sendPacket(new C03PacketPlayer.C06PacketPlayerPosLook(d, d2, d3, yaw, pitch, false));
      if (!this.doneLoadingTerrain) {
         this.gameController.thePlayer.prevPosX = this.gameController.thePlayer.posX;
         this.gameController.thePlayer.prevPosY = this.gameController.thePlayer.posY;
         this.gameController.thePlayer.prevPosZ = this.gameController.thePlayer.posZ;
         this.gameController.displayGuiScreen(null);
         this.doneLoadingTerrain = true;
      }
   }

   @Override
   public void handleSignEditorOpen(S36PacketSignEditorOpen s36PacketSignEditorOpen) {
      PacketThreadUtil.handlePacket(s36PacketSignEditorOpen, this, this.gameController);
      Object object = this.clientWorldController.getTileEntity(s36PacketSignEditorOpen.getSignPosition());
      if (!(object instanceof TileEntitySign)) {
         object = new TileEntitySign();
         ((TileEntity)object).setWorldObj(this.clientWorldController);
         ((TileEntity)object).setPos(s36PacketSignEditorOpen.getSignPosition());
      }

      this.gameController.thePlayer.openEditSign((TileEntitySign)object);
   }

   @Override
   public void handleBlockBreakAnim(S25PacketBlockBreakAnim s25PacketBlockBreakAnim) {
      PacketThreadUtil.handlePacket(s25PacketBlockBreakAnim, this, this.gameController);
      this.gameController.theWorld.sendBlockBreakProgress(s25PacketBlockBreakAnim.getBreakerId(), s25PacketBlockBreakAnim.getPosition(), s25PacketBlockBreakAnim.getProgress());
   }

   @Override
   public void handleEntityStatus(S19PacketEntityStatus s19PacketEntityStatus) {
      PacketThreadUtil.handlePacket(s19PacketEntityStatus, this, this.gameController);
      Entity entity = s19PacketEntityStatus.getEntity(this.clientWorldController);
      if (entity != null) {
         if (s19PacketEntityStatus.getOpCode() == 21) {
            this.gameController.getSoundHandler().playSound(new GuardianSound((EntityGuardian)entity));
         } else {
            entity.handleStatusUpdate(s19PacketEntityStatus.getOpCode());
         }
      }
   }

   @Override
   public void handleUpdateSign(S33PacketUpdateSign s33PacketUpdateSign) {
      PacketThreadUtil.handlePacket(s33PacketUpdateSign, this, this.gameController);
      boolean flag = false;
      if (this.gameController.theWorld.isBlockLoaded(s33PacketUpdateSign.getPos())) {
         TileEntity tileEntity = this.gameController.theWorld.getTileEntity(s33PacketUpdateSign.getPos());
         if (tileEntity instanceof TileEntitySign) {
            TileEntitySign tileEntitySign = (TileEntitySign)tileEntity;
            if (tileEntitySign.getIsEditable()) {
               System.arraycopy(s33PacketUpdateSign.getLines(), 0, tileEntitySign.signText, 0, 4);
               tileEntitySign.markDirty();
            }

            flag = true;
         }
      }

      if (!flag && this.gameController.thePlayer != null) {
         this.gameController
            .thePlayer
            .addChatMessage(
               new ChatComponentText("Unable to locate sign at " + s33PacketUpdateSign.getPos().getX() + ", " + s33PacketUpdateSign.getPos().getY() + ", " + s33PacketUpdateSign.getPos().getZ())
            );
      }
   }

   @Override
   public void handleTimeUpdate(S03PacketTimeUpdate s03PacketTimeUpdate) {
      PacketThreadUtil.handlePacket(s03PacketTimeUpdate, this, this.gameController);
      this.gameController.theWorld.setTotalWorldTime(s03PacketTimeUpdate.getTotalWorldTime());
      this.gameController.theWorld.setWorldTime(s03PacketTimeUpdate.getWorldTime());
   }

   public static NetworkManager netManagerOf(NetHandlerPlayClient netHandlerPlayClient) {
      return netHandlerPlayClient.netManager;
   }

   @Override
   public void handleSpawnObject(S0EPacketSpawnObject s0EPacketSpawnObject) {
      PacketThreadUtil.handlePacket(s0EPacketSpawnObject, this, this.gameController);
      double d = s0EPacketSpawnObject.getX() / 32.0;
      double d2 = s0EPacketSpawnObject.getY() / 32.0;
      double d3 = s0EPacketSpawnObject.getZ() / 32.0;
      Object object = null;
      if (s0EPacketSpawnObject.getType() == 10) {
         object = EntityMinecart.getMinecart(this.clientWorldController, d, d2, d3, EntityMinecart.EnumMinecartType.byNetworkID(s0EPacketSpawnObject.getData()));
      } else if (s0EPacketSpawnObject.getType() == 90) {
         Entity entity = this.clientWorldController.getEntityByID(s0EPacketSpawnObject.getData());
         if (entity instanceof EntityPlayer) {
            object = new EntityFishHook(this.clientWorldController, d, d2, d3, (EntityPlayer)entity);
         }

         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 60) {
         object = new EntityArrow(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 61) {
         object = new EntitySnowball(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 71) {
         object = new EntityItemFrame(
            this.clientWorldController,
            new BlockPos(MathHelper.floor_double(d), MathHelper.floor_double(d2), MathHelper.floor_double(d3)),
            EnumFacing.getHorizontal(s0EPacketSpawnObject.getData())
         );
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 77) {
         object = new EntityLeashKnot(
            this.clientWorldController, new BlockPos(MathHelper.floor_double(d), MathHelper.floor_double(d2), MathHelper.floor_double(d3))
         );
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 65) {
         object = new EntityEnderPearl(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 72) {
         object = new EntityEnderEye(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 76) {
         object = new EntityFireworkRocket(this.clientWorldController, d, d2, d3, null);
      } else if (s0EPacketSpawnObject.getType() == 63) {
         object = new EntityLargeFireball(
            this.clientWorldController, d, d2, d3, s0EPacketSpawnObject.getSpeedX() / 8000.0, s0EPacketSpawnObject.getSpeedY() / 8000.0, s0EPacketSpawnObject.getSpeedZ() / 8000.0
         );
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 64) {
         object = new EntitySmallFireball(
            this.clientWorldController, d, d2, d3, s0EPacketSpawnObject.getSpeedX() / 8000.0, s0EPacketSpawnObject.getSpeedY() / 8000.0, s0EPacketSpawnObject.getSpeedZ() / 8000.0
         );
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 66) {
         object = new EntityWitherSkull(
            this.clientWorldController, d, d2, d3, s0EPacketSpawnObject.getSpeedX() / 8000.0, s0EPacketSpawnObject.getSpeedY() / 8000.0, s0EPacketSpawnObject.getSpeedZ() / 8000.0
         );
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 62) {
         object = new EntityEgg(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 73) {
         object = new EntityPotion(this.clientWorldController, d, d2, d3, s0EPacketSpawnObject.getData());
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 75) {
         object = new EntityExpBottle(this.clientWorldController, d, d2, d3);
         s0EPacketSpawnObject.setData(0);
      } else if (s0EPacketSpawnObject.getType() == 1) {
         object = new EntityBoat(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 50) {
         object = new EntityTNTPrimed(this.clientWorldController, d, d2, d3, null);
      } else if (s0EPacketSpawnObject.getType() == 78) {
         object = new EntityArmorStand(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 51) {
         object = new EntityEnderCrystal(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 2) {
         object = new EntityItem(this.clientWorldController, d, d2, d3);
      } else if (s0EPacketSpawnObject.getType() == 70) {
         object = new EntityFallingBlock(this.clientWorldController, d, d2, d3, Block.getStateById(s0EPacketSpawnObject.getData() & 65535));
         s0EPacketSpawnObject.setData(0);
      }

      if (object != null) {
         ((Entity)object).serverPosX = s0EPacketSpawnObject.getX();
         ((Entity)object).serverPosY = s0EPacketSpawnObject.getY();
         ((Entity)object).serverPosZ = s0EPacketSpawnObject.getZ();
         ((Entity)object).rotationPitch = s0EPacketSpawnObject.getPitch() * 360 / 256.0F;
         ((Entity)object).rotationYaw = s0EPacketSpawnObject.getYaw() * 360 / 256.0F;
         Entity[] parts = ((Entity)object).getParts();
         if (parts != null) {
            int n = s0EPacketSpawnObject.getEntityID() - ((Entity)object).getEntityId();

            for (Entity entity2 : parts) {
               entity2.setEntityId(entity2.getEntityId() + n);
            }
         }

         ((Entity)object).setEntityId(s0EPacketSpawnObject.getEntityID());
         this.clientWorldController.addEntityToWorld(s0EPacketSpawnObject.getEntityID(), (Entity)object);
         if (s0EPacketSpawnObject.getData() > 0) {
            if (s0EPacketSpawnObject.getType() == 60) {
               Entity entity3 = this.clientWorldController.getEntityByID(s0EPacketSpawnObject.getData());
               if (entity3 instanceof EntityLivingBase && object instanceof EntityArrow) {
                  ((EntityArrow)object).shootingEntity = entity3;
               }
            }

            ((Entity)object).setVelocity(s0EPacketSpawnObject.getSpeedX() / 8000.0, s0EPacketSpawnObject.getSpeedY() / 8000.0, s0EPacketSpawnObject.getSpeedZ() / 8000.0);
         }
      }
   }

   @Override
   public void handleEntityTeleport(S18PacketEntityTeleport s18PacketEntityTeleport) {
      PacketThreadUtil.handlePacket(s18PacketEntityTeleport, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s18PacketEntityTeleport.getEntityId());
      if (entity != null) {
         entity.serverPosX = s18PacketEntityTeleport.getX();
         entity.serverPosY = s18PacketEntityTeleport.getY();
         entity.serverPosZ = s18PacketEntityTeleport.getZ();
         double d = entity.serverPosX / 32.0;
         double d2 = entity.serverPosY / 32.0;
         double d3 = entity.serverPosZ / 32.0;
         float f = s18PacketEntityTeleport.getYaw() * 360 / 256.0F;
         float f2 = s18PacketEntityTeleport.getPitch() * 360 / 256.0F;
         if (Math.abs(entity.posX - d) < 0.03125 && Math.abs(entity.posY - d2) < 0.015625 && Math.abs(entity.posZ - d3) < 0.03125) {
            entity.setPositionAndRotation2(entity.posX, entity.posY, entity.posZ, f, f2, 3, true);
         } else {
            entity.setPositionAndRotation2(d, d2, d3, f, f2, 3, true);
         }

         entity.onGround = s18PacketEntityTeleport.getOnGround();
      }
   }

   @Override
   public void handleSetSlot(S2FPacketSetSlot s2FPacketSetSlot) {
      PacketThreadUtil.handlePacket(s2FPacketSetSlot, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      if (s2FPacketSetSlot.getWindowId() == -1) {
         entityPlayerSP.inventory.setItemStack(s2FPacketSetSlot.getItemStack());
      } else {
         boolean flag = false;
         if (this.gameController.currentScreen instanceof GuiContainerCreative) {
            GuiContainerCreative guiContainerCreative = (GuiContainerCreative)this.gameController.currentScreen;
            flag = guiContainerCreative.getSelectedTabIndex() != CreativeTabs.tabInventory.getTabIndex();
         }

         if (s2FPacketSetSlot.getWindowId() == 0 && s2FPacketSetSlot.getSlot() >= 36 && s2FPacketSetSlot.getSlot() < 45) {
            ItemStack stack = entityPlayerSP.inventoryContainer.getSlot(s2FPacketSetSlot.getSlot()).getStack();
            if (s2FPacketSetSlot.getItemStack() != null && (stack == null || stack.stackSize < s2FPacketSetSlot.getItemStack().stackSize)) {
               s2FPacketSetSlot.getItemStack().animationsToGo = 5;
            }

            entityPlayerSP.inventoryContainer.putStackInSlot(s2FPacketSetSlot.getSlot(), s2FPacketSetSlot.getItemStack());
         } else if (s2FPacketSetSlot.getWindowId() == entityPlayerSP.openContainer.windowId && (s2FPacketSetSlot.getWindowId() != 0 || !flag)) {
            entityPlayerSP.openContainer.putStackInSlot(s2FPacketSetSlot.getSlot(), s2FPacketSetSlot.getItemStack());
         }
      }
   }

   @Override
   public void handleServerDifficulty(S41PacketServerDifficulty s41PacketServerDifficulty) {
      PacketThreadUtil.handlePacket(s41PacketServerDifficulty, this, this.gameController);
      this.gameController.theWorld.getWorldInfo().setDifficulty(s41PacketServerDifficulty.getDifficulty());
      this.gameController.theWorld.getWorldInfo().setDifficultyLocked(s41PacketServerDifficulty.isDifficultyLocked());
   }

   @Override
   public void onDisconnect(IChatComponent iChatComponent) {
      this.gameController.loadWorld(null);
      if (this.guiScreenServer != null) {
         if (this.guiScreenServer instanceof GuiScreenRealmsProxy) {
            this.gameController
               .displayGuiScreen(
                  new DisconnectedRealmsScreen(((GuiScreenRealmsProxy)this.guiScreenServer).getCommandSuggestions(), "disconnect.lost", iChatComponent)
                     .getGuiScreenRealmsProxy()
               );
         } else {
            this.gameController.displayGuiScreen(new GuiDisconnected(this.guiScreenServer, "disconnect.lost", iChatComponent));
         }
      } else {
         this.gameController.displayGuiScreen(new GuiDisconnected(new GuiMultiplayer(new NovolineMainMenu()), "disconnect.lost", iChatComponent));
      }
   }

   @Override
   public void handleEntityVelocity(S12PacketEntityVelocity s12PacketEntityVelocity) {
      PacketThreadUtil.handlePacket(s12PacketEntityVelocity, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s12PacketEntityVelocity.getEntityID());
      if (entity != null) {
         entity.setVelocity(s12PacketEntityVelocity.getMotionX() / 8000.0, s12PacketEntityVelocity.getMotionY() / 8000.0, s12PacketEntityVelocity.getMotionZ() / 8000.0);
      }
   }

   @Override
   public void handleRespawn(S07PacketRespawn s07PacketRespawn) {
      PacketThreadUtil.handlePacket(s07PacketRespawn, this, this.gameController);
      if (s07PacketRespawn.getDimensionID() != this.gameController.thePlayer.dimension) {
         this.doneLoadingTerrain = false;
         Scoreboard scoreboard = this.clientWorldController.getScoreboard();
         this.clientWorldController = new WorldClient(
            this,
            new WorldSettings(0L, s07PacketRespawn.getGameType(), false, this.gameController.theWorld.getWorldInfo().isHardcoreModeEnabled(), s07PacketRespawn.getWorldType()),
            s07PacketRespawn.getDimensionID(),
            s07PacketRespawn.getDifficulty(),
            this.gameController.mcProfiler
         );
         this.clientWorldController.setWorldScoreboard(scoreboard);
         this.gameController.loadWorld(this.clientWorldController);
         this.gameController.thePlayer.dimension = s07PacketRespawn.getDimensionID();
         this.gameController.displayGuiScreen(new GuiDownloadTerrain(this));
      }

      this.gameController.setDimensionAndSpawnPlayer(s07PacketRespawn.getDimensionID());
      this.gameController.playerController.setGameType(s07PacketRespawn.getGameType());
   }

   @Override
   public void handleParticles(S2APacketParticles s2APacketParticles) {
      PacketThreadUtil.handlePacket(s2APacketParticles, this, this.gameController);
      if (s2APacketParticles.getParticleCount() == 0) {
         double d = s2APacketParticles.getParticleSpeed() * s2APacketParticles.getXOffset();
         double d2 = s2APacketParticles.getParticleSpeed() * s2APacketParticles.getYOffset();
         double d3 = s2APacketParticles.getParticleSpeed() * s2APacketParticles.getZOffset();

         try {
            this.clientWorldController
               .spawnParticle(
                  s2APacketParticles.getParticleType(),
                  s2APacketParticles.isLongDistance(),
                  s2APacketParticles.getXCoordinate(),
                  s2APacketParticles.getYCoordinate(),
                  s2APacketParticles.getZCoordinate(),
                  d,
                  d2,
                  d3,
                  s2APacketParticles.getParticleArgs()
               );
         } catch (Throwable throwable) {
            logger.warn("Could not spawn particle effect " + s2APacketParticles.getParticleType());
         }
      } else {
         for (int i = 0; i < s2APacketParticles.getParticleCount(); i++) {
            double d4 = this.avRandomizer.nextGaussian() * s2APacketParticles.getXOffset();
            double d5 = this.avRandomizer.nextGaussian() * s2APacketParticles.getYOffset();
            double d6 = this.avRandomizer.nextGaussian() * s2APacketParticles.getZOffset();
            double d7 = this.avRandomizer.nextGaussian() * s2APacketParticles.getParticleSpeed();
            double d8 = this.avRandomizer.nextGaussian() * s2APacketParticles.getParticleSpeed();
            double d9 = this.avRandomizer.nextGaussian() * s2APacketParticles.getParticleSpeed();

            try {
               this.clientWorldController
                  .spawnParticle(
                     s2APacketParticles.getParticleType(),
                     s2APacketParticles.isLongDistance(),
                     s2APacketParticles.getXCoordinate() + d4,
                     s2APacketParticles.getYCoordinate() + d5,
                     s2APacketParticles.getZCoordinate() + d6,
                     d7,
                     d8,
                     d9,
                     s2APacketParticles.getParticleArgs()
                  );
            } catch (Throwable throwable2) {
               logger.warn("Could not spawn particle effect " + s2APacketParticles.getParticleType());
               return;
            }
         }
      }
   }

   @Override
   public void handleSpawnPosition(S05PacketSpawnPosition s05PacketSpawnPosition) {
      PacketThreadUtil.handlePacket(s05PacketSpawnPosition, this, this.gameController);
      this.gameController.thePlayer.setSpawnPoint(s05PacketSpawnPosition.getSpawnPos(), true);
      this.gameController.theWorld.getWorldInfo().setSpawn(s05PacketSpawnPosition.getSpawnPos());
   }

   public NetworkPlayerInfo getPlayerInfo(String string) {
      for (NetworkPlayerInfo networkPlayerInfo : playerInfoMap.values()) {
         if (networkPlayerInfo.getGameProfile().getName().equals(string)) {
            return networkPlayerInfo;
         }
      }

      return null;
   }

   @Override
   public void handleEntityHeadLook(S19PacketEntityHeadLook s19PacketEntityHeadLook) {
      PacketThreadUtil.handlePacket(s19PacketEntityHeadLook, this, this.gameController);
      Entity entity = s19PacketEntityHeadLook.getEntity(this.clientWorldController);
      if (entity != null) {
         float f = s19PacketEntityHeadLook.getYaw() * 360 / 256.0F;
         entity.setRotationYawHead(f);
      }
   }

   @Override
   public void handleChunkData(S21PacketChunkData s21PacketChunkData) {
      PacketThreadUtil.handlePacket(s21PacketChunkData, this, this.gameController);
      if (s21PacketChunkData.isGroundUp()) {
         if (s21PacketChunkData.getExtractedSize() == 0) {
            this.clientWorldController.doPreChunk(s21PacketChunkData.getChunkX(), s21PacketChunkData.getChunkZ(), false);
            return;
         }

         this.clientWorldController.doPreChunk(s21PacketChunkData.getChunkX(), s21PacketChunkData.getChunkZ(), true);
      }

      this.clientWorldController
         .invalidateBlockReceiveRegion(s21PacketChunkData.getChunkX() << 4, 0, s21PacketChunkData.getChunkZ() << 4, (s21PacketChunkData.getChunkX() << 4) + 15, 256, (s21PacketChunkData.getChunkZ() << 4) + 15);
      Chunk chunk = this.clientWorldController.getChunkFromChunkCoords(s21PacketChunkData.getChunkX(), s21PacketChunkData.getChunkZ());
      chunk.fillChunk(s21PacketChunkData.getExtractedDataBytes(), s21PacketChunkData.getExtractedSize(), s21PacketChunkData.isGroundUp());
      this.clientWorldController
         .markBlockRangeForRenderUpdate(s21PacketChunkData.getChunkX() << 4, 0, s21PacketChunkData.getChunkZ() << 4, (s21PacketChunkData.getChunkX() << 4) + 15, 256, (s21PacketChunkData.getChunkZ() << 4) + 15);
      if (!s21PacketChunkData.isGroundUp() || !(this.clientWorldController.provider instanceof WorldProviderSurface)) {
         chunk.resetRelightChecks();
      }
   }

   @Override
   public void handleSoundEffect(S29PacketSoundEffect s29PacketSoundEffect) {
      PacketThreadUtil.handlePacket(s29PacketSoundEffect, this, this.gameController);
      this.gameController.theWorld.playSound(s29PacketSoundEffect.getX(), s29PacketSoundEffect.getY(), s29PacketSoundEffect.getZ(), s29PacketSoundEffect.getSoundName(), s29PacketSoundEffect.getVolume(), s29PacketSoundEffect.getPitch(), false);
   }

   @Override
   public void handleEntityMetadata(S1CPacketEntityMetadata s1CPacketEntityMetadata) {
      PacketThreadUtil.handlePacket(s1CPacketEntityMetadata, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s1CPacketEntityMetadata.getEntityId());
      if (entity != null && s1CPacketEntityMetadata.getWatchableObjects() != null) {
         entity.getDataWatcher().updateWatchedObjectsFromList(s1CPacketEntityMetadata.getWatchableObjects());
      }
   }

   @Override
   public void handleUpdateTileEntity(S35PacketUpdateTileEntity s35PacketUpdateTileEntity) {
      PacketThreadUtil.handlePacket(s35PacketUpdateTileEntity, this, this.gameController);
      if (this.gameController.theWorld.isBlockLoaded(s35PacketUpdateTileEntity.getPos())) {
         TileEntity tileEntity = this.gameController.theWorld.getTileEntity(s35PacketUpdateTileEntity.getPos());
         int tileEntityType = s35PacketUpdateTileEntity.getTileEntityType();
         if (tileEntityType == 1 && tileEntity instanceof TileEntityMobSpawner
            || tileEntityType == 2 && tileEntity instanceof TileEntityCommandBlock
            || tileEntityType == 3 && tileEntity instanceof TileEntityBeacon
            || tileEntityType == 4 && tileEntity instanceof TileEntitySkull
            || tileEntityType == 5 && tileEntity instanceof TileEntityFlowerPot
            || tileEntityType == 6 && tileEntity instanceof TileEntityBanner) {
            tileEntity.readFromNBT(s35PacketUpdateTileEntity.getNbtCompound());
         }
      }
   }

   @Override
   public void setPacketImpl2(PacketImpl2 packetImpl2) {
      PacketThreadUtil.handlePacket(packetImpl2, this, this.gameController);
      Entity entity = this.gameController.thePlayer.ridingEntity;
      if (entity != this.gameController.thePlayer && ((EntityHorse)entity).isHorseSaddled()) {
         entity.setPositionAndRotation(packetImpl2.getAmount(), packetImpl2.getAmount5(), packetImpl2.getAmount4(), packetImpl2.getAmount3(), packetImpl2.getAmount2());
         this.netManager.sendPacket(new PacketImpl(entity));
      }
   }

   @Override
   public void handleBlockChange(S23PacketBlockChange s23PacketBlockChange) {
      PacketThreadUtil.handlePacket(s23PacketBlockChange, this, this.gameController);
      this.clientWorldController.handleBlockPos(s23PacketBlockChange.getBlockPosition(), s23PacketBlockChange.getBlockState());
   }

   @Override
   public void handleTitle(S45PacketTitle s45PacketTitle) {
      PacketThreadUtil.handlePacket(s45PacketTitle, this, this.gameController);
      S45PacketTitle.Type type = s45PacketTitle.getType();
      String string = null;
      String string2 = null;
      String string3 = s45PacketTitle.getMessage() != null ? s45PacketTitle.getMessage().getFormattedText() : "";
      switch (type) {
         case TITLE:
            string = string3;
            break;
         case SUBTITLE:
            string2 = string3;
            break;
         case RESET:
            this.gameController.ingameGUI.displayTitle("", "", -1, -1, -1);
            this.gameController.ingameGUI.setDefaultTitlesTimes();
            return;
      }

      this.gameController.ingameGUI.displayTitle(string, string2, s45PacketTitle.getFadeInTime(), s45PacketTitle.getDisplayTime(), s45PacketTitle.getFadeOutTime());
   }

   @Override
   public void handleSpawnPlayer(S0CPacketSpawnPlayer s0CPacketSpawnPlayer) {
      PacketThreadUtil.handlePacket(s0CPacketSpawnPlayer, this, this.gameController);
      double d = s0CPacketSpawnPlayer.getX() / 32.0;
      double d2 = s0CPacketSpawnPlayer.getY() / 32.0;
      double d3 = s0CPacketSpawnPlayer.getZ() / 32.0;
      float f = s0CPacketSpawnPlayer.getYaw() * 360 / 256.0F;
      float f2 = s0CPacketSpawnPlayer.getPitch() * 360 / 256.0F;
      NetworkPlayerInfo networkPlayerInfo = getPlayerInfo(s0CPacketSpawnPlayer.getPlayer());
      if (networkPlayerInfo != null) {
         EntityOtherPlayerMP entityOtherPlayerMP = new EntityOtherPlayerMP(this.gameController.theWorld, networkPlayerInfo.getGameProfile());
         entityOtherPlayerMP.prevPosX = entityOtherPlayerMP.lastTickPosX = entityOtherPlayerMP.serverPosX = s0CPacketSpawnPlayer.getX();
         entityOtherPlayerMP.prevPosY = entityOtherPlayerMP.lastTickPosY = entityOtherPlayerMP.serverPosY = s0CPacketSpawnPlayer.getY();
         entityOtherPlayerMP.prevPosZ = entityOtherPlayerMP.lastTickPosZ = entityOtherPlayerMP.serverPosZ = s0CPacketSpawnPlayer.getZ();
         int currentItemID = s0CPacketSpawnPlayer.getCurrentItemID();
         if (currentItemID == 0) {
            entityOtherPlayerMP.inventory.mainInventory[entityOtherPlayerMP.inventory.currentItem] = null;
         } else {
            entityOtherPlayerMP.inventory.mainInventory[entityOtherPlayerMP.inventory.currentItem] = new ItemStack(Item.getItemById(currentItemID), 1, 0);
         }

         entityOtherPlayerMP.setPositionAndRotation(d, d2, d3, f, f2);
         this.clientWorldController.addEntityToWorld(s0CPacketSpawnPlayer.getEntityID(), entityOtherPlayerMP);
         List watchedList = s0CPacketSpawnPlayer.getWatchedList();
         if (watchedList != null) {
            entityOtherPlayerMP.getDataWatcher().updateWatchedObjectsFromList(watchedList);
         }
      }
   }

   @Override
   public void handlePlayerAbilities(S39PacketPlayerAbilities s39PacketPlayerAbilities) {
      PacketThreadUtil.handlePacket(s39PacketPlayerAbilities, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      entityPlayerSP.capabilities.setIsFlying(s39PacketPlayerAbilities.isFlying());
      entityPlayerSP.capabilities.setIsCreativeMode(s39PacketPlayerAbilities.isCreativeMode());
      entityPlayerSP.capabilities.setDisableDamage(s39PacketPlayerAbilities.isInvulnerable());
      entityPlayerSP.capabilities.setAllowFlying(s39PacketPlayerAbilities.isAllowFlying());
      entityPlayerSP.capabilities.setFlySpeed(s39PacketPlayerAbilities.getFlySpeed());
      entityPlayerSP.capabilities.setPlayerWalkSpeed(s39PacketPlayerAbilities.getWalkSpeed());
   }

   @Override
   public void handleConfirmTransaction(S32PacketConfirmTransaction s32PacketConfirmTransaction) {
      PacketThreadUtil.handlePacket(s32PacketConfirmTransaction, this, this.gameController);
      Container container = null;
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      if (s32PacketConfirmTransaction.getWindowId() == 0) {
         container = entityPlayerSP.inventoryContainer;
      } else if (s32PacketConfirmTransaction.getWindowId() == entityPlayerSP.openContainer.windowId) {
         container = entityPlayerSP.openContainer;
      }

      if (container != null && !s32PacketConfirmTransaction.isAccepted()) {
         this.addToSendQueue(new C0FPacketConfirmTransaction(s32PacketConfirmTransaction.getWindowId(), s32PacketConfirmTransaction.getActionNumber(), true));
      }
   }

   @Override
   public void handleSpawnExperienceOrb(S11PacketSpawnExperienceOrb s11PacketSpawnExperienceOrb) {
      PacketThreadUtil.handlePacket(s11PacketSpawnExperienceOrb, this, this.gameController);
      EntityXPOrb entityXPOrb = new EntityXPOrb(this.clientWorldController, s11PacketSpawnExperienceOrb.getX() / 32.0, s11PacketSpawnExperienceOrb.getY() / 32.0, s11PacketSpawnExperienceOrb.getZ() / 32.0, s11PacketSpawnExperienceOrb.getXPValue());
      entityXPOrb.serverPosX = s11PacketSpawnExperienceOrb.getX();
      entityXPOrb.serverPosY = s11PacketSpawnExperienceOrb.getY();
      entityXPOrb.serverPosZ = s11PacketSpawnExperienceOrb.getZ();
      entityXPOrb.rotationYaw = 0.0F;
      entityXPOrb.rotationPitch = 0.0F;
      entityXPOrb.setEntityId(s11PacketSpawnExperienceOrb.getEntityID());
      this.clientWorldController.addEntityToWorld(s11PacketSpawnExperienceOrb.getEntityID(), entityXPOrb);
   }

   @Override
   public void handleWindowProperty(S31PacketWindowProperty s31PacketWindowProperty) {
      PacketThreadUtil.handlePacket(s31PacketWindowProperty, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      if (entityPlayerSP.openContainer != null && entityPlayerSP.openContainer.windowId == s31PacketWindowProperty.getWindowId()) {
         entityPlayerSP.openContainer.updateProgressBar(s31PacketWindowProperty.getVarIndex(), s31PacketWindowProperty.getVarValue());
      }
   }

   public void addToSendQueue(Packet packet) {
      this.netManager.sendPacket(packet);
   }

   @Override
   public void handleCamera(S43PacketCamera s43PacketCamera) {
      PacketThreadUtil.handlePacket(s43PacketCamera, this, this.gameController);
      Entity entity = s43PacketCamera.getEntity(this.clientWorldController);
      if (entity != null) {
         this.gameController.setRenderViewEntity(entity);
      }
   }

   @Override
   public void handleEffect(S28PacketEffect s28PacketEffect) {
      PacketThreadUtil.handlePacket(s28PacketEffect, this, this.gameController);
      if (s28PacketEffect.isSoundServerwide()) {
         this.gameController.theWorld.playBroadcastSound(s28PacketEffect.getSoundType(), s28PacketEffect.getSoundPos(), s28PacketEffect.getSoundData());
      } else {
         this.gameController.theWorld.playAuxSFX(s28PacketEffect.getSoundType(), s28PacketEffect.getSoundPos(), s28PacketEffect.getSoundData());
      }
   }

   @Override
   public void handlePlayerListItem(S38PacketPlayerListItem s38PacketPlayerListItem) {
      PacketThreadUtil.handlePacket(s38PacketPlayerListItem, this, this.gameController);

      for (S38PacketPlayerListItem.AddPlayerData addPlayerData : s38PacketPlayerListItem.getEntries()) {
         if (s38PacketPlayerListItem.getAction() == S38PacketPlayerListItem.Action.REMOVE_PLAYER) {
            playerInfoMap.remove(addPlayerData.getProfile().getId());
         } else {
            NetworkPlayerInfo networkPlayerInfo = (NetworkPlayerInfo)playerInfoMap.get(addPlayerData.getProfile().getId());
            if (s38PacketPlayerListItem.getAction() == S38PacketPlayerListItem.Action.ADD_PLAYER) {
               networkPlayerInfo = new NetworkPlayerInfo(addPlayerData);
               playerInfoMap.put(networkPlayerInfo.getGameProfile().getId(), networkPlayerInfo);
            }

            if (networkPlayerInfo != null) {
               switch (s38PacketPlayerListItem.getAction()) {
                  case ADD_PLAYER:
                     networkPlayerInfo.setGameType(addPlayerData.getGameMode());
                     networkPlayerInfo.setResponseTime(addPlayerData.getPing());
                     break;
                  case UPDATE_GAME_MODE:
                     networkPlayerInfo.setGameType(addPlayerData.getGameMode());
                     break;
                  case UPDATE_LATENCY:
                     networkPlayerInfo.setResponseTime(addPlayerData.getPing());
                     break;
                  case UPDATE_DISPLAY_NAME:
                     networkPlayerInfo.setDisplayName(addPlayerData.getDisplayName());
               }
            }
         }
      }
   }

   @Override
   public void handlePlayerListHeaderFooter(S47PacketPlayerListHeaderFooter s47PacketPlayerListHeaderFooter) {
      this.gameController.ingameGUI.getTabList().setHeader(s47PacketPlayerListHeaderFooter.getHeader().getFormattedText().isEmpty() ? null : s47PacketPlayerListHeaderFooter.getHeader());
      this.gameController.ingameGUI.getTabList().setFooter(s47PacketPlayerListHeaderFooter.getFooter().getFormattedText().isEmpty() ? null : s47PacketPlayerListHeaderFooter.getFooter());
   }

   @Override
   public void handleMapChunkBulk(S26PacketMapChunkBulk s26PacketMapChunkBulk) {
      PacketThreadUtil.handlePacket(s26PacketMapChunkBulk, this, this.gameController);

      for (int i = 0; i < s26PacketMapChunkBulk.getChunkCount(); i++) {
         int n = s26PacketMapChunkBulk.getChunkX(i);
         int n2 = s26PacketMapChunkBulk.getChunkZ(i);
         this.clientWorldController.doPreChunk(n, n2, true);
         this.clientWorldController.invalidateBlockReceiveRegion(n << 4, 0, n2 << 4, (n << 4) + 15, 256, (n2 << 4) + 15);
         Chunk chunk = this.clientWorldController.getChunkFromChunkCoords(n, n2);
         chunk.fillChunk(s26PacketMapChunkBulk.getChunkBytes(i), s26PacketMapChunkBulk.getChunkSize(i), true);
         this.clientWorldController.markBlockRangeForRenderUpdate(n << 4, 0, n2 << 4, (n << 4) + 15, 256, (n2 << 4) + 15);
         if (!(this.clientWorldController.provider instanceof WorldProviderSurface)) {
            chunk.resetRelightChecks();
         }
      }
   }

   @Override
   public void handleUpdateHealth(S06PacketUpdateHealth s06PacketUpdateHealth) {
      PacketThreadUtil.handlePacket(s06PacketUpdateHealth, this, this.gameController);
      this.gameController.thePlayer.setPlayerSPHealth(s06PacketUpdateHealth.getHealth());
      this.gameController.thePlayer.getFoodStats().setFoodLevel(s06PacketUpdateHealth.getFoodLevel());
      this.gameController.thePlayer.getFoodStats().setFoodSaturationLevel(s06PacketUpdateHealth.getSaturationLevel());
   }

   @Override
   public void handleEntityEffect(S1DPacketEntityEffect s1DPacketEntityEffect) {
      PacketThreadUtil.handlePacket(s1DPacketEntityEffect, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s1DPacketEntityEffect.getEntityId());
      if (entity instanceof EntityLivingBase) {
         PotionEffect potionEffect = new PotionEffect(s1DPacketEntityEffect.getEffectId(), s1DPacketEntityEffect.getDuration(), s1DPacketEntityEffect.getAmplifier(), false, s1DPacketEntityEffect.isHideParticles());
         potionEffect.setPotionDurationMax(s1DPacketEntityEffect.isBadEffect());
         ((EntityLivingBase)entity).addPotionEffect(potionEffect);
      }
   }

   @Override
   public void handleEntityEquipment(S04PacketEntityEquipment s04PacketEntityEquipment) {
      PacketThreadUtil.handlePacket(s04PacketEntityEquipment, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s04PacketEntityEquipment.getEntityID());
      if (entity != null) {
         entity.setCurrentItemOrArmor(s04PacketEntityEquipment.getEquipmentSlot(), s04PacketEntityEquipment.getItemStack());
      }
   }

   public Collection<NetworkPlayerInfo> getPlayerInfoMap() {
      return playerInfoMap.values();
   }

   @Override
   public void handleSpawnPainting(S10PacketSpawnPainting s10PacketSpawnPainting) {
      PacketThreadUtil.handlePacket(s10PacketSpawnPainting, this, this.gameController);
      EntityPainting entityPainting = new EntityPainting(this.clientWorldController, s10PacketSpawnPainting.getPosition(), s10PacketSpawnPainting.getFacing(), s10PacketSpawnPainting.getTitle());
      this.clientWorldController.addEntityToWorld(s10PacketSpawnPainting.getEntityID(), entityPainting);
   }

   @Override
   public void handleStatistics(S37PacketStatistics s37PacketStatistics) {
      PacketThreadUtil.handlePacket(s37PacketStatistics, this, this.gameController);
      boolean flag = false;

      for (Entry entry : s37PacketStatistics.getStats().entrySet()) {
         StatBase statBase = (StatBase)entry.getKey();
         int n = (Integer)entry.getValue();
         if (statBase.isAchievement() && n > 0) {
            if (this.hasShownAchievementHint && this.gameController.thePlayer.getStatWriter().readStat(statBase) == 0) {
               Achievement achievement = (Achievement)statBase;
               this.gameController.guiAchievement.displayAchievement(achievement);
               this.gameController.getIStream().handleMetadata2(new MetadataAchievement(achievement), 0L);
               if (statBase == AchievementList.openInventory) {
                  this.gameController.gameSettings.showInventoryAchievementHint = false;
                  this.gameController.gameSettings.saveOptions();
               }
            }

            flag = true;
         }

         this.gameController.thePlayer.getStatWriter().unlockAchievement(this.gameController.thePlayer, statBase, n);
      }

      if (!this.hasShownAchievementHint && !flag && this.gameController.gameSettings.showInventoryAchievementHint) {
         this.gameController.guiAchievement.displayUnformattedAchievement(AchievementList.openInventory);
      }

      this.hasShownAchievementHint = true;
      if (this.gameController.currentScreen instanceof IProgressMeter) {
         ((IProgressMeter)this.gameController.currentScreen).doneLoading();
      }
   }

   @Override
   public void handleEntityProperties(S20PacketEntityProperties s20PacketEntityProperties) {
      PacketThreadUtil.handlePacket(s20PacketEntityProperties, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s20PacketEntityProperties.getEntityId());
      if (entity != null) {
         if (!(entity instanceof EntityLivingBase)) {
            throw new IllegalStateException("Server tried to update attributes of a non-living entity (actually: " + entity + ")");
         }

         BaseAttributeMap attributeMap = ((EntityLivingBase)entity).getAttributeMap();

         for (S20PacketEntityProperties.Snapshot snapshot : s20PacketEntityProperties.getSnapshots()) {
            IAttributeInstance iAttributeInstance = attributeMap.getAttributeInstanceByName(snapshot.getName());
            if (iAttributeInstance == null) {
               iAttributeInstance = attributeMap.registerAttribute(new RangedAttribute(null, snapshot.getName(), 0.0, Double.MIN_NORMAL, Double.MAX_VALUE));
            }

            iAttributeInstance.setBaseValue(snapshot.getBaseValue());
            iAttributeInstance.removeAllModifiers();

            for (AttributeModifier attributeModifier : snapshot.getModifiers()) {
               iAttributeInstance.applyModifier(attributeModifier);
            }
         }
      }
   }

   @Override
   public void handleWorldBorder(S44PacketWorldBorder s44PacketWorldBorder) {
      PacketThreadUtil.handlePacket(s44PacketWorldBorder, this, this.gameController);
      s44PacketWorldBorder.applyTo(this.clientWorldController.getWorldBorder());
   }

   @Override
   public void handleKeepAlive(S00PacketKeepAlive s00PacketKeepAlive) {
      this.addToSendQueue(new C00PacketKeepAlive(s00PacketKeepAlive.getId()));
   }

   @Override
   public void handleUseBed(S0APacketUseBed s0APacketUseBed) {
      PacketThreadUtil.handlePacket(s0APacketUseBed, this, this.gameController);
      s0APacketUseBed.getPlayer(this.clientWorldController).trySleep(s0APacketUseBed.getBedPosition());
   }

   @Override
   public void handleEntityNBT(S49PacketUpdateEntityNBT s49PacketUpdateEntityNBT) {
      PacketThreadUtil.handlePacket(s49PacketUpdateEntityNBT, this, this.gameController);
      Entity entity = s49PacketUpdateEntityNBT.getEntity(this.clientWorldController);
      if (entity != null) {
         entity.clientUpdateEntityNBT(s49PacketUpdateEntityNBT.getTagCompound());
      }
   }

   @Override
   public void handleDisconnect(S40PacketDisconnect s40PacketDisconnect) {
      this.netManager.closeChannel(s40PacketDisconnect.getReason());
   }

   @Override
   public void handleMaps(S34PacketMaps s34PacketMaps) {
      PacketThreadUtil.handlePacket(s34PacketMaps, this, this.gameController);
      MapData mapData = ItemMap.loadMapData(s34PacketMaps.getMapId(), this.gameController.theWorld);
      s34PacketMaps.setMapdataTo(mapData);
      this.gameController.entityRenderer.getMapItemRenderer().updateMapTexture(mapData);
   }

   public void addToSendQueueUnregistered(Packet packet) {
      this.netManager.sendUnregisteredPacket(packet);
   }

   public void cleanup() {
      this.clientWorldController = null;
   }

   @Override
   public void handleBlockAction(S24PacketBlockAction s24PacketBlockAction) {
      PacketThreadUtil.handlePacket(s24PacketBlockAction, this, this.gameController);
      this.gameController.theWorld.addBlockEvent(s24PacketBlockAction.getBlockPosition(), s24PacketBlockAction.getBlockType(), s24PacketBlockAction.getData1(), s24PacketBlockAction.getData2());
   }

   @Override
   public void handleChangeGameState(S2BPacketChangeGameState s2BPacketChangeGameState) {
      PacketThreadUtil.handlePacket(s2BPacketChangeGameState, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      int gameState = s2BPacketChangeGameState.getGameState();
      float f = s2BPacketChangeGameState.getValue();
      int n = MathHelper.floor_float(f + 0.5F);
      if (gameState >= 0 && gameState < S2BPacketChangeGameState.MESSAGE_NAMES.length && S2BPacketChangeGameState.MESSAGE_NAMES[gameState] != null) {
         entityPlayerSP.addChatMessage(new ChatComponentTranslation(S2BPacketChangeGameState.MESSAGE_NAMES[gameState]));
      }

      if (gameState == 1) {
         this.clientWorldController.getWorldInfo().setRaining(true);
         this.clientWorldController.setRainStrength(0.0F);
      } else if (gameState == 2) {
         this.clientWorldController.getWorldInfo().setRaining(false);
         this.clientWorldController.setRainStrength(1.0F);
      } else if (gameState == 3) {
         this.gameController.playerController.setGameType(WorldSettings.GameType.getByID(n));
      } else if (gameState == 4) {
         this.gameController.displayGuiScreen(new GuiWinGame());
      } else if (gameState == 5) {
         GameSettings gameSettings = this.gameController.gameSettings;
         if (f == 0.0F) {
            this.gameController.displayGuiScreen(new GuiScreenDemo());
         } else if (f == 101.0F) {
            this.gameController
               .ingameGUI
               .getChatGUI()
               .printChatMessage(
                  new ChatComponentTranslation(
                     "demo.help.movement",
                     GameSettings.getKeyDisplayString(gameSettings.keyBindForward.getKeyCode()),
                     GameSettings.getKeyDisplayString(gameSettings.keyBindLeft.getKeyCode()),
                     GameSettings.getKeyDisplayString(gameSettings.keyBindBack.getKeyCode()),
                     GameSettings.getKeyDisplayString(gameSettings.keyBindRight.getKeyCode())
                  )
               );
         } else if (f == 102.0F) {
            this.gameController
               .ingameGUI
               .getChatGUI()
               .printChatMessage(new ChatComponentTranslation("demo.help.jump", GameSettings.getKeyDisplayString(gameSettings.keyBindJump.getKeyCode())));
         } else if (f == 103.0F) {
            this.gameController
               .ingameGUI
               .getChatGUI()
               .printChatMessage(new ChatComponentTranslation("demo.help.inventory", GameSettings.getKeyDisplayString(gameSettings.keyBindInventory.getKeyCode())));
         }
      } else if (gameState == 6) {
         this.clientWorldController.playSound(entityPlayerSP.posX, entityPlayerSP.posY + entityPlayerSP.getEyeHeight(), entityPlayerSP.posZ, "random.successful_hit", 0.18F, 0.45F, false);
      } else if (gameState == 7) {
         this.clientWorldController.setRainStrength(f);
      } else if (gameState == 8) {
         this.clientWorldController.setThunderStrength(f);
      } else if (gameState == 10) {
         SpawnParticleCall.spawnParticle(this.clientWorldController, EnumParticleTypes.MOB_APPEARANCE, entityPlayerSP.posX, entityPlayerSP.posY, entityPlayerSP.posZ, 0.0, 0.0, 0.0, new int[0]);
         this.clientWorldController.playSound(entityPlayerSP.posX, entityPlayerSP.posY, entityPlayerSP.posZ, "mob.guardian.curse", 1.0F, 1.0F, false);
      }
   }

   @Override
   public void handleSpawnMob(S0FPacketSpawnMob s0FPacketSpawnMob) {
      PacketThreadUtil.handlePacket(s0FPacketSpawnMob, this, this.gameController);
      double d = s0FPacketSpawnMob.getX() / 32.0;
      double d2 = s0FPacketSpawnMob.getY() / 32.0;
      double d3 = s0FPacketSpawnMob.getZ() / 32.0;
      float f = s0FPacketSpawnMob.getYaw() * 360 / 256.0F;
      float f2 = s0FPacketSpawnMob.getPitch() * 360 / 256.0F;
      EntityLivingBase entityLivingBase = (EntityLivingBase)EntityList.createEntityByID(s0FPacketSpawnMob.getEntityType(), this.gameController.theWorld);
      entityLivingBase.serverPosX = s0FPacketSpawnMob.getX();
      entityLivingBase.serverPosY = s0FPacketSpawnMob.getY();
      entityLivingBase.serverPosZ = s0FPacketSpawnMob.getZ();
      entityLivingBase.renderYawOffset = entityLivingBase.rotationYawHead = s0FPacketSpawnMob.getHeadPitch() * 360 / 256.0F;
      Entity[] parts = entityLivingBase.getParts();
      if (parts != null) {
         int n = s0FPacketSpawnMob.getEntityID() - entityLivingBase.getEntityId();

         for (Entity entity : parts) {
            entity.setEntityId(entity.getEntityId() + n);
         }
      }

      entityLivingBase.setEntityId(s0FPacketSpawnMob.getEntityID());
      entityLivingBase.setPositionAndRotation(d, d2, d3, f, f2);
      entityLivingBase.motionX = s0FPacketSpawnMob.getVelocityX() / 8000.0F;
      entityLivingBase.motionY = s0FPacketSpawnMob.getVelocityY() / 8000.0F;
      entityLivingBase.motionZ = s0FPacketSpawnMob.getVelocityZ() / 8000.0F;
      this.clientWorldController.addEntityToWorld(s0FPacketSpawnMob.getEntityID(), entityLivingBase);
      List watcher = s0FPacketSpawnMob.getWatcher();
      if (watcher != null) {
         entityLivingBase.getDataWatcher().updateWatchedObjectsFromList(watcher);
      }
   }

   @Override
   public void handleHeldItemChange(S09PacketHeldItemChange s09PacketHeldItemChange) {
      PacketThreadUtil.handlePacket(s09PacketHeldItemChange, this, this.gameController);
      if (s09PacketHeldItemChange.getHeldItemHotbarIndex() >= 0 && s09PacketHeldItemChange.getHeldItemHotbarIndex() < 9) {
         this.gameController.thePlayer.inventory.currentItem = s09PacketHeldItemChange.getHeldItemHotbarIndex();
      }
   }

   @Override
   public void handleEntityMovement(S14PacketEntity s14PacketEntity) {
      PacketThreadUtil.handlePacket(s14PacketEntity, this, this.gameController);
      Entity entity = s14PacketEntity.getEntity(this.clientWorldController);
      if (entity != null) {
         entity.serverPosX = entity.serverPosX + s14PacketEntity.getPosX();
         entity.serverPosY = entity.serverPosY + s14PacketEntity.getPosY();
         entity.serverPosZ = entity.serverPosZ + s14PacketEntity.getPosZ();
         double d = entity.serverPosX / 32.0;
         double d2 = entity.serverPosY / 32.0;
         double d3 = entity.serverPosZ / 32.0;
         float f = s14PacketEntity.hasRotation() ? s14PacketEntity.getYaw() * 360 / 256.0F : entity.rotationYaw;
         float f2 = s14PacketEntity.hasRotation() ? s14PacketEntity.getPitch() * 360 / 256.0F : entity.rotationPitch;
         entity.setPositionAndRotation2(d, d2, d3, f, f2, 3, false);
         entity.onGround = s14PacketEntity.getOnGround();
      }
   }

   @Override
   public void handleSetExperience(S1FPacketSetExperience s1FPacketSetExperience) {
      PacketThreadUtil.handlePacket(s1FPacketSetExperience, this, this.gameController);
      this.gameController.thePlayer.setXPStats(s1FPacketSetExperience.getExperienceProgress(), s1FPacketSetExperience.getTotalExperience(), s1FPacketSetExperience.getLevel());
   }

   @Override
   public void handleAnimation(S0BPacketAnimation s0BPacketAnimation) {
      PacketThreadUtil.handlePacket(s0BPacketAnimation, this, this.gameController);
      Entity entity = this.clientWorldController.getEntityByID(s0BPacketAnimation.getEntityID());
      if (entity != null) {
         if (s0BPacketAnimation.getAnimationType() == 0) {
            EntityLivingBase entityLivingBase = (EntityLivingBase)entity;
            entityLivingBase.swingItem();
         } else if (s0BPacketAnimation.getAnimationType() == 1) {
            entity.performHurtAnimation();
         } else if (s0BPacketAnimation.getAnimationType() == 2) {
            EntityPlayer entityPlayer = (EntityPlayer)entity;
            entityPlayer.wakeUpPlayer(false, false, false);
         } else if (s0BPacketAnimation.getAnimationType() == 4) {
            this.gameController.effectRenderer.emitParticleAtEntity(entity, EnumParticleTypes.CRIT);
         } else if (s0BPacketAnimation.getAnimationType() == 5) {
            this.gameController.effectRenderer.emitParticleAtEntity(entity, EnumParticleTypes.CRIT_MAGIC);
         }
      }
   }

   @Override
   public void handleResourcePack(S48PacketResourcePackSend s48PacketResourcePackSend) {
      String url = s48PacketResourcePackSend.getURL();
      final String hash = s48PacketResourcePackSend.getHash();
      if (url.startsWith("level://")) {
         String string = url.substring("level://".length());
         File file = new File(this.gameController.mcDataDir, "saves");
         File file2 = new File(file, string);
         if (file2.isFile()) {
            this.netManager.sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.ACCEPTED));
            Futures.addCallback(
               this.gameController.getResourcePackRepository().setResourcePackInstance(file2),
               new FutureCallback<Object>() {
                  @Override
                  public void onFailure(Throwable throwable) {
                     NetHandlerPlayClient.netManagerOf(NetHandlerPlayClient.this)
                        .sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
                  }

                  @Override
                  public void onSuccess(Object object) {
                     NetHandlerPlayClient.netManagerOf(NetHandlerPlayClient.this)
                        .sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.SUCCESSFULLY_LOADED));
                  }
               }
            );
         } else {
            this.netManager.sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
         }
      } else if (this.gameController.getCurrentServerData() != null
         && this.gameController.getCurrentServerData().getResourceMode() == ServerData.ServerResourceMode.ENABLED) {
         this.netManager.sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.ACCEPTED));
         Futures.addCallback(
            this.gameController.getResourcePackRepository().downloadResourcePack(url, hash),
            new FutureCallback<Object>() {
               @Override
               public void onSuccess(Object object2) {
                  NetHandlerPlayClient.netManagerOf(NetHandlerPlayClient.this)
                     .sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.SUCCESSFULLY_LOADED));
               }

               @Override
               public void onFailure(Throwable throwable2) {
                  NetHandlerPlayClient.netManagerOf(NetHandlerPlayClient.this)
                     .sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.FAILED_DOWNLOAD));
               }
            }
         );
      } else if (this.gameController.getCurrentServerData() != null
         && this.gameController.getCurrentServerData().getResourceMode() != ServerData.ServerResourceMode.PROMPT) {
         this.netManager.sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.DECLINED));
      } else {
         this.gameController.addScheduledTask((Runnable)(() -> this.gameController.displayGuiScreen(new GuiYesNo((flag, n) -> {
            this.gameController = Minecraft.getMinecraft();
            if (flag) {
               if (this.gameController.getCurrentServerData() != null) {
                  this.gameController.getCurrentServerData().setResourceMode(ServerData.ServerResourceMode.ENABLED);
               }

               this.netManager.sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.ACCEPTED));
               Futures.addCallback(this.gameController.getResourcePackRepository().downloadResourcePack(url, hash), new ResourcePackLoadedCallback(this, hash));
            } else {
               if (this.gameController.getCurrentServerData() != null) {
                  this.gameController.getCurrentServerData().setResourceMode(ServerData.ServerResourceMode.DISABLED);
               }

               this.netManager.sendPacket(new C19PacketResourcePackStatus(hash, C19PacketResourcePackStatus.Action.DECLINED));
            }

            ServerList.saveSingleServer(this.gameController.getCurrentServerData());
            this.gameController.displayGuiScreen(null);
         }, I18n.format("multiplayer.texturePrompt.line1"), I18n.format("multiplayer.texturePrompt.line2"), 0))));
      }
   }

   public NetworkManager getNetworkManager() {
      return this.netManager;
   }

   @Override
   public void handleTeams(S3EPacketTeams s3EPacketTeams) {
      PacketThreadUtil.handlePacket(s3EPacketTeams, this, this.gameController);
      Scoreboard scoreboard = this.clientWorldController.getScoreboard();
      ScorePlayerTeam scorePlayerTeam;
      if (s3EPacketTeams.getAction() == 0) {
         scorePlayerTeam = scoreboard.createTeam(s3EPacketTeams.getName());
      } else {
         scorePlayerTeam = scoreboard.getTeam(s3EPacketTeams.getName());
      }

      if (s3EPacketTeams.getAction() == 0 || s3EPacketTeams.getAction() == 2) {
         scorePlayerTeam.setTeamName(s3EPacketTeams.getDisplayName());
         scorePlayerTeam.setNamePrefix(s3EPacketTeams.getPrefix());
         scorePlayerTeam.setNameSuffix(s3EPacketTeams.getSuffix());
         scorePlayerTeam.setChatFormat(EnumChatFormatting.getByColorIndex(s3EPacketTeams.getColor()));
         scorePlayerTeam.setFriendlyFlags(s3EPacketTeams.getFriendlyFlags());
         Team.EnumVisible enumVisible = Team.EnumVisible.byInternalName(s3EPacketTeams.getNameTagVisibility());
         if (enumVisible != null) {
            scorePlayerTeam.setNameTagVisibility(enumVisible);
         }
      }

      if (s3EPacketTeams.getAction() == 0 || s3EPacketTeams.getAction() == 3) {
         for (String string : s3EPacketTeams.getPlayers()) {
            scoreboard.addPlayerToTeam(string, s3EPacketTeams.getName());
         }
      }

      if (s3EPacketTeams.getAction() == 4) {
         for (String string2 : s3EPacketTeams.getPlayers()) {
            scoreboard.removePlayerFromTeam(string2, scorePlayerTeam);
         }
      }

      if (s3EPacketTeams.getAction() == 1) {
         scoreboard.removeTeam(scorePlayerTeam);
      }
   }

   public NetHandlerPlayClient(Minecraft gameController, GuiScreen guiScreenServer, NetworkManager netManager, GameProfile profile) {
      this.currentServerMaxPlayers = 20;
      this.hasShownAchievementHint = false;
      this.gameController = gameController;
      this.guiScreenServer = guiScreenServer;
      this.netManager = netManager;
      this.profile = profile;
   }

   public GameProfile getGameProfile() {
      return this.profile;
   }

   @Override
   public void handleCloseWindow(S2EPacketCloseWindow s2EPacketCloseWindow) {
      PacketThreadUtil.handlePacket(s2EPacketCloseWindow, this, this.gameController);
      this.gameController.thePlayer.closeAllScreens();
   }

   @Override
   public void handleUpdateScore(S3CPacketUpdateScore s3CPacketUpdateScore) {
      PacketThreadUtil.handlePacket(s3CPacketUpdateScore, this, this.gameController);
      Scoreboard scoreboard = this.clientWorldController.getScoreboard();
      ScoreObjective scoreObjective = scoreboard.getObjective(s3CPacketUpdateScore.getObjectiveName());
      if (s3CPacketUpdateScore.getScoreAction() == S3CPacketUpdateScore.Action.CHANGE) {
         Score score = scoreboard.getValueFromObjective(s3CPacketUpdateScore.getPlayerName(), scoreObjective);
         score.setScorePoints(s3CPacketUpdateScore.getScoreValue());
      } else if (s3CPacketUpdateScore.getScoreAction() == S3CPacketUpdateScore.Action.REMOVE) {
         if (StringUtils.isEmpty(s3CPacketUpdateScore.getObjectiveName())) {
            scoreboard.removeObjectiveFromEntity(s3CPacketUpdateScore.getPlayerName(), null);
         } else if (scoreObjective != null) {
            scoreboard.removeObjectiveFromEntity(s3CPacketUpdateScore.getPlayerName(), scoreObjective);
         }
      }
   }

   @Override
   public void handleSetCompressionLevel(S46PacketSetCompressionLevel s46PacketSetCompressionLevel) {
      if (!this.netManager.isLocalChannel()) {
         this.netManager.setCompressionTreshold(s46PacketSetCompressionLevel.getThreshold());
      }
   }

   public static NetworkPlayerInfo getPlayerInfo(UUID uuid) {
      return (NetworkPlayerInfo)playerInfoMap.get(uuid);
   }

   @Override
   public void handleWindowItems(S30PacketWindowItems s30PacketWindowItems) {
      PacketThreadUtil.handlePacket(s30PacketWindowItems, this, this.gameController);
      EntityPlayerSP entityPlayerSP = this.gameController.thePlayer;
      if (s30PacketWindowItems.getWindowId() == 0) {
         entityPlayerSP.inventoryContainer.putStacksInSlots(s30PacketWindowItems.getItemStacks());
      } else if (s30PacketWindowItems.getWindowId() == entityPlayerSP.openContainer.windowId) {
         entityPlayerSP.openContainer.putStacksInSlots(s30PacketWindowItems.getItemStacks());
      }
   }

   @Override
   public void handleDestroyEntities(S13PacketDestroyEntities s13PacketDestroyEntities) {
      PacketThreadUtil.handlePacket(s13PacketDestroyEntities, this, this.gameController);

      for (int i = 0; i < s13PacketDestroyEntities.getEntityIDs().length; i++) {
         this.clientWorldController.setNumber(s13PacketDestroyEntities.getEntityIDs()[i]);
      }
   }
}
