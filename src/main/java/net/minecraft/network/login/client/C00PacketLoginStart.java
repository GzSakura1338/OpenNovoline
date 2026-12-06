package net.minecraft.network.login.client;

import com.mojang.authlib.GameProfile;
import java.io.IOException;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.login.INetHandlerLoginServer;

public class C00PacketLoginStart implements Packet<INetHandlerLoginServer> {
   private GameProfile profile;

   @Override
   public void readPacketData(PacketBuffer packetBuffer) throws IOException {
      this.profile = new GameProfile(null, packetBuffer.readStringFromBuffer(16));
   }

   public C00PacketLoginStart(GameProfile profile) {
      this.profile = profile;
   }

   public void setProfile(GameProfile gameProfile) {
      this.profile = gameProfile;
   }

   public GameProfile getProfile() {
      return this.profile;
   }

   @Override
   public void writePacketData(PacketBuffer packetBuffer) throws IOException {
      packetBuffer.writeString(this.profile.getName());
   }

   public C00PacketLoginStart() {
   }

   public void processPacket(INetHandlerLoginServer iNetHandlerLoginServer) {
      iNetHandlerLoginServer.processLoginStart(this);
   }
}
