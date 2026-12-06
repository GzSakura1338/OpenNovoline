package net.minecraft.network.play.server;

import com.google.common.base.Objects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import java.io.IOException;
import java.util.List;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.WorldSettings;

public class S38PacketPlayerListItem implements Packet<INetHandlerPlayClient> {
   private S38PacketPlayerListItem.Action action;
   private final List<S38PacketPlayerListItem.AddPlayerData> players = Lists.<S38PacketPlayerListItem.AddPlayerData>newArrayList();

   public S38PacketPlayerListItem(S38PacketPlayerListItem.Action action, EntityPlayerMP... entityPlayerMPArray) {
      this.action = action;

      for (EntityPlayerMP entityPlayerMP : entityPlayerMPArray) {
         this.players
            .add(
               new S38PacketPlayerListItem.AddPlayerData(
                  entityPlayerMP.getGameProfile(), entityPlayerMP.ping, entityPlayerMP.theItemInWorldManager.getGameType(), entityPlayerMP.getTabListDisplayName()
               )
            );
      }
   }

   public void processPacket(INetHandlerPlayClient iNetHandlerPlayClient) {
      iNetHandlerPlayClient.handlePlayerListItem(this);
   }

   public String toString() {
      return Objects.toStringHelper(this).add("action", this.action).add("entries", this.players).toString();
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.computePacketBuffer(this.action);
      packetBuffer.computePacketBuffer(this.players.size());

      for (S38PacketPlayerListItem.AddPlayerData addPlayerData : this.players) {
         switch (this.action) {
            case ADD_PLAYER:
               packetBuffer.computePacketBuffer(addPlayerData.getProfile().getId());
               packetBuffer.writeString(addPlayerData.getProfile().getName());
               packetBuffer.computePacketBuffer(addPlayerData.getProfile().getProperties().size());

               for (Property property : addPlayerData.getProfile().getProperties().values()) {
                  packetBuffer.writeString(property.getName());
                  packetBuffer.writeString(property.getValue());
                  if (property.hasSignature()) {
                     packetBuffer.writeBoolean(true);
                     packetBuffer.writeString(property.getSignature());
                  } else {
                     packetBuffer.writeBoolean(false);
                  }
               }

               packetBuffer.computePacketBuffer(addPlayerData.getGameMode().getID());
               packetBuffer.computePacketBuffer(addPlayerData.getPing());
               if (addPlayerData.getDisplayName() == null) {
                  packetBuffer.writeBoolean(false);
               } else {
                  packetBuffer.writeBoolean(true);
                  packetBuffer.computePacketBuffer(addPlayerData.getDisplayName());
               }
               break;
            case UPDATE_GAME_MODE:
               packetBuffer.computePacketBuffer(addPlayerData.getProfile().getId());
               packetBuffer.computePacketBuffer(addPlayerData.getGameMode().getID());
               break;
            case UPDATE_LATENCY:
               packetBuffer.computePacketBuffer(addPlayerData.getProfile().getId());
               packetBuffer.computePacketBuffer(addPlayerData.getPing());
               break;
            case UPDATE_DISPLAY_NAME:
               packetBuffer.computePacketBuffer(addPlayerData.getProfile().getId());
               if (addPlayerData.getDisplayName() == null) {
                  packetBuffer.writeBoolean(false);
               } else {
                  packetBuffer.writeBoolean(true);
                  packetBuffer.computePacketBuffer(addPlayerData.getDisplayName());
               }
               break;
            case REMOVE_PLAYER:
               packetBuffer.computePacketBuffer(addPlayerData.getProfile().getId());
         }
      }
   }

   public S38PacketPlayerListItem() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.action = packetBuffer.readEnumValue(S38PacketPlayerListItem.Action.class);
      int n = packetBuffer.readVarIntFromBuffer();

