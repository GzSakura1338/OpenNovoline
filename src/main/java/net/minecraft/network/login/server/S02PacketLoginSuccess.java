package net.minecraft.network.login.server;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginClient;

public class S02PacketLoginSuccess implements Packet<INetHandlerLoginClient> {
   private GameProfile profile;

   public void processPacket(INetHandlerLoginClient iNetHandlerLoginClient) {
      iNetHandlerLoginClient.handleLoginSuccess(this);
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      UUID id = this.profile.getId();
      packetBuffer.writeString(id == null ? "" : id.toString());
      packetBuffer.writeString(this.profile.getName());
   }

   public S02PacketLoginSuccess() {
   }

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      String string = packetBuffer.readStringFromBuffer(36);
      String string2 = packetBuffer.readStringFromBuffer(16);
      UUID uuid = UUID.fromString(string);
      this.profile = new GameProfile(uuid, string2);
   }

   public S02PacketLoginSuccess(GameProfile profile) {
      this.profile = profile;
   }

   public GameProfile getProfile() {
      return this.profile;
   }
}
