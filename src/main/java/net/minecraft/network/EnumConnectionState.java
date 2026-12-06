package net.minecraft.network;

import cc.novoline.misc.PacketImpl;
import cc.novoline.misc.PacketImpl2;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.C00PacketLoginStart;
import net.minecraft.network.login.client.C01PacketEncryptionResponse;
import net.minecraft.network.login.server.S00PacketDisconnect;
import net.minecraft.network.login.server.S01PacketEncryptionRequest;
import net.minecraft.network.login.server.S02PacketLoginSuccess;
import net.minecraft.network.login.server.S03PacketEnableCompression;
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
import net.minecraft.network.status.client.C00PacketServerQuery;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import org.apache.logging.log4j.LogManager;

public enum EnumConnectionState {
   HANDSHAKING(-1) {
      {
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C00Handshake.class);
      }
   },
   PLAY(0) {
      {
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S00PacketKeepAlive.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S01PacketJoinGame.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S02PacketChat.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S03PacketTimeUpdate.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S04PacketEntityEquipment.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S05PacketSpawnPosition.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S06PacketUpdateHealth.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S07PacketRespawn.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S08PacketPlayerPosLook.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S09PacketHeldItemChange.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S0APacketUseBed.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S0BPacketAnimation.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S0CPacketSpawnPlayer.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S0DPacketCollectItem.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S0EPacketSpawnObject.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S0FPacketSpawnMob.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S10PacketSpawnPainting.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S11PacketSpawnExperienceOrb.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S12PacketEntityVelocity.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S13PacketDestroyEntities.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S14PacketEntity.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S14PacketEntity.S15PacketEntityRelMove.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S14PacketEntity.S16PacketEntityLook.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S14PacketEntity.S17PacketEntityLookMove.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S18PacketEntityTeleport.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S19PacketEntityHeadLook.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S19PacketEntityStatus.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S1BPacketEntityAttach.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S1CPacketEntityMetadata.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S1DPacketEntityEffect.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S1EPacketRemoveEntityEffect.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S1FPacketSetExperience.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S20PacketEntityProperties.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S21PacketChunkData.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S22PacketMultiBlockChange.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S23PacketBlockChange.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S24PacketBlockAction.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S25PacketBlockBreakAnim.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S26PacketMapChunkBulk.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S27PacketExplosion.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S28PacketEffect.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S29PacketSoundEffect.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S2APacketParticles.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S2BPacketChangeGameState.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S2CPacketSpawnGlobalEntity.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S2DPacketOpenWindow.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S2EPacketCloseWindow.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S2FPacketSetSlot.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S30PacketWindowItems.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S31PacketWindowProperty.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S32PacketConfirmTransaction.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S33PacketUpdateSign.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S34PacketMaps.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S35PacketUpdateTileEntity.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S36PacketSignEditorOpen.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S37PacketStatistics.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S38PacketPlayerListItem.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S39PacketPlayerAbilities.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S3APacketTabComplete.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S3BPacketScoreboardObjective.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S3CPacketUpdateScore.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S3DPacketDisplayScoreboard.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S3EPacketTeams.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S3FPacketCustomPayload.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S40PacketDisconnect.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S41PacketServerDifficulty.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S42PacketCombatEvent.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S43PacketCamera.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S44PacketWorldBorder.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S45PacketTitle.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S46PacketSetCompressionLevel.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S47PacketPlayerListHeaderFooter.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S48PacketResourcePackSend.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S49PacketUpdateEntityNBT.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, PacketImpl2.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C00PacketKeepAlive.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C01PacketChatMessage.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C02PacketUseEntity.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C03PacketPlayer.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C03PacketPlayer.C04PacketPlayerPosition.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C03PacketPlayer.C05PacketPlayerLook.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C03PacketPlayer.C06PacketPlayerPosLook.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C07PacketPlayerDigging.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C08PacketPlayerBlockPlacement.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C09PacketHeldItemChange.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C0APacketAnimation.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C0BPacketEntityAction.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C0CPacketInput.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C0DPacketCloseWindow.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C0EPacketClickWindow.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C0FPacketConfirmTransaction.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C10PacketCreativeInventoryAction.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C11PacketEnchantItem.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C12PacketUpdateSign.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C13PacketPlayerAbilities.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C14PacketTabComplete.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C15PacketClientSettings.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C16PacketClientStatus.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C17PacketCustomPayload.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C18PacketSpectate.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C19PacketResourcePackStatus.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, PacketImpl.class);
      }
   },
   STATUS(1) {
      {
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C00PacketServerQuery.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S00PacketServerInfo.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C01PacketPing.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S01PacketPong.class);
      }
   },
   LOGIN(2) {
      {
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S00PacketDisconnect.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S01PacketEncryptionRequest.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S02PacketLoginSuccess.class);
         this.handleEnumPacketDirection(EnumPacketDirection.CLIENTBOUND, S03PacketEnableCompression.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C00PacketLoginStart.class);
         this.handleEnumPacketDirection(EnumPacketDirection.SERVERBOUND, C01PacketEncryptionResponse.class);
      }
   };

   private static final EnumConnectionState[] STATES_BY_ID = new EnumConnectionState[4];
   private static final Map<Class<? extends Packet<?>>, EnumConnectionState> STATES_BY_CLASS = Maps.<Class<? extends Packet<?>>, EnumConnectionState>newHashMap();
   private Map<EnumPacketDirection, BiMap<Integer, Class<? extends Packet<?>>>> directionMaps = Maps.newEnumMap(EnumPacketDirection.class);
   private final int id;

   public static EnumConnectionState getById(int n) {
      return n >= -1 && n <= 2 ? STATES_BY_ID[n - -1] : null;
   }

   private EnumConnectionState(int id) {
      this.id = id;
   }

   public int getId() {
      return this.id;
   }

   public static EnumConnectionState getFromPacket(Packet packet) {
      return (EnumConnectionState)STATES_BY_CLASS.get(packet.getClass());
   }

   public Integer getPacketId(EnumPacketDirection enumPacketDirection, Packet packet) {
      return (Integer)((BiMap)this.directionMaps.get(enumPacketDirection)).inverse().get(packet.getClass());
   }

   public Packet getPacket(EnumPacketDirection enumPacketDirection, int n) throws InstantiationException, IllegalAccessException {
      Class clazz = (Class)((BiMap)this.directionMaps.get(enumPacketDirection)).get(n);
      return clazz == null ? null : (Packet)clazz.newInstance();
   }

   static {
      for (EnumConnectionState enumConnectionState : values()) {
         int id = enumConnectionState.getId();
         if (id < -1 || id > 2) {
            throw new Error("Invalid protocol ID " + id);
         }

         STATES_BY_ID[id - -1] = enumConnectionState;

         for (EnumPacketDirection enumPacketDirection : enumConnectionState.directionMaps.keySet()) {
            for (Class clazz : (Iterable<Class>) (((BiMap)enumConnectionState.directionMaps.get(enumPacketDirection)).values())) {
               if (STATES_BY_CLASS.containsKey(clazz) && STATES_BY_CLASS.get(clazz) != enumConnectionState) {
                  throw new Error("Packet " + clazz + " is already assigned to protocol " + STATES_BY_CLASS.get(clazz) + " - can't reassign to " + enumConnectionState);
               }

               try {
                  clazz.newInstance();
               } catch (Throwable throwable) {
                  throw new Error("Packet " + clazz + " fails instantiation checks! " + clazz);
               }

               STATES_BY_CLASS.put(clazz, enumConnectionState);
            }
         }
      }
   }

   public void handleEnumPacketDirection(EnumPacketDirection enumPacketDirection, Class<? extends Packet<?>> clazz) {
      BiMap biMap = (BiMap)this.directionMaps.computeIfAbsent(enumPacketDirection, enumPacketDirection2 -> HashBiMap.create());
      if (biMap.containsValue(clazz)) {
         String string = enumPacketDirection + " packet " + clazz + " is already known to ID " + biMap.inverse().get(clazz);
         LogManager.getLogger().fatal(string);
         throw new IllegalArgumentException(string);
      } else {
         biMap.put(biMap.size(), clazz);
      }
   }
}