      for (int i = 0; i < n; i++) {
         GameProfile gameProfile = null;
         int n2 = 0;
         WorldSettings.GameType gameType = null;
         IChatComponent iChatComponent = null;
         switch (this.action) {
            case ADD_PLAYER:
               gameProfile = new GameProfile(packetBuffer.readUuid(), packetBuffer.readStringFromBuffer(16));
               int n3 = packetBuffer.readVarIntFromBuffer();
               int n4 = 0;

               for (; n4 < n3; n4++) {
                  String string = packetBuffer.readStringFromBuffer(32767);
                  String string2 = packetBuffer.readStringFromBuffer(32767);
                  if (packetBuffer.readBoolean()) {
                     gameProfile.getProperties().put(string, new Property(string, string2, packetBuffer.readStringFromBuffer(32767)));
                  } else {
                     gameProfile.getProperties().put(string, new Property(string, string2));
                  }
               }

               gameType = WorldSettings.GameType.getByID(packetBuffer.readVarIntFromBuffer());
               n2 = packetBuffer.readVarIntFromBuffer();
               if (packetBuffer.readBoolean()) {
                  iChatComponent = packetBuffer.readChatComponent();
               }
               break;
            case UPDATE_GAME_MODE:
               gameProfile = new GameProfile(packetBuffer.readUuid(), null);
               gameType = WorldSettings.GameType.getByID(packetBuffer.readVarIntFromBuffer());
               break;
            case UPDATE_LATENCY:
               gameProfile = new GameProfile(packetBuffer.readUuid(), null);
               n2 = packetBuffer.readVarIntFromBuffer();
               break;
            case UPDATE_DISPLAY_NAME:
               gameProfile = new GameProfile(packetBuffer.readUuid(), null);
               if (packetBuffer.readBoolean()) {
                  iChatComponent = packetBuffer.readChatComponent();
               }
               break;
            case REMOVE_PLAYER:
               gameProfile = new GameProfile(packetBuffer.readUuid(), null);
         }

         this.players.add(new S38PacketPlayerListItem.AddPlayerData(gameProfile, n2, gameType, iChatComponent));
      }
   }

   public S38PacketPlayerListItem(S38PacketPlayerListItem.Action action, Iterable<EntityPlayerMP> iterable) {
      this.action = action;

      for (EntityPlayerMP entityPlayerMP : iterable) {
         this.players
            .add(
               new S38PacketPlayerListItem.AddPlayerData(
                  entityPlayerMP.getGameProfile(), entityPlayerMP.ping, entityPlayerMP.theItemInWorldManager.getGameType(), entityPlayerMP.getTabListDisplayName()
               )
            );
      }
   }

   public S38PacketPlayerListItem.Action getAction() {
      return this.action;
   }

   public List<S38PacketPlayerListItem.AddPlayerData> getEntries() {
      return this.players;
   }

   public static enum Action {
      ADD_PLAYER,
      UPDATE_GAME_MODE,
      UPDATE_LATENCY,
      UPDATE_DISPLAY_NAME,
      REMOVE_PLAYER;
   }

   public class AddPlayerData {
      private final int ping;
      private final WorldSettings.GameType gamemode;
      private final IChatComponent displayName;
      private final GameProfile profile;

      public AddPlayerData(GameProfile profile, int ping, WorldSettings.GameType gamemode, IChatComponent displayName) {
         this.profile = profile;
         this.ping = ping;
         this.gamemode = gamemode;
         this.displayName = displayName;
      }

      public String toString() {
         return Objects.toStringHelper(this)
            .add("latency", this.ping)
            .add("gameMode", this.gamemode)
            .add("profile", this.profile)
            .add("displayName", this.displayName == null ? null : IChatComponent.Serializer.componentToJson(this.displayName))
            .toString();
      }

      public WorldSettings.GameType getGameMode() {
         return this.gamemode;
      }

      public GameProfile getProfile() {
         return this.profile;
      }

      public int getPing() {
         return this.ping;
      }

      public IChatComponent getDisplayName() {
         return this.displayName;
      }
   }
}
